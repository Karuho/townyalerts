package dev.dynadev.townyalerts.model;

import java.time.Instant;
import java.util.List;

public record NewDaySummary(Instant timestamp, double townUpkeepCollected, double nationUpkeepCollected,
                            List<String> bankruptedTowns, List<String> fallenTowns, List<String> fallenNations) {
    public NewDaySummary {
        timestamp = timestamp == null ? Instant.now() : timestamp;
        bankruptedTowns = List.copyOf(bankruptedTowns == null ? List.of() : bankruptedTowns);
        fallenTowns = List.copyOf(fallenTowns == null ? List.of() : fallenTowns);
        fallenNations = List.copyOf(fallenNations == null ? List.of() : fallenNations);
    }
}
