package highlevel;

import java.util.Collections;
import java.util.List;

import comparator.ObjectiveValueComparator;
import comparator.SequenceFitnessComparator;
import entities.HeuristicSequence;

public class DispersionCalculator {
    public static final int CENTRAL_BEST = 1;
    public static final int CENTRAL_MEAN = 2;
    public static final int CENTRAL_MEDIAN = 3;
    private static int CENTRAL_DEFAULT = CENTRAL_MEAN;

    public static double calculatePopulationDispersion(List<HeuristicSequence> population) {
        HeuristicSequence centralPoint = getCentralChromosome(population, CENTRAL_DEFAULT);
        return calculatePopulationDispersion(centralPoint, population);
    }

    public static double calculatePopulationDispersion(HeuristicSequence centralPoint,
            List<HeuristicSequence> population) {
        if (population.get(0).getMasterPlan() != null)
            return calculateHammingDispersion(centralPoint, population);

        return calculateFitnessDispersion(centralPoint, population);
    }

    public static int calculateHammingDispersion(HeuristicSequence centralPoint,
            List<HeuristicSequence> population) {
        int dispersion = 0;

        for (HeuristicSequence chromosome : population) {
            if (chromosome.equals(centralPoint))
                continue;
            dispersion += DistanceCalculator.calculateHammingDistance(centralPoint.getMasterPlan(),
                    chromosome.getMasterPlan());
        }

        return dispersion;
    }

    public static double calculateFitnessDispersion(HeuristicSequence centralPoint,
            List<HeuristicSequence> population) {
        double dispersion = 0;
        for (HeuristicSequence ch : population) {
            if (ch.equals(centralPoint))
                continue;

            dispersion += Math.abs(ch.getFitness() - centralPoint.getFitness());
        }
        return dispersion;
    }

    public static int calculateSequenceDispersion(HeuristicSequence centralPoint, List<HeuristicSequence> population) {
        int dispersion = 0;
        for (HeuristicSequence ch : population) {
            if (ch.equals(centralPoint))
                continue;
            List<Integer> centralSeq = centralPoint.getHeuristicSequence();
            List<Integer> chSeq = ch.getHeuristicSequence();

            int centralSeqSize = centralSeq.size();
            int chSeqSize = chSeq.size();
            if (centralSeqSize != chSeqSize) {
                dispersion++;
                continue;
            }
            for (int i = 0; i < centralSeqSize; i++) {
                int centralGene = centralSeq.get(i);
                int chGene = chSeq.get(i);
                if (centralGene != chGene) {
                    dispersion++;
                    break;
                }
            }
        }
        return dispersion;
    }

    public static int calculateGeneDispersion(HeuristicSequence centralPoint, List<HeuristicSequence> population) {
        int dispersion = 0;
        for (HeuristicSequence ch : population) {
            if (ch.equals(centralPoint))
                continue;
            List<Integer> centralSeq = centralPoint.getHeuristicSequence();
            List<Integer> chSeq = ch.getHeuristicSequence();

            int centralSeqSize = centralSeq.size();
            int chSeqSize = chSeq.size();
            int maxLength = Math.min(centralSeqSize, chSeqSize);

            for (int i = 0; i < maxLength; i++) {
                if (centralSeqSize > i + 1 || chSeqSize > i + 1) {
                    dispersion++;
                    continue;
                }

                int centralGene = centralSeq.get(i);
                int chGene = chSeq.get(i);
                if (centralGene != chGene)
                    dispersion++;
            }
        }
        return dispersion;
    }

    public static HeuristicSequence getCentralChromosome(List<HeuristicSequence> population, int CENTRAL_CHROMOSOME) {
        List<HeuristicSequence> populationClone = PopulationManager.clonePopulation(population);
        HeuristicSequence centralChromosome = populationClone.get(0);
        switch (CENTRAL_CHROMOSOME) {
            case CENTRAL_BEST:
                return getBestChromosome(populationClone);
            case CENTRAL_MEAN:
                return getMeanFitnessChromosome(populationClone);
            case CENTRAL_MEDIAN:
                return getMedianFitnessChromosome(populationClone);
        }
        return centralChromosome;
    }
    
