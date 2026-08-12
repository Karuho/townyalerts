package dev.dynadev.townyalerts.service;

import github.scarsz.discordsrv.DiscordSRV;
import github.scarsz.discordsrv.dependencies.jda.api.JDA;
import github.scarsz.discordsrv.dependencies.jda.api.entities.TextChannel;
import java.util.Collections;

public final class DiscordSrvGateway implements DiscordGateway {
    public State state(String id) { JDA j=jda(); if(j==null||j.getStatus()!=JDA.Status.CONNECTED) return State.NOT_READY; return j.getTextChannelById(id)==null?State.CHANNEL_NOT_FOUND:State.READY; }
    public void send(String id, github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed e, Runnable ok, java.util.function.Consumer<Throwable> fail) {
        JDA j=jda(); TextChannel c=j==null?null:j.getTextChannelById(id); if(c==null){fail.accept(new IllegalStateException("Discord channel is unavailable"));return;}
        c.sendMessageEmbeds(e).allowedMentions(Collections.emptySet()).queue(m -> ok.run(), fail);
    }
    private JDA jda() { DiscordSRV p=DiscordSRV.getPlugin(); return p==null?null:p.getJda(); }
}
