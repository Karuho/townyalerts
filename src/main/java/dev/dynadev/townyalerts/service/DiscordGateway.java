package dev.dynadev.townyalerts.service;
import github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed;
public interface DiscordGateway {
    enum State { READY, NOT_READY, CHANNEL_NOT_FOUND }
    State state(String channelId);
    void send(String channelId, MessageEmbed embed, Runnable success, java.util.function.Consumer<Throwable> failure);
}
