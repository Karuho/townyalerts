package dev.dynadev.townyalerts.discord;

import dev.dynadev.townyalerts.config.PluginConfig;
import dev.dynadev.townyalerts.language.LanguageMessages;
import dev.dynadev.townyalerts.model.BankruptcyAlert;
import dev.dynadev.townyalerts.model.NewDaySummary;
import dev.dynadev.townyalerts.model.RuinAlert;
import github.scarsz.discordsrv.dependencies.jda.api.EmbedBuilder;
import github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed;

import java.awt.Color;
import java.text.DecimalFormat;
import java.time.Instant;
import java.util.List;
import java.util.function.Supplier;

public final class AlertEmbedFactory {
    private static final int FIELD_LIMIT=1024;
    private final Supplier<PluginConfig> config;
    private final Supplier<LanguageMessages> messages;
    public AlertEmbedFactory(Supplier<PluginConfig> config, Supplier<LanguageMessages> messages) { this.config=config; this.messages=messages; }

    public MessageEmbed createNewDaySummary(NewDaySummary s) {
        PluginConfig c=config.get(); LanguageMessages m=messages.get(); EmbedBuilder b=base(m.newDayTitle(), new Color(46, 204, 113), s.timestamp());
        b.addField(clean(m.townUpkeep()), money(s.townUpkeepCollected()), true);
        b.addField(clean(m.nationUpkeep()), money(s.nationUpkeepCollected()), true);
        b.addField(clean(m.bankruptcies()), list(s.bankruptedTowns()), false);
        if (c.fallenTowns()) b.addField(clean(m.fallenTowns()), list(s.fallenTowns()), false);
        if (c.fallenNations()) b.addField(clean(m.fallenNations()), list(s.fallenNations()), false);
        return b.build();
    }
    public MessageEmbed createBankruptcyAlert(BankruptcyAlert a) {
        LanguageMessages m=messages.get(); EmbedBuilder b=base(m.bankruptcyTitle(), new Color(231,76,60), a.timestamp());
        field(b,m.town(),a.townName(),true); field(b,m.mayor(),a.mayorName(),true); field(b,m.nation(),a.nationName(),true);
        field(b,m.balance(),a.balance()==null?null:money(a.balance()),true); field(b,m.residents(),a.residentCount()==null?null:String.valueOf(a.residentCount()),true); return b.build();
    }
    public MessageEmbed createRuinAlert(RuinAlert a) {
        LanguageMessages m=messages.get(); EmbedBuilder b=base(m.ruinTitle(),new Color(149,105,57),a.timestamp());
        field(b,m.town(),a.townName(),true); field(b,m.oldMayor(),a.oldMayorName(),true); field(b,m.nation(),a.nationName(),true);
        field(b,m.residents(),a.residentCount()==null?null:String.valueOf(a.residentCount()),true); return b.build();
    }
    public MessageEmbed createTestAlert() { LanguageMessages m=messages.get(); return base(m.testTitle(),new Color(52,152,219),Instant.now()).setDescription(clean(m.testDescription())).build(); }
    public MessageEmbed createMissedNewDayNotice(int hours, Instant expected, dev.dynadev.townyalerts.missed.MissedNewDayService.Detection detection) { LanguageMessages m=messages.get();String h=String.valueOf(hours),server=config.get().serverName(),time=expected.toString();boolean confirmed=detection==dev.dynadev.townyalerts.missed.MissedNewDayService.Detection.CONFIRMED_MISSED_NEW_DAY;String title=confirmed?m.confirmedTitle():m.scheduleTitle(),detected=confirmed?m.confirmedDetected():m.scheduleDetected();String description=clean(m.format(detected,h,server,time))+"\n\n"+clean(m.format(m.missedNoDetails(),h,server,time))+"\n\n"+clean(m.format(m.missedNoAction(),h,server,time));return base(title,new Color(241,196,15),expected).setDescription(description).build();}
    private EmbedBuilder base(String title, Color color, Instant timestamp) {
        PluginConfig c=config.get(); EmbedBuilder b=new EmbedBuilder().setTitle(clean(title)).setColor(color).setFooter(clean(messages.get().footer()));
        if (!clean(c.serverName()).isEmpty()) b.setDescription("**"+clean(c.serverName())+"**"); if(c.timestamp()) b.setTimestamp(timestamp); return b;
    }
    private static void field(EmbedBuilder b,String name,String value,boolean inline) { if(value!=null&&!value.isBlank()) b.addField(name,clean(value),inline); }
    private static String money(double v) { return "$"+new DecimalFormat("#,##0.00").format(v); }
    String list(List<String> values) {
        if(values==null||values.isEmpty()) return clean(messages.get().none()); String text=values.stream().map(v -> "• "+clean(v)).reduce((a,b)->a+"\n"+b).orElse(clean(messages.get().none()));
        return text.length()<=FIELD_LIMIT?text:text.substring(0,FIELD_LIMIT-1)+"…";
    }
    static String clean(String value) { return value==null?"":value.replace("@everyone","＠everyone").replace("@here","＠here").replace("<@","<＠").replace("`","ˋ"); }
}
