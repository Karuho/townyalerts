package dev.dynadev.townyalerts.listener;
import com.palmergames.bukkit.towny.event.economy.TownEntersBankruptcyEvent;
import dev.dynadev.townyalerts.TownyAlertsPlugin;
import org.bukkit.event.EventHandler; import org.bukkit.event.EventPriority; import org.bukkit.event.Listener;
public final class BankruptcyListener implements Listener {
 private final TownyAlertsPlugin p; public BankruptcyListener(TownyAlertsPlugin p){this.p=p;}
 @EventHandler(priority=EventPriority.MONITOR) public void onBankruptcy(TownEntersBankruptcyEvent e){try{var a=p.events().snapshot(e);if(!p.dedupe().accept(p.storageConfig().serverId()+":bankruptcy:"+a.townName()))return;p.isolation().execute("Bankruptcy Discord",()->{if(p.settings().townBankruptcy())p.discord().send("bankruptcy",p.embeds().createBankruptcyAlert(a));},"Bankruptcy storage",()->{if(p.storageConfig().historyEnabled())p.storage().persist(dev.dynadev.townyalerts.storage.StorageEventFactory.bankruptcy(p.storageConfig().serverId(),a));});}catch(RuntimeException ex){p.listenerFailure("TownEntersBankruptcyEvent",ex);}}
}
