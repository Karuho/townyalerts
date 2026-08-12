package dev.dynadev.townyalerts.storage;
public interface StorageService extends AutoCloseable {
 StorageType type(); StorageState state(); String description(); void initialize() throws Exception;
 boolean store(StorageEvent event) throws Exception; void testConnection() throws Exception;
 boolean containsEvent(String serverId,String eventKey) throws Exception;
 boolean containsNewDayNear(String serverId,long timestamp,long toleranceMillis) throws Exception;
 @Override default void close() throws Exception {}
}
