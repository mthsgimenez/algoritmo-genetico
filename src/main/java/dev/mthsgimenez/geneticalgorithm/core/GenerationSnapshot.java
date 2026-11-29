package dev.mthsgimenez.geneticalgorithm.core;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class GenerationSnapshot {

    private final int generation;
    private final Individual bestIndividual;
    private final Individual worstIndividual;
    private final Individual averageIndividual;
    private final double averageDistance;
    private final double averageFitness;
}
