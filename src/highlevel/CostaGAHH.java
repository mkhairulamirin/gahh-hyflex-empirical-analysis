package highlevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import abstractclasses.Algorithm;
import comparator.ObjectiveValueComparator;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MasterPlan;
import entities.Output;
import llh.DDP;
import lowlevel.SolutionInitialization;
import main.MsspRun;

public class CostaGAHH extends Algorithm {
    public static final int ID = 6;
    private String testFilename = "CostaGAHH";

    private static final int POP_SIZE = 30;
    private static final int INIT_CH_LN = 22;
    private static final int DELTA_CH_LN = 11;
    private static final int MAX_ITER = 100;
    private static final int NUM_RUNS = 10;
    private static final double MX_RATE = 0.1;

    private static final double ELITE_RETAIN = 0.1;
    private static final double RESTART_ELITE_RETAIN = 0.5;
    private static final int MAX_SELECTION = 2;
    private static final int MAX_NON_IMPROV = 20;
    private static final double MAX_ADD_RND_MX_LN = 0.2;
    private static final double BEST_BEST_CX_PROB = 0.5;
    private static final double RM_WORST_MX_PROB = 0.65;

    private static List<Double> objVals = new ArrayList<>();
    private static List<Integer> hamDists = new ArrayList<>();
    public static List<Integer> llhUsages = new ArrayList<>();
    private static List<Double> dispersions = new ArrayList<>();
    private static List<Double> candidateSolns = new ArrayList<>();

    public CostaGAHH() {
        objVals.clear();
        hamDists.clear();
        llhUsages.clear();
        dispersions.clear();
        candidateSolns.clear();
    }

    @Override
    protected Output run(MasterPlan initMasterPlan) {
        MasterPlan bestDomainSoln = initMasterPlan.copy();
        DDP.prepareDDP(initMasterPlan);
        HighLevelStrategy.init(this);

        LoopOutput.println("Initial population");
        List<HeuristicSequence> population = SolutionInitialization.getRandomFixedLengthPopulation(POP_SIZE,
                INIT_CH_LN);
        for (HeuristicSequence popSeq : population) {
            MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, popSeq,
                    bestDomainSoln.getObjectiveValue());
            popSeq.setMasterPlan(popDomainSoln);
        }

        int count = 0;
        int nonImprovingCount = 0;
        while (!hasTimeExpired(bestDomainSoln.getObjectiveValue())) {
            LoopOutput.println("##### Run " + count + " #####");
            LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
            LoopOutput.println("Population");
            for (HeuristicSequence ch : population) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }
            objVals.add(bestDomainSoln.getObjectiveValue());
            dispersions.add(DispersionCalculator.calculatePopulationDispersion(population));

