package dev.dynadev.townyalerts.model;
import java.time.Instant;
public record BankruptcyAlert(Instant timestamp, String townName, String mayorName, String nationName, Double balance, Integer residentCount) {}
