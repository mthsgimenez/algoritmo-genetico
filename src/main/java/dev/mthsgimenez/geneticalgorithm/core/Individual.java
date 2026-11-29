package dev.mthsgimenez.geneticalgorithm.core;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
public class Individual {

    private List<DeliveryPoint> route;

    public Individual(List<DeliveryPoint> route) {
        this.route = new ArrayList<>(route);
    }

    public Double calculateDistance() {
        double total = 0;

        for (int i = 0; i < route.size(); i++) {
            DeliveryPoint current = route.get(i);

            DeliveryPoint next = route.get((i + 1) % route.size());

            total += current.distanceTo(next);
        }

        return total;
    }

    public Double getFitness() {
        return 1.0 / calculateDistance();
    }

    public Individual copy() {
        return new Individual(route);
    }
}
