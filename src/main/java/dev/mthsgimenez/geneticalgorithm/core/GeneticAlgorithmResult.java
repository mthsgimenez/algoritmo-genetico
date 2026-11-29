package dev.mthsgimenez.geneticalgorithm.core;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class GeneticAlgorithmResult {

    private final Individual bestIndividual;
    private final double bestDistance;
    private final double averageDistance;
    private final double averageFitness;
    private final int generations;
    private final int populationSize;
    private final List<GenerationSnapshot> generationSnapshots;
}
