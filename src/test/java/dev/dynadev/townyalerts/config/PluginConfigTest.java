package dev.dynadev.townyalerts.config;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class PluginConfigTest {
 @Test void validatesDiscordSnowflakes(){assertTrue(config("12345678901234567").validChannelId());assertFalse(config("PUT_CHANNEL_ID_HERE").validChannelId());assertFalse(config("123").validChannelId());}
 private PluginConfig config(String id){return new PluginConfig("en",true,id,"","","",true,true,true,true,true,true,"Server","Footer",true,3,100,false);}
}
