package dev.dynadev.townyalerts.missed;
import dev.dynadev.townyalerts.config.MissedNewDayConfig; import dev.dynadev.townyalerts.storage.*; import java.time.*; import java.util.function.*;
public final class MissedNewDayService {
 public enum Detection {SCHEDULE_PASSED,CONFIRMED_MISSED_NEW_DAY}
 public record Notice(Instant expected,Detection detection){}
 private final Clock clock;private final NewDayScheduleSource runtime;private final LogEvidenceSource logs;private final NewDayCycleCoordinator cycles;private final MissedHistory storage;private final String serverId;private final Consumer<Notice> notifier;
 public MissedNewDayService(Clock clock,NewDayScheduleSource runtime,LogEvidenceSource logs,NewDayCycleCoordinator cycles,MissedHistory storage,String serverId,Consumer<Notice> notifier){this.clock=clock;this.runtime=runtime;this.logs=logs;this.cycles=cycles;this.storage=storage;this.serverId=serverId;this.notifier=notifier;}
 public void check(MissedNewDayConfig config){if(!config.enabled())return;runtime.previousExpectedCycle(clock.instant()).ifPresent(cycle->{Instant now=clock.instant(),expected=cycle.timestamp();Duration age=Duration.between(expected,now);if(age.isNegative()||age.compareTo(Duration.ofHours(config.lookbackHours()))>0)return;if(cycles.hasNormalNear(expected))return;boolean confirmed=config.allowLogFallback()&&logs.confirmsCycle(expected,cycles.toleranceMillis());Detection detection=confirmed?Detection.CONFIRMED_MISSED_NEW_DAY:Detection.SCHEDULE_PASSED;StorageEvent event=StorageEventFactory.missedNewDay(serverId,expected);storage.claim(event,cycles.toleranceMillis(),claimed->{if(claimed&&!cycles.hasNormalNear(expected))try{notifier.accept(new Notice(expected,detection));}catch(RuntimeException ignored){}});});}
}
