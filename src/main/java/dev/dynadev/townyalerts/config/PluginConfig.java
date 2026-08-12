package dev.dynadev.townyalerts.config;

import org.bukkit.configuration.file.FileConfiguration;

public record PluginConfig(String language, boolean startupBanner, String channelId, String newDayChannelId, String bankruptcyChannelId, String ruinChannelId, boolean newDaySummary, boolean townBankruptcy, boolean townRuined,
                           boolean fallenTowns, boolean fallenNations, boolean timestamp, String serverName,
                           String footer, boolean retryEnabled, int maxAttempts, long retryDelayTicks, boolean debug) {
    public static PluginConfig from(FileConfiguration c) {
        return new PluginConfig(c.getString("language", "en"), c.getBoolean("console.startup-banner",true), c.getString("discord.channel-id", ""), c.getString("discord.channels.new-day", ""), c.getString("discord.channels.bankruptcy", ""), c.getString("discord.channels.ruin", ""), c.getBoolean("alerts.new-day-summary", true),
                c.getBoolean("alerts.town-bankruptcy", true), c.getBoolean("alerts.town-ruined", true),
                c.getBoolean("alerts.fallen-towns", true), c.getBoolean("alerts.fallen-nations", true),
                c.getBoolean("format.timestamp", true), c.getString("format.server-name", "My Towny Server"),
                c.getString("format.footer", "TownyAlerts • DynaDev"), c.getBoolean("retry.enabled", true),
                Math.max(1, Math.min(3, c.getInt("retry.max-attempts", 3))),
                Math.max(1, c.getLong("retry.delay-seconds", 5)) * 20L, c.getBoolean("debug", false));
    }
    public boolean validChannelId() { return channelId != null && channelId.matches("[0-9]{17,20}"); }
    public String channelFor(String eventType) { String specific=switch(eventType){case "new-day"->newDayChannelId;case "bankruptcy"->bankruptcyChannelId;case "ruin"->ruinChannelId;default->"";};return specific==null||specific.isBlank()?channelId:specific; }
}
