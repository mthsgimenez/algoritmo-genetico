package dev.mthsgimenez.geneticalgorithm.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public class GeneticAlgorithm {

    private final Random random = new Random();

    private Individual generateRandomIndividual(List<DeliveryPoint> points, Random random) {
        List<DeliveryPoint> route = new ArrayList<>(points);

        Collections.shuffle(route, random);

        return new Individual(route);
    }

    private Population generatePopulation(List<DeliveryPoint> points, int populationSize, Random random) {
        Population population = new Population();

        for (int i = 0; i < populationSize; i++) {
            Individual individual = generateRandomIndividual(points, random);
            population.addIndividual(individual);
        }

        return population;
    }

    private Individual tournamentSelection(Population population, int tournamentSize, Random random) {
        Individual best = null;

        for (int i = 0; i < tournamentSize; i++) {
            int index = random.nextInt(population.size());

            Individual candidate = population.getIndividuals().get(index);

            if (best == null || candidate.getFitness() > best.getFitness()) {
                best = candidate;
            }
        }

        return best;
    }

    private Individual crossoverOX(Individual parent1, Individual parent2, Random random) {
        List<DeliveryPoint> p1 = parent1.getRoute();
        List<DeliveryPoint> p2 = parent2.getRoute();

        int size = p1.size();

        int start = random.nextInt(size);
        int end = random.nextInt(size);

        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        List<DeliveryPoint> child = new ArrayList<>(Collections.nCopies(size, null));

        for (int i = start; i <= end; i++) {
            child.set(i, p1.get(i));
        }

        int position = (end + 1) % size;

        for (int i = 0; i < size; i++) {
            DeliveryPoint gene = p2.get((end + 1 + i) % size);

            if (!child.contains(gene)) {
                child.set(position, gene);
                position = (position + 1) % size;
            }
        }

        return new Individual(child);
    }

    private void mutate(Individual individual, Random random, Double mutationRate) {
        if (random.nextDouble() < mutationRate) {
            List<DeliveryPoint> route = individual.getRoute();

            int i = random.nextInt(route.size());
            int j = random.nextInt(route.size());

            int start = Math.min(i, j);
            int end = Math.max(i, j);

            while (start < end) {
                Collections.swap(route, start, end);

                start++;
                end--;
            }
        }
    }

    public Individual run(Double mutationRate, Integer generations, Integer populationSIze, List<DeliveryPoint> points, Integer tournamentSize) {
        Population population = generatePopulation(points, populationSIze, random);
        Individual bestOfAll = null;

        for (int generation = 0; generation < generations; generation++) {
            Individual best = population.getBestIndividual();

            if (bestOfAll == null || best.getFitness() > bestOfAll.getFitness()) {
                bestOfAll = best;
            }

            Population newPopulation = new Population();
            newPopulation.addIndividual(new Individual(best.getRoute()));

            while (newPopulation.size() < populationSIze) {
                Individual p1 = tournamentSelection(population, tournamentSize, random);
                Individual p2 = tournamentSelection(population, tournamentSize, random);

                Individual child = crossoverOX(p1, p2, random);

                mutate(child, random, mutationRate);

                newPopulation.addIndividual(child);
            }

            population = newPopulation;
        }

        return bestOfAll;
    }
}
