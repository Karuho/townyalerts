package dev.dynadev.townyalerts.storage;
import dev.dynadev.townyalerts.config.StorageConfig; import java.nio.file.*; import java.sql.*; import java.util.Properties;
public final class SQLiteStorageService extends JdbcStorageService {
 private final Path file; public SQLiteStorageService(StorageConfig config,Path dataFolder){super(config);file=config.resolveSqlite(dataFolder);}
 @Override protected Connection open()throws SQLException{try{Files.createDirectories(file.getParent());}catch(java.io.IOException e){throw new SQLException("Cannot prepare SQLite storage directory",e);}Properties p=new Properties();p.setProperty("busy_timeout",String.valueOf(config.connectionTimeoutMs()));return DriverManager.getConnection("jdbc:sqlite:"+file,p);}
 @Override protected String createEventsSql(){return "CREATE TABLE IF NOT EXISTS townyalerts_events (id INTEGER PRIMARY KEY AUTOINCREMENT,event_key TEXT NOT NULL,server_id TEXT NOT NULL,event_type TEXT NOT NULL,occurred_at INTEGER NOT NULL,town_name TEXT,nation_name TEXT,mayor_name TEXT,amount REAL,payload TEXT,created_at INTEGER NOT NULL,UNIQUE(server_id,event_key))";}
 @Override public String description(){return config.sqliteFile();}
}
