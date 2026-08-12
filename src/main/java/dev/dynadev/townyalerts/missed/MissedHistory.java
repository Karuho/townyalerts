package dev.dynadev.townyalerts.missed;
import dev.dynadev.townyalerts.storage.StorageEvent; import java.util.function.Consumer;
public interface MissedHistory { void claim(StorageEvent event,long toleranceMillis,Consumer<Boolean> callback); }
