package dev.mthsgimenez.geneticalgorithm.core;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class DeliveryPoint {

    private Double x;
    private Double y;

    public Double distanceTo(DeliveryPoint point) {
        double dx = this.x - point.x;
        double dy = this.y - point.y;

        return Math.sqrt(dx * dx + dy * dy);
    }
}
