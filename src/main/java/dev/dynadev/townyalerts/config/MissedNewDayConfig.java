package dev.dynadev.townyalerts.config;
import org.bukkit.configuration.ConfigurationSection; import java.util.function.Consumer;
public record MissedNewDayConfig(boolean enabled,int lookbackHours,boolean allowLogFallback){
 public static MissedNewDayConfig from(ConfigurationSection c,Consumer<String> warning){int hours=c==null?12:c.getInt("lookback-hours",12);if(hours<1||hours>48){warning.accept("missed-new-day.lookback-hours must be between 1 and 48; using 12.");hours=12;}return new MissedNewDayConfig(c==null||c.getBoolean("enabled",true),hours,c==null||c.getBoolean("allow-log-fallback",true));}
}
