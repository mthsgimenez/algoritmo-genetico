package dev.mthsgimenez.geneticalgorithm.core;

import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Getter
@Setter
public class Population {

    private List<Individual> individuals;

    public Population() {
        this.individuals = new ArrayList<>();
    }

    public void addIndividual(Individual individual) {
        individuals.add(individual);
    }

    public Individual getBestIndividual() {
        return individuals.stream().max(
                Comparator.comparingDouble(Individual::getFitness)
        ).orElseThrow();
    }

    public int size() {
        return individuals.size();
    }
}
