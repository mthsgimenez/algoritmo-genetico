package dev.mthsgimenez.geneticalgorithm.core;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
public class Individual {

    private final Location depot;
    private final List<Location> stops;

    public Individual(Location depot, List<Location> stops) {
        if (depot == null) {
            throw new IllegalArgumentException("depot must not be null");
        }
        this.depot = depot;
        this.stops = new ArrayList<>(stops == null ? List.of() : stops);
    }

    public double calculateDistance() {
        if (stops.isEmpty()) {
            return 0.0;
        }

        double total = depot.distanceTo(stops.getFirst());

        for (int i = 0; i < stops.size() - 1; i++) {
            total += stops.get(i).distanceTo(stops.get(i + 1));
        }

        total += stops.getLast().distanceTo(depot);
        return total;
    }

    public double getFitness() {
        double distance = calculateDistance();
        if (distance == 0.0) {
            return Double.POSITIVE_INFINITY;
        }
        return 1.0 / distance;
    }

    public List<Location> getFullRoute() {
        List<Location> fullRoute = new ArrayList<>(stops.size() + 2);
        fullRoute.add(depot);
        fullRoute.addAll(stops);
        fullRoute.add(depot);
        return fullRoute;
    }

    public Individual copy() {
        return new Individual(depot, new ArrayList<>(stops));
    }

    public List<Location> getStops() {
        return Collections.unmodifiableList(stops);
    }

    List<Location> mutableStops() {
        return stops;
    }
}
