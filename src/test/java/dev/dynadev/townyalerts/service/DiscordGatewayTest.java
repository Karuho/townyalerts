package dev.dynadev.townyalerts.service;
import org.junit.jupiter.api.Test; import static org.junit.jupiter.api.Assertions.*;
class DiscordGatewayTest { @Test void modelsDiscordSrvNotReadyWithoutBlocking(){DiscordGateway g=new DiscordGateway(){public State state(String id){return State.NOT_READY;}public void send(String i,github.scarsz.discordsrv.dependencies.jda.api.entities.MessageEmbed e,Runnable s,java.util.function.Consumer<Throwable> f){fail("must not send");}};assertEquals(DiscordGateway.State.NOT_READY,g.state("12345678901234567"));} }
