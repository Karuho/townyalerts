package dev.dynadev.townyalerts.service;

import dev.dynadev.townyalerts.config.PluginConfig;
import github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed;
import org.bukkit.plugin.java.JavaPlugin;
import java.util.function.Supplier;
import java.util.function.Consumer;

public final class DiscordAlertService {
    interface RetryScheduler { void later(Runnable task,long ticks); }
    private final Supplier<PluginConfig> config; private final DiscordGateway gateway; private final RetryScheduler scheduler; private final Consumer<String> warning; private final Consumer<String> debug;
    public DiscordAlertService(JavaPlugin plugin,Supplier<PluginConfig> config,DiscordGateway gateway){this(config,gateway,(task,ticks)->plugin.getServer().getScheduler().runTaskLater(plugin,task,ticks),plugin.getLogger()::warning,plugin.getLogger()::info);}
    DiscordAlertService(Supplier<PluginConfig> config,DiscordGateway gateway,RetryScheduler scheduler,Consumer<String> warning,Consumer<String> debug){this.config=config;this.gateway=gateway;this.scheduler=scheduler;this.warning=warning;this.debug=debug;}
    public void send(MessageEmbed embed){send("default",embed);}
    public void send(String eventType,MessageEmbed embed){send(eventType,embed,1);}
    private void send(String eventType,MessageEmbed embed,int attempt){
        PluginConfig c=config.get(); String channelId=c.channelFor(eventType); if(channelId==null||!channelId.matches("[0-9]{17,20}")){warning.accept("Invalid Discord channel ID; alert discarded.");return;}
        DiscordGateway.State state=gateway.state(channelId);
        if(state==DiscordGateway.State.NOT_READY && c.retryEnabled() && attempt<c.maxAttempts()){
            scheduler.later(()->send(eventType,embed,attempt+1),c.retryDelayTicks()); return;
        }
        if(state!=DiscordGateway.State.READY){warning.accept("Discord is not ready or the configured channel was not found; alert discarded after attempt "+attempt+".");return;}
        gateway.send(channelId,embed,()->{if(c.debug())debug.accept("Discord alert sent.");},e->warning.accept("Discord rejected an alert: "+safe(e)));
    }
    public DiscordGateway.State state(){PluginConfig c=config.get();return c.validChannelId()?gateway.state(c.channelId()):DiscordGateway.State.CHANNEL_NOT_FOUND;}
    private static String safe(Throwable e){String m=e.getMessage();return m==null?e.getClass().getSimpleName():m.replaceAll("(?i)(token|password)=([^&\\s]+)","$1=***");}
}
