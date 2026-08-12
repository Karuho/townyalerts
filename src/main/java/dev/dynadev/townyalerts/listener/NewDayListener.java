package dev.dynadev.townyalerts.listener;
import com.palmergames.bukkit.towny.event.NewDayEvent;
import dev.dynadev.townyalerts.TownyAlertsPlugin;
import org.bukkit.event.EventHandler; import org.bukkit.event.EventPriority; import org.bukkit.event.Listener;
public final class NewDayListener implements Listener {
 private final TownyAlertsPlugin p; public NewDayListener(TownyAlertsPlugin p){this.p=p;}
 @EventHandler(priority=EventPriority.MONITOR) public void onNewDay(NewDayEvent e){try{var s=p.events().snapshot(e);p.cycles().markNormal(s.timestamp());String key=p.storageConfig().serverId()+":newday:"+e.getTime();if(!p.dedupe().accept(key))return;p.debug("NewDayEvent received. Town upkeep collected: "+s.townUpkeepCollected()+"; nation upkeep collected: "+s.nationUpkeepCollected());p.isolation().execute("NewDay Discord",()->{if(p.settings().newDaySummary())p.discord().send("new-day",p.embeds().createNewDaySummary(s));},"NewDay storage",()->{if(p.storageConfig().historyEnabled())p.storage().persist(dev.dynadev.townyalerts.storage.StorageEventFactory.newDay(p.storageConfig().serverId(),s));});}catch(RuntimeException ex){p.listenerFailure("NewDayEvent",ex);}}
}
