package dev.dynadev.townyalerts.config;
import org.bukkit.configuration.MemoryConfiguration; import org.junit.jupiter.api.Test; import java.util.*; import static org.junit.jupiter.api.Assertions.*;
class MissedNewDayConfigTest {@Test void invalidLookbackFallsBackToTwelveHours(){MemoryConfiguration c=new MemoryConfiguration();c.set("lookback-hours",99);List<String>w=new ArrayList<>();assertEquals(12,MissedNewDayConfig.from(c,w::add).lookbackHours());assertEquals(1,w.size());}}
