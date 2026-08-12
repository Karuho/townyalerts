package dev.dynadev.townyalerts.storage;

import dev.dynadev.townyalerts.config.StorageConfig; import org.bukkit.plugin.java.JavaPlugin;
import java.nio.file.Path; import java.util.concurrent.*; import java.util.concurrent.atomic.AtomicReference; import java.util.function.Consumer;

public final class StorageManager implements AutoCloseable, dev.dynadev.townyalerts.missed.MissedHistory {
 private final JavaPlugin plugin; private final ThreadPoolExecutor executor; private final AtomicReference<StorageService> service=new AtomicReference<>(new MemoryStorageService());
 public StorageManager(JavaPlugin plugin){this.plugin=plugin;this.executor=new ThreadPoolExecutor(1,1,0L,TimeUnit.MILLISECONDS,new ArrayBlockingQueue<>(256),r->{Thread t=new Thread(r,"TownyAlerts-Storage");t.setDaemon(true);return t;},(r,e)->plugin.getLogger().warning("Storage queue is full; history event discarded."));}
 public void reconfigure(StorageConfig c){submit(()->{StorageService next=create(c);try{next.initialize();StorageService old=service.getAndSet(next);safeClose(old);plugin.getLogger().info("Storage initialized: "+next.type()+" ("+next.description()+")");}catch(Exception e){safeClose(next);plugin.getLogger().warning("Storage initialization failed; Discord alerts remain active: "+safe(e));}});}
 private StorageService create(StorageConfig c){return switch(c.type()){case MEMORY->new MemoryStorageService();case SQLITE->new SQLiteStorageService(c,plugin.getDataFolder().toPath());case MARIADB,MYSQL->new JdbcStorageService(c);};}
 public void persist(StorageEvent e){submit(()->{try{service.get().store(e);}catch(Exception ex){plugin.getLogger().warning("Could not persist alert history: "+safe(ex));}});}
 public void test(Consumer<String> callback){submit(()->{try{service.get().testConnection();callback.accept("Storage connection successful.");}catch(Exception e){callback.accept("Storage connection failed: "+safe(e));}});}
 public void claimMissedNotice(StorageEvent event,long toleranceMillis,Consumer<Boolean> callback){submit(()->{try{StorageService s=service.get();if(s.containsEvent(event.serverId(),event.eventKey())||s.containsNewDayNear(event.serverId(),event.occurredAt().toEpochMilli(),toleranceMillis)){callback.accept(false);return;}callback.accept(s.store(event));}catch(Exception e){plugin.getLogger().warning("Could not check missed New Day history; notification may still be sent: "+safe(e));callback.accept(true);}});}
 public void claim(StorageEvent event,long toleranceMillis,Consumer<Boolean> callback){claimMissedNotice(event,toleranceMillis,callback);}
 public StorageType type(){return service.get().type();} public StorageState state(){return service.get().state();} public String description(){return service.get().description();}
 private void submit(Runnable r){if(!executor.isShutdown())executor.execute(r);} private static String safe(Throwable e){String m=e.getMessage();if(m==null||m.isBlank())return e.getClass().getSimpleName();return m.replaceAll("(?i)(password|pwd)=([^&\\s]+)","$1=***").replaceAll("//([^:/@]+):([^@]+)@","//***:***@");}
 private static void safeClose(StorageService s){try{s.close();}catch(Exception ignored){}}
 public void close(){executor.shutdown();try{if(!executor.awaitTermination(5,TimeUnit.SECONDS))executor.shutdownNow();}catch(InterruptedException e){executor.shutdownNow();Thread.currentThread().interrupt();}safeClose(service.get());}
}
