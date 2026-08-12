package dev.dynadev.townyalerts.storage;
import java.util.Set; import java.util.concurrent.ConcurrentHashMap;
public final class MemoryStorageService implements StorageService {
 private final Set<String> keys=ConcurrentHashMap.newKeySet(); public StorageType type(){return StorageType.MEMORY;} public StorageState state(){return StorageState.DISABLED;} public String description(){return "in-memory";} public void initialize(){} public boolean store(StorageEvent e){return keys.add(e.serverId()+":"+e.eventKey());} public void testConnection(){}
 public boolean containsEvent(String serverId,String eventKey){return keys.contains(serverId+":"+eventKey);} public boolean containsNewDayNear(String serverId,long timestamp,long tolerance){String prefix=serverId+":newday:";return keys.stream().filter(k->k.startsWith(prefix)).map(k->k.substring(prefix.length())).anyMatch(v->{try{return Math.abs(Long.parseLong(v)-timestamp)<=tolerance;}catch(NumberFormatException e){return false;}});}
}
