package dev.mthsgimenez.geneticalgorithm.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class GeneticAlgorithm {

    private final Random random;

    public GeneticAlgorithm() {
        this(new Random());
    }

    public GeneticAlgorithm(Random random) {
        this.random = random;
    }

    private Individual generateRandomIndividual(LogisticsProblem problem) {
        List<Location> stops = problem.stopsAsMutableList();
        Collections.shuffle(stops, random);
        return new Individual(problem.depot(), stops);
    }

    private Population generatePopulation(LogisticsProblem problem, int populationSize) {
        Population population = new Population();
        for (int i = 0; i < populationSize; i++) {
            population.addIndividual(generateRandomIndividual(problem));
        }
        return population;
    }

    private Individual tournamentSelection(Population population, int tournamentSize) {
        Individual best = null;
        int boundedTournamentSize = Math.max(1, Math.min(tournamentSize, population.size()));

        for (int i = 0; i < boundedTournamentSize; i++) {
            int index = random.nextInt(population.size());
            Individual candidate = population.getIndividuals().get(index);
            if (best == null || candidate.getFitness() > best.getFitness()) {
                best = candidate;
            }
        }

        return best;
    }

    private Individual crossoverOX(Individual parent1, Individual parent2) {
        List<Location> p1 = new ArrayList<>(parent1.getStops());
        List<Location> p2 = new ArrayList<>(parent2.getStops());
        int size = p1.size();

        if (size < 2) {
            return parent1.copy();
        }

        int start = random.nextInt(size);
        int end = random.nextInt(size);

        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        List<Location> childStops = new ArrayList<>(Collections.nCopies(size, null));

        for (int i = start; i <= end; i++) {
            childStops.set(i, p1.get(i));
        }

        int position = (end + 1) % size;

        for (int i = 0; i < size; i++) {
            Location gene = p2.get((end + 1 + i) % size);
            if (!childStops.contains(gene)) {
                childStops.set(position, gene);
                position = (position + 1) % size;
            }
        }

        return new Individual(parent1.getDepot(), childStops);
    }

    private void mutate(Individual individual, double mutationRate) {
        List<Location> stops = individual.mutableStops();
        if (stops.size() < 2 || random.nextDouble() >= mutationRate) {
            return;
        }

        int i = random.nextInt(stops.size());
        int j = random.nextInt(stops.size());

        int start = Math.min(i, j);
        int end = Math.max(i, j);

        while (start < end) {
            Collections.swap(stops, start, end);
            start++;
            end--;
        }
    }

    public GeneticAlgorithmResult run(double mutationRate, int generations, int populationSize, LogisticsProblem problem, int tournamentSize) {
        validateInputs(mutationRate, generations, populationSize, problem, tournamentSize);

        int completedGenerations = Math.max(generations, 0);
        Set<Integer> targetGenerations = new LinkedHashSet<>();
        if (completedGenerations > 0) {
            targetGenerations.add(1);
            targetGenerations.add(Math.max(1, completedGenerations / 2));
            targetGenerations.add(completedGenerations);
        }
        List<GenerationSnapshot> snapshots = new ArrayList<>();

        Population population = generatePopulation(problem, populationSize);
        Individual bestOfAll = population.getBestIndividual().copy();

        for (int generation = 0; generation < completedGenerations; generation++) {
            Individual best = population.getBestIndividual();
            if (best.getFitness() > bestOfAll.getFitness()) {
                bestOfAll = best.copy();
            }

            Population newPopulation = new Population();
            newPopulation.addIndividual(best.copy());

            while (newPopulation.size() < populationSize) {
                Individual p1 = tournamentSelection(population, tournamentSize);
                Individual p2 = tournamentSelection(population, tournamentSize);
                Individual child = crossoverOX(p1, p2);
                mutate(child, mutationRate);
                newPopulation.addIndividual(child);
            }

            population = newPopulation;

            int generationNumber = generation + 1;
            if (targetGenerations.contains(generationNumber)) {
                snapshots.add(population.snapshot(generationNumber));
            }
        }

        Individual finalBest = population.getBestIndividual();
        if (finalBest.getFitness() > bestOfAll.getFitness()) {
            bestOfAll = finalBest.copy();
        }

        snapshots.sort(Comparator.comparingInt(GenerationSnapshot::getGeneration));

        return new GeneticAlgorithmResult(
                bestOfAll,
                bestOfAll.calculateDistance(),
                population.getAverageDistance(),
                population.getAverageFitness(),
                completedGenerations,
                populationSize,
                List.copyOf(snapshots)
        );
    }

    private void validateInputs(double mutationRate, int generations, int populationSize, LogisticsProblem problem, int tournamentSize) {
        if (problem == null) {
            throw new IllegalArgumentException("problem must not be null");
        }
        if (mutationRate < 0.0 || mutationRate > 1.0) {
            throw new IllegalArgumentException("mutationRate must be between 0 and 1");
        }
        if (generations < 0) {
            throw new IllegalArgumentException("generations must be >= 0");
        }
        if (populationSize <= 0) {
            throw new IllegalArgumentException("populationSize must be > 0");
        }
        if (tournamentSize <= 0) {
            throw new IllegalArgumentException("tournamentSize must be > 0");
        }
    }
}
