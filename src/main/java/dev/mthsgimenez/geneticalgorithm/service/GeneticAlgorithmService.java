package dev.mthsgimenez.geneticalgorithm.service;

import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithm;
import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithmResult;
import dev.mthsgimenez.geneticalgorithm.core.Location;
import dev.mthsgimenez.geneticalgorithm.core.LogisticsProblem;
import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GeneticAlgorithmService {

    public LogisticsOptimizationResult optimize(GeneticAlgorithmParameters parameters) {
        validate(parameters);

        Location depot = new Location("CD", 0.0, 0.0);
        List<Location> stops = List.of(
                new Location("P1", 2.0, 3.0),
                new Location("P2", 5.0, 8.0),
                new Location("P3", 8.0, 4.0),
                new Location("P4", 6.0, 1.0),
                new Location("P5", 1.0, 7.0),
                new Location("P6", 9.0, 9.0),
                new Location("P7", 3.0, 5.0)
        );

        LogisticsProblem problem = new LogisticsProblem(depot, stops);

        GeneticAlgorithmResult result = new GeneticAlgorithm().run(
                parameters.getMutationRate(),
                parameters.getGenerations(),
                parameters.getPopulationSize(),
                problem,
                parameters.getTournamentSize()
        );

        return new LogisticsOptimizationResult(
                parameters,
                depot,
                stops,
                result,
                result.getBestIndividual().getFullRoute()
        );
    }

    private void validate(GeneticAlgorithmParameters parameters) {
        if (parameters == null) {
            throw new IllegalArgumentException("Parâmetros do algoritmo são obrigatórios.");
        }

        Double mutationRate = parameters.getMutationRate();
        if (mutationRate == null || Double.isNaN(mutationRate) || Double.isInfinite(mutationRate)
                || mutationRate < 0.0 || mutationRate > 1.0) {
            throw new IllegalArgumentException("Taxa de mutação deve estar entre 0 e 1.");
        }

        Integer generations = parameters.getGenerations();
        if (generations == null || generations < 1) {
            throw new IllegalArgumentException("Gerações deve ser maior que zero.");
        }

        Integer populationSize = parameters.getPopulationSize();
        if (populationSize == null || populationSize < 1) {
            throw new IllegalArgumentException("Tamanho da população deve ser maior que zero.");
        }

        Integer tournamentSize = parameters.getTournamentSize();
        if (tournamentSize == null || tournamentSize < 1) {
            throw new IllegalArgumentException("Tamanho do torneio deve ser maior que zero.");
        }

        if (tournamentSize > populationSize) {
            throw new IllegalArgumentException("Tamanho do torneio não pode ser maior que a população.");
        }
    }
}
