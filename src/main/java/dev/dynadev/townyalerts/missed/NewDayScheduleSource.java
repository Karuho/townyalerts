package dev.dynadev.townyalerts.missed;
import java.time.Instant; import java.util.Optional;
public interface NewDayScheduleSource { Optional<ExpectedCycle> previousExpectedCycle(Instant now); record ExpectedCycle(Instant timestamp,long intervalSeconds){} }
