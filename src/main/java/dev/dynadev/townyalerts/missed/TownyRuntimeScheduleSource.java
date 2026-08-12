package dev.dynadev.townyalerts.missed;
import com.palmergames.bukkit.towny.TownySettings; import com.palmergames.util.TimeMgmt; import java.time.Instant; import java.util.Optional;
public final class TownyRuntimeScheduleSource implements NewDayScheduleSource { public Optional<ExpectedCycle> previousExpectedCycle(Instant now){long interval=TownySettings.getDayInterval(),until=TimeMgmt.townyTime();if(interval<=0||until<0)return Optional.empty();return Optional.of(new ExpectedCycle(now.plusSeconds(until).minusSeconds(interval),interval));} }
