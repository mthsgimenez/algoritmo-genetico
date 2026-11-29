package dev.mthsgimenez.geneticalgorithm.core;

import lombok.Getter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Getter
public class Population {

    private final List<Individual> individuals;

    public Population() {
        this.individuals = new ArrayList<>();
    }

    public void addIndividual(Individual individual) {
        individuals.add(individual);
    }

    public Individual getBestIndividual() {
        return individuals.stream()
                .max(Comparator.comparingDouble(Individual::getFitness))
                .orElseThrow(() -> new IllegalStateException("Population is empty"));
    }

    public Individual getWorstIndividual() {
        return individuals.stream()
                .min(Comparator.comparingDouble(Individual::getFitness))
                .orElseThrow(() -> new IllegalStateException("Population is empty"));
    }

    public Individual getAverageIndividual() {
        double averageDistance = getAverageDistance();
        return individuals.stream()
                .min(Comparator.comparingDouble((Individual individual) -> Math.abs(individual.calculateDistance() - averageDistance))
                        .thenComparingDouble(Individual::calculateDistance)
                        .thenComparingDouble(Individual::getFitness))
                .orElseThrow(() -> new IllegalStateException("Population is empty"));
    }

    public GenerationSnapshot snapshot(int generation) {
        return new GenerationSnapshot(
                generation,
                getBestIndividual().copy(),
                getWorstIndividual().copy(),
                getAverageIndividual().copy(),
                getAverageDistance(),
                getAverageFitness()
        );
    }

    public double getAverageDistance() {
        return individuals.stream()
                .mapToDouble(Individual::calculateDistance)
                .average()
                .orElse(0.0);
    }

    public double getAverageFitness() {
        return individuals.stream()
                .mapToDouble(Individual::getFitness)
                .average()
                .orElse(0.0);
    }

    public int size() {
        return individuals.size();
    }
}