    public static HeuristicSequence getCentralChromosome(List<HeuristicSequence> population) {
        List<HeuristicSequence> populationClone = PopulationManager.clonePopulation(population);
        HeuristicSequence centralChromosome = populationClone.get(0);
        switch (CENTRAL_DEFAULT) {
            case CENTRAL_BEST:
                return getBestChromosome(populationClone);
            case CENTRAL_MEAN:
                return getMeanFitnessChromosome(populationClone);
            case CENTRAL_MEDIAN:
                return getMedianFitnessChromosome(populationClone);
        }
        return centralChromosome;
    }

    private static HeuristicSequence getBestChromosome(List<HeuristicSequence> population) {
        if (population.get(0).getMasterPlan() != null)
            return getBestChWithMasterPlan(population);

        return getBestChWithSequence(population);
    }

    // @TODO: Refactor use seq fitness
    private static HeuristicSequence getBestChWithMasterPlan(List<HeuristicSequence> population) {
        Collections.sort(population, new ObjectiveValueComparator());
        return population.get(0);
    }

    private static HeuristicSequence getBestChWithSequence(List<HeuristicSequence> population) {
        Collections.sort(population, new SequenceFitnessComparator());
        return population.get(0);
    }

    private static HeuristicSequence getMeanFitnessChromosome(List<HeuristicSequence> population) {
        if (population.get(0).getMasterPlan() != null)
            return getMeanFitnessChWithMasterPlan(population);

        return getMeanFitnessChWithSequence(population);
    }

    private static HeuristicSequence getMeanFitnessChWithMasterPlan(List<HeuristicSequence> population) {
        HeuristicSequence meanChromosome = null;

        double totalFitness = 0;
        for (HeuristicSequence ch : population) {
            totalFitness += ch.getMasterPlan().getObjectiveValue();
        }
        double meanFitness = totalFitness / (double) population.size();

        Collections.sort(population, new ObjectiveValueComparator());
        for (HeuristicSequence ch : population) {
            if (ch.getMasterPlanFitness() >= meanFitness) {
                meanChromosome = ch;
                break;
            }
        }

        // @TODO: Remove quick fix
        if (meanChromosome == null)
            meanChromosome = population.get(population.size() / 2); // select the median chromosome sorted by fitness

        return meanChromosome;
    }

    private static HeuristicSequence getMeanFitnessChWithSequence(List<HeuristicSequence> population) {
        double totalFitness = 0;
        for (HeuristicSequence ch : population) {
            totalFitness += ch.getFitness();
        }

        double meanFitness = totalFitness / (double) population.size();

        Collections.sort(population, new SequenceFitnessComparator());

        HeuristicSequence meanChromosome = null;
        for (HeuristicSequence ch : population) {
            if (ch.getFitness() >= meanFitness) {
                meanChromosome = ch;
                break;
            }
        }

        if (meanChromosome == null)
            meanChromosome = population.get(population.size() / 2);

        return meanChromosome;
    }

    private static HeuristicSequence getMedianFitnessChromosome(List<HeuristicSequence> population) {
        if (population.get(0).getMasterPlan() != null)
            return getMedianFitnessChWithMasterPlan(population);

        return getMedianFitnessChWithSequence(population);
    }

    private static HeuristicSequence getMedianFitnessChWithMasterPlan(List<HeuristicSequence> population) {
        Collections.sort(population, new ObjectiveValueComparator());
        int medianIdx = population.size() / 2;
        return population.get(medianIdx);
    }

    private static HeuristicSequence getMedianFitnessChWithSequence(List<HeuristicSequence> population) {
        Collections.sort(population, new SequenceFitnessComparator());
        int medianIdx = population.size() / 2;
        return population.get(medianIdx);
    }

    public static void setCentralChromosome(int id) {
        CENTRAL_DEFAULT = id;
    }
}
