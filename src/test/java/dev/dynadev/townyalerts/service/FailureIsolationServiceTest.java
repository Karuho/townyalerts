package dev.dynadev.townyalerts.service;
import org.junit.jupiter.api.Test; import java.util.*; import java.util.concurrent.atomic.AtomicBoolean; import static org.junit.jupiter.api.Assertions.*;
class FailureIsolationServiceTest {
 @Test void discordFailureDoesNotPreventStorage(){List<String> errors=new ArrayList<>();AtomicBoolean storage=new AtomicBoolean();new FailureIsolationService((n,e)->errors.add(n)).execute("discord",()->{throw new RuntimeException();},"storage",()->storage.set(true));assertTrue(storage.get());assertEquals(List.of("discord"),errors);}
 @Test void storageFailureDoesNotUndoDiscord(){List<String> errors=new ArrayList<>();AtomicBoolean discord=new AtomicBoolean();new FailureIsolationService((n,e)->errors.add(n)).execute("discord",()->discord.set(true),"storage",()->{throw new RuntimeException();});assertTrue(discord.get());assertEquals(List.of("storage"),errors);}
}
