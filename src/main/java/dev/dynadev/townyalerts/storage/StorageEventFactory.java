package dev.dynadev.townyalerts.storage;
import dev.dynadev.townyalerts.model.*; import java.util.List;
public final class StorageEventFactory {
 private StorageEventFactory(){}
 public static StorageEvent newDay(String serverId,NewDaySummary s){return new StorageEvent("newday:"+s.timestamp().toEpochMilli(),serverId,"NEW_DAY",s.timestamp(),null,null,null,s.townUpkeepCollected(),payload(s));}
 public static StorageEvent bankruptcy(String serverId,BankruptcyAlert a){return new StorageEvent("bankruptcy:"+a.townName()+":"+a.timestamp().toEpochMilli(),serverId,"TOWN_BANKRUPTCY",a.timestamp(),a.townName(),a.nationName(),a.mayorName(),a.balance(),null);}
 public static StorageEvent ruin(String serverId,RuinAlert a){return new StorageEvent("ruin:"+a.townName()+":"+a.timestamp().toEpochMilli(),serverId,"TOWN_RUINED",a.timestamp(),a.townName(),a.nationName(),a.oldMayorName(),null,null);}
 public static StorageEvent missedNewDay(String serverId,java.time.Instant expected){return new StorageEvent("MISSED_NEW_DAY_NOTICE:"+serverId+":"+expected.toEpochMilli(),serverId,"MISSED_NEW_DAY_NOTICE",expected,null,null,null,null,null);}
 private static String payload(NewDaySummary s){return "{\"nationUpkeepCollected\":"+s.nationUpkeepCollected()+",\"bankruptedTowns\":"+array(s.bankruptedTowns())+",\"fallenTowns\":"+array(s.fallenTowns())+",\"fallenNations\":"+array(s.fallenNations())+"}";}
 private static String array(List<String> values){return values.stream().map(StorageEventFactory::quote).reduce("[",(a,b)->a+(a.length()>1?",":"")+b)+"]";} private static String quote(String s){return "\""+(s==null?"":s.replace("\\","\\\\").replace("\"","\\\"").replace("\n","\\n").replace("\r","\\r"))+"\"";}
}
