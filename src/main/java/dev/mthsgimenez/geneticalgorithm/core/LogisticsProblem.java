package dev.mthsgimenez.geneticalgorithm.core;

import java.util.ArrayList;
import java.util.List;

public record LogisticsProblem(Location depot, List<Location> stops) {

    public LogisticsProblem {
        if (depot == null) {
            throw new IllegalArgumentException("depot must not be null");
        }
        stops = stops == null ? List.of() : List.copyOf(stops);
    }

    public List<Location> stopsAsMutableList() {
        return new ArrayList<>(stops);
    }
}
