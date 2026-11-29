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
