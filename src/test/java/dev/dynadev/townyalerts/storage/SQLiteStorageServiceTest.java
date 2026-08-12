package dev.dynadev.townyalerts.storage;
import dev.dynadev.townyalerts.config.StorageConfig; import org.junit.jupiter.api.*; import org.junit.jupiter.api.io.TempDir; import java.nio.file.*; import java.sql.*; import java.time.Instant; import static org.junit.jupiter.api.Assertions.*;
class SQLiteStorageServiceTest {
 @TempDir Path dir;
 private StorageConfig config(String file){return new StorageConfig(StorageType.SQLITE,"test",file,"127.0.0.1",3306,"townyalerts","","","",false,5000,true,true,0);}
 @Test void createsSchemaAndInsertsEvent()throws Exception{var s=new SQLiteStorageService(config("history.db"),dir);s.initialize();assertEquals(StorageState.READY,s.state());assertTrue(s.store(event("one")));try(Connection c=DriverManager.getConnection("jdbc:sqlite:"+dir.resolve("history.db"));Statement st=c.createStatement();ResultSet r=st.executeQuery("SELECT version,(SELECT COUNT(*) FROM townyalerts_events) FROM townyalerts_schema")){assertTrue(r.next());assertEquals(1,r.getInt(1));assertEquals(1,r.getInt(2));}}
 @Test void eventKeyIsIdempotent()throws Exception{var s=new SQLiteStorageService(config("dedupe.db"),dir);s.initialize();assertTrue(s.store(event("same")));assertFalse(s.store(event("same")));}
 @Test void canCloseAndReloadExistingSchema()throws Exception{var c=config("reload.db");var first=new SQLiteStorageService(c,dir);first.initialize();first.store(event("before"));first.close();var second=new SQLiteStorageService(c,dir);second.initialize();second.testConnection();assertFalse(second.store(event("before")));}
 @Test void rejectsPathTraversalAndAbsolutePaths(){assertThrows(IllegalArgumentException.class,()->config("../../escape.db").resolveSqlite(dir));assertThrows(IllegalArgumentException.class,()->config(dir.resolve("absolute.db").toString()).resolveSqlite(dir));}
 private StorageEvent event(String key){return new StorageEvent(key,"test","NEW_DAY",Instant.EPOCH,null,null,null,1.0,"{}");}
}
