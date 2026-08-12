package dev.dynadev.townyalerts.config;

import dev.dynadev.townyalerts.storage.StorageType;
import org.bukkit.configuration.ConfigurationSection;
import java.nio.file.Path;

public record StorageConfig(StorageType type, String serverId, String sqliteFile, String host, int port,
 String database, String username, String literalPassword, String passwordEnv, boolean ssl,
 int connectionTimeoutMs, boolean autoCreateTables, boolean historyEnabled, int retentionDays) {
 public static StorageConfig from(ConfigurationSection c) {
  StorageType type=StorageType.parse(c.getString("type","memory")); String sid=c.getString("server-id","default");
  if(sid==null||!sid.matches("[A-Za-z0-9._-]{1,64}"))throw new IllegalArgumentException("storage.server-id must contain 1-64 safe characters");
  String host=c.getString("remote.host","127.0.0.1"),db=c.getString("remote.database","townyalerts"),user=c.getString("remote.username","");
  if((type==StorageType.MARIADB||type==StorageType.MYSQL)&&(!safeHost(host)||!safeDb(db)||!safeUser(user)))throw new IllegalArgumentException("Invalid remote storage host, database, or username");
  return new StorageConfig(type,sid,c.getString("sqlite.file","townyalerts.db"),host,Math.max(1,Math.min(65535,c.getInt("remote.port",3306))),db,user,
   c.getString("remote.password",""),c.getString("remote.password-env",""),c.getBoolean("remote.ssl",false),Math.max(1000,Math.min(30000,c.getInt("remote.connection-timeout-ms",5000))),c.getBoolean("schema.auto-create-tables",true),c.getBoolean("history.enabled",true),Math.max(0,c.getInt("history.retention-days",0)));
 }
 private static boolean safeHost(String s){if(s==null||!s.matches("[A-Za-z0-9._:-]{1,253}"))return false;String lower=s.toLowerCase(java.util.Locale.ROOT);return !lower.contains("jdbc:")&&!lower.contains("socketfactory");} private static boolean safeDb(String s){return s!=null&&s.matches("[A-Za-z0-9_-]{1,64}");} private static boolean safeUser(String s){return s!=null&&s.matches("[A-Za-z0-9._@-]{0,128}");}
 public char[] resolvePassword(java.util.function.Function<String,String> env) { if(passwordEnv!=null&&!passwordEnv.isBlank()){if(!passwordEnv.matches("[A-Za-z_][A-Za-z0-9_]{0,127}"))throw new IllegalArgumentException("Invalid password environment variable name");String v=env.apply(passwordEnv);if(v==null)throw new IllegalStateException("Configured database password environment variable is unavailable");return v.toCharArray();}return literalPassword==null?new char[0]:literalPassword.toCharArray(); }
 public Path resolveSqlite(Path dataFolder){if(sqliteFile==null||sqliteFile.isBlank())throw new IllegalArgumentException("SQLite file is empty");Path base=dataFolder.toAbsolutePath().normalize(),result=base.resolve(sqliteFile).normalize();if(Path.of(sqliteFile).isAbsolute()||!result.startsWith(base))throw new IllegalArgumentException("SQLite file must stay inside the plugin data folder");return result;}
 public String safeDescription(){return switch(type){case MEMORY->"in-memory";case SQLITE->sqliteFile;case MARIADB,MYSQL->host+":"+port+"/"+database;};}
}
