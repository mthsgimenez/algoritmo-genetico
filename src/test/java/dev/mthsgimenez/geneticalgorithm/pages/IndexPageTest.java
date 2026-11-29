package dev.mthsgimenez.geneticalgorithm.pages;

import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithmResult;
import dev.mthsgimenez.geneticalgorithm.core.Individual;
import dev.mthsgimenez.geneticalgorithm.core.Location;
import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;
import dev.mthsgimenez.geneticalgorithm.service.GeneticAlgorithmService;
import dev.mthsgimenez.geneticalgorithm.service.LogisticsOptimizationResult;
import org.junit.jupiter.api.Test;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.BindingResult;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class IndexPageTest {

    @Test
    void getIndexAddsDefaultParametersWithoutCallingService() {
        GeneticAlgorithmService service = mock(GeneticAlgorithmService.class);
        IndexPage controller = new IndexPage(service);
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.getIndex(model);

        assertEquals("index", view);
        GeneticAlgorithmParameters parameters = assertInstanceOf(GeneticAlgorithmParameters.class, model.get("parameters"));
        assertEquals(0.02, parameters.getMutationRate());
        assertEquals(1000, parameters.getGenerations());
        assertEquals(100, parameters.getPopulationSize());
        assertEquals(3, parameters.getTournamentSize());
        assertNotNull(parameters.getPointsJson());
        assertEquals(parameters.getPointsJson(), model.get("pointsJson"));
        verifyNoInteractions(service);
    }

    @Test
    void runDelegatesToServiceAndAddsSolution() {
        GeneticAlgorithmService service = mock(GeneticAlgorithmService.class);
        IndexPage controller = new IndexPage(service);
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        LogisticsOptimizationResult solution = buildSolution(parameters);
        when(service.optimize(parameters)).thenReturn(solution);
        when(service.toRouteJson(solution.fullRoute())).thenReturn("[{\"id\":\"CD\",\"x\":0.0,\"y\":0.0}]");
        when(service.toSnapshotsJson(solution.algorithmResult().getGenerationSnapshots())).thenReturn("[]");

        ExtendedModelMap model = new ExtendedModelMap();
        BindingResult bindingResult = new BeanPropertyBindingResult(parameters, "parameters");

        String view = controller.run(parameters, bindingResult, model);

        assertEquals("index", view);
        assertSame(solution, model.get("solution"));
        assertNull(model.get("error"));
        assertEquals(parameters.getPointsJson(), model.get("pointsJson"));
        assertNotNull(model.get("routeJson"));
        assertEquals("[]", model.get("snapshotsJson"));
        verify(service).optimize(parameters);
        verify(service).toRouteJson(solution.fullRoute());
        verify(service).toSnapshotsJson(solution.algorithmResult().getGenerationSnapshots());
    }

    @Test
    void runWithBindingErrorsDoesNotCallService() {
        GeneticAlgorithmService service = mock(GeneticAlgorithmService.class);
        IndexPage controller = new IndexPage(service);
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        BindingResult bindingResult = new BeanPropertyBindingResult(parameters, "parameters");
        bindingResult.reject("invalid");
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.run(parameters, bindingResult, model);

        assertEquals("index", view);
        assertEquals("Revise os valores informados no formulário.", model.get("error"));
        assertNull(model.get("solution"));
        verifyNoInteractions(service);
    }

    @Test
    void runShowsServiceValidationError() {
        GeneticAlgorithmService service = mock(GeneticAlgorithmService.class);
        IndexPage controller = new IndexPage(service);
        GeneticAlgorithmParameters parameters = GeneticAlgorithmParameters.defaults();
        when(service.optimize(parameters)).thenThrow(new IllegalArgumentException("Parâmetro inválido."));

        ExtendedModelMap model = new ExtendedModelMap();
        BindingResult bindingResult = new BeanPropertyBindingResult(parameters, "parameters");

        String view = controller.run(parameters, bindingResult, model);

        assertEquals("index", view);
        assertEquals("Parâmetro inválido.", model.get("error"));
        assertNull(model.get("solution"));
    }

    private LogisticsOptimizationResult buildSolution(GeneticAlgorithmParameters parameters) {
        Location depot = new Location("CD", 0.0, 0.0);
        Location stop = new Location("P1", 1.0, 1.0);
        Individual best = new Individual(depot, List.of(stop));
        GeneticAlgorithmResult algorithmResult = new GeneticAlgorithmResult(best, 2.0, 3.0, 0.5, 10, 50, List.of());
        return new LogisticsOptimizationResult(
                parameters,
                depot,
                List.of(stop),
                algorithmResult,
                List.of(depot, stop, depot)
        );
    }
}
