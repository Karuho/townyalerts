package dev.dynadev.townyalerts.service;
import org.junit.jupiter.api.Test; import java.time.*; import java.util.concurrent.atomic.AtomicLong; import static org.junit.jupiter.api.Assertions.*;
class AlertDeduplicationServiceTest {
 @Test void rejectsDuplicateAndAllowsAfterExpiry(){AtomicLong now=new AtomicLong();Clock clock=new Clock(){public ZoneId getZone(){return ZoneOffset.UTC;}public Clock withZone(ZoneId z){return this;}public Instant instant(){return Instant.ofEpochMilli(now.get());}};var d=new AlertDeduplicationService(Duration.ofSeconds(1),10,clock);assertTrue(d.accept("town:x"));assertFalse(d.accept("town:x"));now.set(1000);assertTrue(d.accept("town:x"));}
 @Test void staysBounded(){var d=new AlertDeduplicationService(Duration.ofHours(1),2);assertTrue(d.accept("a"));assertTrue(d.accept("b"));assertTrue(d.accept("c"));assertTrue(d.accept("a"));}
}
