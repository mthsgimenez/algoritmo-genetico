package dev.mthsgimenez.geneticalgorithm.pages.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class GeneticAlgorithmParameters {

    private Double mutationRate;
    private Integer generations;
    private Integer populationSize;
    private Integer tournamentSize;

    public static GeneticAlgorithmParameters defaults() {
        GeneticAlgorithmParameters parameters = new GeneticAlgorithmParameters();
        parameters.setMutationRate(0.02);
        parameters.setGenerations(1000);
        parameters.setPopulationSize(100);
        parameters.setTournamentSize(3);
        return parameters;
    }
}
