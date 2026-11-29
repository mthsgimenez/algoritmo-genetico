package dev.mthsgimenez.geneticalgorithm.service;

import tools.jackson.databind.ObjectMapper;
import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GeneticAlgorithmServiceTest {

    private final GeneticAlgorithmService service = new GeneticAlgorithmService(new ObjectMapper());

    @Test
    void optimizeReturnsSolutionWithFixedDepotAtBothEnds() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setGenerations(5);
        parameters.setPopulationSize(20);

        LogisticsOptimizationResult solution = service.optimize(parameters);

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
    void optimizeUsesPointsFromPlaneInput() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setGenerations(1);
        parameters.setPopulationSize(10);
        parameters.setPointsJson("[{\"id\":\"CD\",\"x\":0,\"y\":0},{\"id\":\"P1\",\"x\":3,\"y\":4}]");

        LogisticsOptimizationResult solution = service.optimize(parameters);

        assertEquals("CD", solution.depot().getId());
        assertEquals(1, solution.stops().size());
        assertEquals("P1", solution.stops().get(0).getId());
        assertEquals(10.0, solution.getBestDistance(), 0.0001);
    }

    @Test
    void optimizeRejectsMissingPoints() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setPointsJson("[]");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.optimize(parameters)
        );

        assertEquals("Adicione pelo menos o CD no plano cartesiano.", exception.getMessage());
    }

    @Test
    void optimizeRejectsInvalidMutationRate() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setMutationRate(1.5);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> service.optimize(parameters)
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
                () -> service.optimize(parameters)
        );

        assertEquals("Tamanho do torneio não pode ser maior que a população.", exception.getMessage());
    }

    @Test
    void toSnapshotsJsonSerializesGenerationAndIndividuals() {
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        parameters.setGenerations(2);
        parameters.setPopulationSize(10);
        parameters.setPointsJson("[{\"id\":\"CD\",\"x\":0,\"y\":0},{\"id\":\"P1\",\"x\":1,\"y\":0},{\"id\":\"P2\",\"x\":2,\"y\":0}]");

        // use deterministic algorithm through service by creating snapshots from result
        GeneticAlgorithmService deterministicService = new GeneticAlgorithmService(new ObjectMapper());
        LogisticsOptimizationResult solution = deterministicService.optimize(parameters);

        String json = deterministicService.toSnapshotsJson(solution.algorithmResult().getGenerationSnapshots());

        assertTrue(json.contains("\"generation\""));
        assertTrue(json.contains("\"best\""));
        assertTrue(json.contains("\"average\""));
        assertTrue(json.contains("\"worst\""));
        assertTrue(json.contains("\"distance\""));
        assertTrue(json.contains("\"fitness\""));
        assertTrue(json.contains("\"route\""));
    }
}
