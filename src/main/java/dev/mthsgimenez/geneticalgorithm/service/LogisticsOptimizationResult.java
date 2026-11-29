package dev.mthsgimenez.geneticalgorithm.service;

import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithmResult;
import dev.mthsgimenez.geneticalgorithm.core.Location;
import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;

import java.util.List;

public record LogisticsOptimizationResult(
        GeneticAlgorithmParameters parameters,
        Location depot,
        List<Location> stops,
        GeneticAlgorithmResult algorithmResult,
        List<Location> fullRoute
) {

    public double getBestDistance() {
        return algorithmResult.getBestDistance();
    }

    public double getAverageDistance() {
        return algorithmResult.getAverageDistance();
    }

    public double getAverageFitness() {
        return algorithmResult.getAverageFitness();
    }

    public int getGenerations() {
        return algorithmResult.getGenerations();
    }

    public int getPopulationSize() {
        return algorithmResult.getPopulationSize();
    }
}
