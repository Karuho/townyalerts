package dev.dynadev.townyalerts.listener;
import com.palmergames.bukkit.towny.event.town.TownRuinedEvent;
import dev.dynadev.townyalerts.TownyAlertsPlugin;
import org.bukkit.event.EventHandler; import org.bukkit.event.EventPriority; import org.bukkit.event.Listener;
public final class RuinListener implements Listener {
 private final TownyAlertsPlugin p; public RuinListener(TownyAlertsPlugin p){this.p=p;}
 @EventHandler(priority=EventPriority.MONITOR) public void onRuin(TownRuinedEvent e){try{var a=p.events().snapshot(e);if(!p.dedupe().accept(p.storageConfig().serverId()+":ruin:"+a.townName()))return;p.isolation().execute("Ruin Discord",()->{if(p.settings().townRuined())p.discord().send("ruin",p.embeds().createRuinAlert(a));},"Ruin storage",()->{if(p.storageConfig().historyEnabled())p.storage().persist(dev.dynadev.townyalerts.storage.StorageEventFactory.ruin(p.storageConfig().serverId(),a));});}catch(RuntimeException ex){p.listenerFailure("TownRuinedEvent",ex);}}
}