            if (MsspRun.IS_APPLY_POP) {
                LoopOutput.println("Applied population");
                for (HeuristicSequence popSeq : population) {
                    MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, popSeq,
                            bestDomainSoln.getObjectiveValue());
                    popSeq.setMasterPlan(popDomainSoln);
                }
            }

            Collections.sort(population, new ObjectiveValueComparator());

            // Retain top 10% to next population
            List<HeuristicSequence> eliteFromPopulation = new ArrayList<>();
            for (int i = 0; i < population.size() * ELITE_RETAIN; i++) {
                eliteFromPopulation.add(population.get(i));
            }
            LoopOutput.println("Elite individuals");
            for (HeuristicSequence ch : eliteFromPopulation) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            // The other 90% generated from crossover
            Map<HeuristicSequence, Integer> selectionFrequency = convertToSelectionFreq(population, MAX_SELECTION);
            List<HeuristicSequence> offspringPool = new ArrayList<>();
            while (offspringPool.size() < population.size() * (1 - ELITE_RETAIN)) {
                LoopOutput.println("Generate offspring at size " + offspringPool.size());
                offspringPool
                        .addAll(generateOffspring(selectionFrequency, bestDomainSoln, POP_SIZE - offspringPool.size()));
            }

            // Combine elite and cx offspring
            List<HeuristicSequence> combinedPopulation = new ArrayList<>();
            for (HeuristicSequence elite : eliteFromPopulation) {
                combinedPopulation.add(elite);
            }
            for (HeuristicSequence offspring : offspringPool) {
                combinedPopulation.add(offspring);
            }
            LoopOutput.println("Combined population");
            for (HeuristicSequence ch : combinedPopulation) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            // New population undergoes mutation
            mutatePopulation(combinedPopulation, INIT_CH_LN, INIT_CH_LN + DELTA_CH_LN, bestDomainSoln);
            LoopOutput.println("Mutated population");
            for (HeuristicSequence ch : combinedPopulation) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            Collections.sort(combinedPopulation, new ObjectiveValueComparator());

            // Check if population's best is improving
            MasterPlan combinedPopBestDomainSoln = combinedPopulation.get(0).getMasterPlan();

            candidateSolns.add(combinedPopBestDomainSoln.getObjectiveValue());

            int hamDist = DistanceCalculator.calculateHammingDistance(bestDomainSoln, combinedPopBestDomainSoln);
            hamDists.add(hamDist);

            LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
            LoopOutput.println("Cand obj fn val: " + combinedPopBestDomainSoln.getObjectiveValue());
            if (combinedPopBestDomainSoln.getObjectiveValue() < bestDomainSoln.getObjectiveValue()) { // improving
                nonImprovingCount = 0;
                bestDomainSoln = combinedPopBestDomainSoln;
                LoopOutput.println("===== isImprovingBest =====");
            } else {
                nonImprovingCount++;
                LoopOutput.println("===== isNonImproving =====");
            }

            if (hasTimeExpired(bestDomainSoln.getObjectiveValue()))
                break;

            // Restart population every 20 non-improving iterations
            population.clear();
            if (nonImprovingCount >= MAX_NON_IMPROV) {
                LoopOutput.println("Restart triggered!");
                // Retain top 50%
                int noOfRetainedChForRestart = (int) ((double) combinedPopulation.size() * RESTART_ELITE_RETAIN);
                for (int i = 0; i < noOfRetainedChForRestart; i++) {
                    population.add(combinedPopulation.get(i));
                }

                // The other 50% generated randomly
                List<HeuristicSequence> randomCHs = SolutionInitialization
                        .getRandomFixedLengthPopulation(POP_SIZE - noOfRetainedChForRestart, INIT_CH_LN);
                for (HeuristicSequence popSeq : randomCHs) {
                    MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, popSeq,
                            bestDomainSoln.getObjectiveValue());
                    popSeq.setMasterPlan(popDomainSoln);
                }
                population.addAll(randomCHs);

                nonImprovingCount = 0;
            } else {
                population.addAll(combinedPopulation);
            }

            count++;
        }

