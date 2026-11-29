package dev.mthsgimenez.geneticalgorithm.core;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GeneticAlgorithmResult {

    private final Individual bestIndividual;
    private final double bestDistance;
    private final double averageDistance;
    private final double averageFitness;
    private final int generations;
    private final int populationSize;
}
