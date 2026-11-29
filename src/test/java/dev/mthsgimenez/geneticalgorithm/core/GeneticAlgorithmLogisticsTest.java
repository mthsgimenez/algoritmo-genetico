package dev.mthsgimenez.geneticalgorithm.core;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GeneticAlgorithmLogisticsTest {

    @Test
    void calculateDistanceUsesDepotAsStartAndEnd() {
        Location depot = new Location("CD", 0.0, 0.0);
        List<Location> stops = List.of(
                new Location("A", 3.0, 0.0),
                new Location("B", 3.0, 4.0)
        );

        Individual individual = new Individual(depot, stops);

        assertEquals(12.0, individual.calculateDistance(), 0.0001);
        assertEquals(List.of(depot, stops.get(0), stops.get(1), depot), individual.getFullRoute());
    }

    @Test
    void emptyStopsHasZeroDistanceAndInfiniteFitness() {
        Location depot = new Location("CD", 0.0, 0.0);
        Individual individual = new Individual(depot, List.of());

        assertEquals(0.0, individual.calculateDistance(), 0.0001);
        assertEquals(Double.POSITIVE_INFINITY, individual.getFitness());
    }

    @Test
    void runReturnsResultWithDepotRoundTripAndPopulationStats() {
        Location depot = new Location("CD", 0.0, 0.0);
        List<Location> stops = List.of(
                new Location("P1", 1.0, 0.0),
                new Location("P2", 2.0, 0.0),
                new Location("P3", 3.0, 0.0),
                new Location("P4", 4.0, 0.0)
        );
        LogisticsProblem problem = new LogisticsProblem(depot, stops);

        GeneticAlgorithmResult result = new GeneticAlgorithm(new Random(42))
                .run(0.1, 50, 30, problem, 3);

        Individual best = result.getBestIndividual();
        assertNotNull(best);
        assertEquals(depot, best.getDepot());
        assertEquals(stops.size(), best.getStops().size());
        assertTrue(best.getStops().containsAll(stops));
        assertEquals(best.calculateDistance(), result.getBestDistance(), 0.0001);
        assertTrue(result.getAverageDistance() > 0);
        assertTrue(result.getAverageFitness() > 0);
        assertEquals(50, result.getGenerations());
        assertEquals(30, result.getPopulationSize());

        List<Location> fullRoute = best.getFullRoute();
        assertEquals(depot, fullRoute.getFirst());
        assertEquals(depot, fullRoute.getLast());
    }
}