//        System.out.println("Final solution");
//        System.out.println(bestDomainSoln.getObjectiveValue());

        Output o = new Output();
        o.setObjVals(objVals);
        o.setHamDists(hamDists);
        o.setLlhUsages(llhUsages);
        o.setDispersions(dispersions);
        o.setCandidateSolns(candidateSolns);
        o.setBestDomainSoln(bestDomainSoln);

        return o;
    }

    @Override
    public String toString() {
        return testFilename;
    }
    
    public void setTestFilename(String filename) {
        this.testFilename = filename;
    }

    private static List<HeuristicSequence> generateOffspring(Map<HeuristicSequence, Integer> selectionFreq,
            MasterPlan domainSoln, int noOfOffspring) {
        List<HeuristicSequence> selectionPool = convertToPopulation(selectionFreq);

        if (selectionPool.isEmpty())
            System.out.println("Empty");

        HeuristicSequence parentA = GA.selectRndChromosome(selectionPool);
        selectionPool.remove(parentA);
        HeuristicSequence parentB = GA.selectRndChromosome(selectionPool);
        LoopOutput.println("\tSelection");
        LoopOutput.println("\t\t" + parentA.getHeuristicSequence() + " " + parentA.getFitness());
        LoopOutput.println("\t\t" + parentB.getHeuristicSequence() + " " + parentB.getFitness());

//        System.out.println("Selection Frequency");
//        for (Map.Entry<HeuristicSequence, Integer> entry : selectionFreq.entrySet()) {
//            System.out.println(entry.getValue());
//        }

        List<HeuristicSequence> children = new ArrayList<>();

        double rnd = Math.random();
        if (rnd < BEST_BEST_CX_PROB) {
            children.addAll(GA.crossoverBestBest(parentA, parentB, domainSoln));
        } else {
            children.addAll(GA.crossoverTwoPointRnd(parentA, parentB));
        }
        LoopOutput.println("\tCrossover result");
        for (HeuristicSequence child : children) {
            LoopOutput.println("\t\t" + child.getHeuristicSequence() + " " + child.getFitness());
        }

        // Remove child exceeding max chromosome length
        Iterator<HeuristicSequence> itr = children.iterator();
        while (itr.hasNext()) {
            HeuristicSequence child = itr.next();
            if (child.getChromosomeLength() > INIT_CH_LN + DELTA_CH_LN || child.getChromosomeLength() < INIT_CH_LN)
                itr.remove();
        }

        for (HeuristicSequence child : children) {
            MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(domainSoln, child,
                    domainSoln.getObjectiveValue());
            child.setMasterPlan(popDomainSoln);
        }

        // Update parent selection frequency only when any offspring was created
        if (!children.isEmpty()) {
            selectionFreq.put(parentA, selectionFreq.get(parentA) - 1);
            selectionFreq.put(parentB, selectionFreq.get(parentB) - 1);
            updateSelectionFreq(selectionFreq);
        }

        // If only 1 offspring is needed, select the best fitness
        if (noOfOffspring == 1 && children.size() == 2) {
            Collections.sort(children, new ObjectiveValueComparator().reversed());
            children.remove(0);
        }

        LoopOutput.println("\tCrossover (kept)");
        for (HeuristicSequence child : children) {
            LoopOutput.println("\t\t" + child.getHeuristicSequence() + " " + child.getFitness());
        }

        return children;
    }

    private static void mutatePopulation(List<HeuristicSequence> population, int minChLength, int maxChLength,
            MasterPlan domainSoln) {
        for (HeuristicSequence seq : population) {
            LoopOutput.println("\tMutation");
            LoopOutput.println("\t\t" + seq.getHeuristicSequence() + " " + seq.getFitness());
            double rndMxProb = Math.random();
            if (rndMxProb < MX_RATE) {
                double rnd = Math.random();
                if (rnd < RM_WORST_MX_PROB) {
                    GA.mutateRemoveWorst(seq, minChLength, domainSoln);
                    LoopOutput.println("\t\tRM_WORST");
                } else {
                    int maxNoOfGenesToAdd = (int) (seq.getChromosomeLength() * (double) MAX_ADD_RND_MX_LN);
                    GA.mutateRandomAdd(seq, maxChLength, maxNoOfGenesToAdd);
                    LoopOutput.println("\t\tADD_RND");
                }
                MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(domainSoln, seq,
                        domainSoln.getObjectiveValue());
                seq.setMasterPlan(popDomainSoln);
                LoopOutput.println("\t\t\t" + seq.getHeuristicSequence() + " " + seq.getFitness());
            } else {
                LoopOutput.println("\t\t\t-");
            }
        }
    }

    private static Map<HeuristicSequence, Integer> convertToSelectionFreq(List<HeuristicSequence> population,
            int maxSelectionFreq) {
        Map<HeuristicSequence, Integer> selectionFreq = new HashMap<HeuristicSequence, Integer>();
        for (HeuristicSequence seq : population) {
            selectionFreq.put(seq, maxSelectionFreq);
        }

        return selectionFreq;
    }

    private static List<HeuristicSequence> convertToPopulation(Map<HeuristicSequence, Integer> selectionPool) {
        List<HeuristicSequence> population = new ArrayList<>();
        for (Map.Entry<HeuristicSequence, Integer> entry : selectionPool.entrySet()) {
            if (entry.getValue() > 0) {
                population.add(entry.getKey());
            }
        }

        return population;
    }

    private static void updateSelectionFreq(Map<HeuristicSequence, Integer> selectionFreq) {
        List<HeuristicSequence> seqToRemove = new ArrayList<>();

        for (Map.Entry<HeuristicSequence, Integer> entry : selectionFreq.entrySet()) {
            if (entry.getValue() < 1) {
                seqToRemove.add(entry.getKey());
            }
        }

        for (HeuristicSequence seq : seqToRemove) {
            selectionFreq.remove(seq);
        }
    }
}
