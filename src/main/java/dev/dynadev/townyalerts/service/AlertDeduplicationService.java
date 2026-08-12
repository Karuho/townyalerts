package dev.dynadev.townyalerts.service;

import java.time.Clock;
import java.time.Duration;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

public final class AlertDeduplicationService {
    private final Map<String, Long> entries = new LinkedHashMap<>();
    private final long ttlMillis; private final int maxSize; private final Clock clock;
    public AlertDeduplicationService(Duration ttl, int maxSize) { this(ttl, maxSize, Clock.systemUTC()); }
    AlertDeduplicationService(Duration ttl, int maxSize, Clock clock) { this.ttlMillis=ttl.toMillis(); this.maxSize=maxSize; this.clock=clock; }
    public synchronized boolean accept(String key) {
        long now=clock.millis(); entries.entrySet().removeIf(e -> now-e.getValue() >= ttlMillis);
        if (entries.containsKey(key)) return false;
        while (entries.size() >= maxSize) { Iterator<String> it=entries.keySet().iterator(); it.next(); it.remove(); }
        entries.put(key, now); return true;
    }
}
