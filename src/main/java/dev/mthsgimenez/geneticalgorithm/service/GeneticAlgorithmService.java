package dev.mthsgimenez.geneticalgorithm.service;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;
import dev.mthsgimenez.geneticalgorithm.core.GenerationSnapshot;
import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithm;
import dev.mthsgimenez.geneticalgorithm.core.GeneticAlgorithmResult;
import dev.mthsgimenez.geneticalgorithm.core.Individual;
import dev.mthsgimenez.geneticalgorithm.core.Location;
import dev.mthsgimenez.geneticalgorithm.core.LogisticsProblem;
import dev.mthsgimenez.geneticalgorithm.pages.dto.GeneticAlgorithmParameters;
import dev.mthsgimenez.geneticalgorithm.pages.dto.LocationInput;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class GeneticAlgorithmService {

    private final ObjectMapper objectMapper;

    public GeneticAlgorithmService(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public String toRouteJson(List<Location> route) {
        List<LocationInput> inputs = route == null ? List.of() : route.stream()
                .map(location -> new LocationInput(location.getId(), location.getX(), location.getY()))
                .toList();
        return objectMapper.writeValueAsString(inputs);
    }

    public String toSnapshotsJson(List<GenerationSnapshot> snapshots) {
        List<GenerationSnapshotView> views = snapshots == null ? List.of() : snapshots.stream()
                .map(snapshot -> new GenerationSnapshotView(
                        snapshot.getGeneration(),
                        toIndividualView("Melhor", snapshot.getBestIndividual()),
                        toIndividualView("Médio", snapshot.getAverageIndividual()),
                        toIndividualView("Pior", snapshot.getWorstIndividual())
                ))
                .toList();
        return objectMapper.writeValueAsString(views);
    }

    private IndividualView toIndividualView(String label, Individual individual) {
        List<LocationInput> route = individual == null ? List.of() : individual.getFullRoute().stream()
                .map(location -> new LocationInput(location.getId(), location.getX(), location.getY()))
                .toList();
        double distance = individual == null ? 0.0 : individual.calculateDistance();
        double fitness = individual == null ? 0.0 : individual.getFitness();
        return new IndividualView(label, distance, fitness, route);
    }

    private record GenerationSnapshotView(int generation, IndividualView best, IndividualView average, IndividualView worst) {}
    private record IndividualView(String label, double distance, double fitness, List<LocationInput> route) {}

    public LogisticsOptimizationResult optimize(GeneticAlgorithmParameters parameters) {
        validate(parameters);

        List<Location> points = parsePoints(parameters.getPointsJson());
        Location depot = points.get(0);
        List<Location> stops = points.size() > 1 ? points.subList(1, points.size()) : List.of();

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

    private List<Location> parsePoints(String pointsJson) {
        String json = (pointsJson == null || pointsJson.isBlank())
                ? GeneticAlgorithmParameters.defaultPointsJson()
                : pointsJson;

        List<LocationInput> inputs;
        try {
            inputs = objectMapper.readValue(json, new TypeReference<List<LocationInput>>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException("Não foi possível ler os pontos do plano cartesiano.");
        }

        if (inputs == null || inputs.isEmpty()) {
            throw new IllegalArgumentException("Adicione pelo menos o CD no plano cartesiano.");
        }

        List<Location> points = new ArrayList<>();
        for (int i = 0; i < inputs.size(); i++) {
            LocationInput input = inputs.get(i);
            if (input == null || input.getX() == null || input.getY() == null
                    || !Double.isFinite(input.getX()) || !Double.isFinite(input.getY())) {
                throw new IllegalArgumentException("Todos os pontos devem ter coordenadas X e Y válidas.");
            }

            String id = (input.getId() == null || input.getId().isBlank())
                    ? (i == 0 ? "CD" : "P" + i)
                    : input.getId().trim();

            if (i == 0) {
                id = "CD";
            }

            points.add(new Location(id, input.getX(), input.getY()));
        }

        return points;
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
