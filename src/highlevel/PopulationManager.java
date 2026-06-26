package highlevel;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.Subspecialty;
import lowlevel.LowLevelHeuristics;

public class PopulationManager {
    public static double calculateAvgFitness(List<HeuristicSequence> population) {
        double fitnessSum = 0;
        for (HeuristicSequence seq : population) {
            fitnessSum += seq.getMasterPlan().getObjectiveValue();
        }
        return fitnessSum / population.size();
    }

    public static void printPopulation(List<HeuristicSequence> population) {
        int count = 0;
        for (HeuristicSequence ch : population) {
            System.out.print(count + " - ");
            LoopOutput.print(count + " - ");
            printChromosome(ch);
            count++;
        }
        System.out.println("---------------");
    }

    public static void printChromosome(HeuristicSequence chromosome) {
        List<Integer> seq = chromosome.getHeuristicSequence();
        for (Integer i : seq) {
//            System.out.print(i + " ");
            System.out.print(i + (LowLevelHeuristics.getExplorationPool().contains(i) ? "R" : "I") + " ");
            LoopOutput.print(i + (LowLevelHeuristics.getExplorationPool().contains(i) ? "R" : "I") + " ");
        }
        System.out.println("- " + chromosome.getFitness());
        LoopOutput.println("- " + chromosome.getFitness());
    }

    public static int getWorstChromosomeIdx(List<HeuristicSequence> population) {
        double worstSoln = Double.NEGATIVE_INFINITY;
        int worstIdx = -1;
        for (int j = 0; j < population.size(); j++) {
            HeuristicSequence ch = population.get(j);
//            if (i == 1)
//                System.out.println(fitness);
            if (ch.getFitness() > worstSoln) {
                worstSoln = ch.getFitness();
                worstIdx = j;
            }
        }

        if (worstIdx < 0) {
            System.out.println("Error! Invalid population worst.");
            System.exit(1);
        }
        return worstIdx;
    }

    public static int getBestChromosomeIdx(List<HeuristicSequence> population) {
//      System.out.println("Population");
        double popBest = Double.POSITIVE_INFINITY;
        int bestIdx = -1;
        for (int i = 0; i < population.size(); i++) {
            HeuristicSequence ch = population.get(i);
//    if (i == 1)
//          System.out.println(fitness);
            if (ch.getFitness() < popBest) {
                popBest = ch.getFitness();
                bestIdx = i;
            }
        }

        if (bestIdx < 0) {
            System.out.println("Error! Invalid best index.");
            System.exit(1);
        }

        return bestIdx;
    }

    public static List<HeuristicSequence> getUniqueSequences(List<HeuristicSequence> population) {
        Map<List<Integer>, List<HeuristicSequence>> groupedSequences = new HashMap<>();

        List<HeuristicSequence> populationClone = clonePopulation(population);
        Iterator<HeuristicSequence> itr = populationClone.iterator();
        while (itr.hasNext()) {
            HeuristicSequence ch = itr.next();
            List<Integer> seq = ch.getHeuristicSequence();

            boolean hasGrouped = false;
            for (Map.Entry<List<Integer>, List<HeuristicSequence>> entry : groupedSequences.entrySet()) {
                List<Integer> key = entry.getKey();
                
                boolean isSame;
                if (seq.size() != key.size()) {
                    isSame = false;
                } else {
                    isSame = true;
                    for (int i = 0; i < key.size(); i++) {
                        if (seq.get(i) != key.get(i))
                            isSame = false;
                    }
                }
                
                if (isSame) {
                    List<HeuristicSequence> value = entry.getValue();
                    value.add(ch);
                    hasGrouped = true;
                    itr.remove();
                    break;
                }
            }

            if (!hasGrouped)
                groupedSequences.put(seq, new ArrayList<>(Arrays.asList(ch)));
        }

        List<HeuristicSequence> uniqueSequences = new ArrayList<>(groupedSequences.size());
        for (Map.Entry<List<Integer>, List<HeuristicSequence>> entry : groupedSequences.entrySet()) {
            List<HeuristicSequence> value = entry.getValue();
            HeuristicSequence s = value.get(0);
            uniqueSequences.add(s);
        }
        
        return uniqueSequences;
    }
    
    public static List<HeuristicSequence> getUniqueFitnessSequences(List<HeuristicSequence> population) {
        Map<Double, List<HeuristicSequence>> groupedSequences = new HashMap<>();

        List<HeuristicSequence> populationClone = clonePopulation(population);
        Iterator<HeuristicSequence> itr = populationClone.iterator();
        while (itr.hasNext()) {
            HeuristicSequence ch = itr.next();
            double chFit = ch.getFitness();

            boolean hasGrouped = false;
            for (Map.Entry<Double, List<HeuristicSequence>> entry : groupedSequences.entrySet()) {
                double key = entry.getKey();
                
                boolean isSame = true;
                if (chFit != key)
                    isSame = false;
                
                if (isSame) {
                    List<HeuristicSequence> value = entry.getValue();
                    value.add(ch);
                    hasGrouped = true;
                    itr.remove();
                    break;
                }
            }

            if (!hasGrouped)
                groupedSequences.put(chFit, new ArrayList<>(Arrays.asList(ch)));
        }

        List<HeuristicSequence> uniqueFitnessSequences = new ArrayList<>(groupedSequences.size());
        for (Map.Entry<Double, List<HeuristicSequence>> entry : groupedSequences.entrySet()) {
            List<HeuristicSequence> value = entry.getValue();
            HeuristicSequence s = value.get(0);
            uniqueFitnessSequences.add(s);
        }
        
        return uniqueFitnessSequences;
    }
    
    public static Map<Double, Integer> countFitnessDiversity(List<HeuristicSequence> population) {
        Map<Double, Integer> countMap = new HashMap<Double, Integer>(); // <fitness, count>
        
        List<HeuristicSequence> populationClone = clonePopulation(population);
        Iterator<HeuristicSequence> itr = populationClone.iterator();
        while (itr.hasNext()) {
            HeuristicSequence ch = itr.next();
            double chFitness = ch.getFitness();
            
            boolean hasFoundMatch = false;
            for (Map.Entry<Double, Integer> entry : countMap.entrySet()) {
                double entryFitness = entry.getKey();
                if (chFitness == entryFitness) {
                    entry.setValue(entry.getValue() + 1);
                    hasFoundMatch = true;
//                    itr.remove();
                    break;
                }
            }
            
            if (!hasFoundMatch)
                countMap.put(chFitness, 1);
        }
        
        return countMap;
    }

    public static List<HeuristicSequence> clonePopulation(List<HeuristicSequence> population) {
        List<HeuristicSequence> populationClone = new ArrayList<>(population.size());
        for (HeuristicSequence ch : population) {
            populationClone.add(ch.copy());
        }
        return populationClone;
    }
}
