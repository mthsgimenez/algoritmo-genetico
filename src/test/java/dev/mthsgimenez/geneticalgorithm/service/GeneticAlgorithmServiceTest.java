package dev.mthsgimenez.geneticalgorithm.service;

import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GeneticAlgorithmServiceTest {

    @Test
    void optimizeReturnsSolutionWithFixedDepotAtBothEnds() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setGenerations(5);
        parameters.setPopulationSize(20);

        LogisticsOptimizationResult solution = new GeneticAlgorithmService().optimize(parameters);

        assertNotNull(solution);
        assertSame(parameters, solution.parameters());
        assertEquals("CD", solution.depot().getId());
        assertEquals(7, solution.stops().size());
        assertEquals(9, solution.fullRoute().size());
        assertEquals("CD", solution.fullRoute().get(0).getId());
        assertEquals("CD", solution.fullRoute().get(solution.fullRoute().size() - 1).getId());
        assertTrue(solution.getBestDistance() > 0);
        assertEquals(5, solution.getGenerations());
        assertEquals(20, solution.getPopulationSize());
    }

    @Test
    void optimizeRejectsInvalidMutationRate() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setMutationRate(1.5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new GeneticAlgorithmService().optimize(parameters)
        );

        assertEquals("Taxa de mutação deve estar entre 0 e 1.", exception.getMessage());
    }

    @Test
    void optimizeRejectsTournamentLargerThanPopulation() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setPopulationSize(5);
        parameters.setTournamentSize(6);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> new GeneticAlgorithmService().optimize(parameters)
        );

        assertEquals("Tamanho do torneio não pode ser maior que a população.", exception.getMessage());
    }
}
