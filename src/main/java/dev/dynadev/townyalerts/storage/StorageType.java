package dev.dynadev.townyalerts.storage;
public enum StorageType { MEMORY, SQLITE, MARIADB, MYSQL;
    public static StorageType parse(String value) { try { return valueOf(value.trim().toUpperCase(java.util.Locale.ROOT)); } catch (Exception e) { throw new IllegalArgumentException("Unsupported storage type"); } }
}
