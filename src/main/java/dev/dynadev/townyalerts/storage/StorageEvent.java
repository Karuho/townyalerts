package dev.dynadev.townyalerts.storage;
import java.time.Instant;
public record StorageEvent(String eventKey, String serverId, String eventType, Instant occurredAt,
                           String townName, String nationName, String mayorName, Double amount, String payload) {}
