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
    private String pointsJson;

    public static GeneticAlgorithmParameters defaults() {
        GeneticAlgorithmParameters parameters = new GeneticAlgorithmParameters();
        parameters.setMutationRate(0.02);
        parameters.setGenerations(1000);
        parameters.setPopulationSize(100);
        parameters.setTournamentSize(3);
        parameters.setPointsJson(defaultPointsJson());
        return parameters;
    }

    public static String defaultPointsJson() {
        return "["
                + "{\"id\":\"CD\",\"x\":0.0,\"y\":0.0},"
                + "{\"id\":\"P1\",\"x\":2.0,\"y\":3.0},"
                + "{\"id\":\"P2\",\"x\":5.0,\"y\":8.0},"
                + "{\"id\":\"P3\",\"x\":8.0,\"y\":4.0},"
                + "{\"id\":\"P4\",\"x\":6.0,\"y\":1.0},"
                + "{\"id\":\"P5\",\"x\":1.0,\"y\":7.0},"
                + "{\"id\":\"P6\",\"x\":9.0,\"y\":9.0},"
                + "{\"id\":\"P7\",\"x\":3.0,\"y\":5.0}"
                + "]";
    }
}
