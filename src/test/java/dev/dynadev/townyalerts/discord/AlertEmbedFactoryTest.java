package dev.dynadev.townyalerts.discord;
import dev.dynadev.townyalerts.config.PluginConfig; import dev.dynadev.townyalerts.model.NewDaySummary; import org.junit.jupiter.api.Test; import java.time.Instant; import java.util.List; import static org.junit.jupiter.api.Assertions.*;
class AlertEmbedFactoryTest {
 private final PluginConfig c=new PluginConfig("en",true,"12345678901234567","","","",true,true,true,true,true,true,"Test","TownyAlerts • DynaDev",true,3,100,false);
 private final dev.dynadev.townyalerts.language.LanguageMessages m=new dev.dynadev.townyalerts.language.LanguageMessages("Daily","Town upkeep","Nation upkeep","Bankrupt","Fallen towns","Fallen nations","None","Bankrupt title","Town","Mayor","Nation","Balance","Residents","Ruin title","Old mayor","Test","Connected","Scheduled","Expected time passed","Confirmed","Official log confirms it","No details","No action","Footer");
 private final AlertEmbedFactory f=new AlertEmbedFactory(()->c,()->m);
 @Test void formatsEmptyLists(){var e=f.createNewDaySummary(new NewDaySummary(Instant.EPOCH,12.5,3,List.of(),List.of(),List.of()));assertEquals("None",e.getFields().get(2).getValue());assertEquals("$12.50",e.getFields().get(0).getValue());}
 @Test void formatsAllMultipleListsAndSanitizesNames(){var e=f.createNewDaySummary(new NewDaySummary(Instant.EPOCH,1,2,List.of("One","Two"),List.of("Fall@One","FallTwo"),List.of("N1","N2@everyone")));String all=e.getFields().stream().map(x->x.getValue()).reduce("",(a,b)->a+b);assertTrue(all.contains("One"));assertTrue(all.contains("FallTwo"));assertTrue(all.contains("N1"));assertFalse(all.contains("@everyone"));}
 @Test void clipsLargeFields(){assertTrue(f.list(java.util.Collections.nCopies(500,"LongTownName")).length()<=1024);}
 @Test void doesNotInventTaxTotals(){var e=f.createMissedNewDayNotice(12,Instant.EPOCH,dev.dynadev.townyalerts.missed.MissedNewDayService.Detection.SCHEDULE_PASSED);assertFalse(e.getDescription().contains("$"));assertFalse(e.getDescription().contains("upkeep"));}
 @Test void scheduleWordingDoesNotClaimExecution(){var e=f.createMissedNewDayNotice(12,Instant.EPOCH,dev.dynadev.townyalerts.missed.MissedNewDayService.Detection.SCHEDULE_PASSED);assertEquals("Scheduled",e.getTitle());assertFalse(e.getDescription().contains("confirms"));}
 @Test void confirmedWordingRequiresEvidence(){var e=f.createMissedNewDayNotice(12,Instant.EPOCH,dev.dynadev.townyalerts.missed.MissedNewDayService.Detection.CONFIRMED_MISSED_NEW_DAY);assertEquals("Confirmed",e.getTitle());assertTrue(e.getDescription().contains("confirms"));}
}
