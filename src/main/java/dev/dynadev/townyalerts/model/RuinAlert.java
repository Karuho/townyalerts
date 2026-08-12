package dev.dynadev.townyalerts.model;
import java.time.Instant;
public record RuinAlert(Instant timestamp, String townName, String oldMayorName, String nationName, Integer residentCount) {}
