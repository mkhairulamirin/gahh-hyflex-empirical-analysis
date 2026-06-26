package highlevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import abstractclasses.Algorithm;
import comparator.ObjectiveValueComparator;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MasterPlan;
import entities.Output;
import llh.DDP;
import lowlevel.SolutionInitialization;
import main.MsspRun;
import util.AppMath;

public class OlivasGAHH extends Algorithm {
    public static final int ID = 7;
    private String testFilename = "OlivasGAHH";

    private static final int POP_SIZE = 30;
    private static final int MAX_ITER = 100;
    private static final double CX_RATE = 0.8;
    private static final double MX_RATE = 0.1;

    private static final int TOURNAMENT_SIZE = 2;

    private static List<Double> objVals = new ArrayList<>();
    private static List<Double> dispersions = new ArrayList<>();
    private static List<Double> candidateSolns = new ArrayList<>();
    private static List<Integer> hamDists = new ArrayList<>();
    public static List<Integer> llhUsages = new ArrayList<>();

    public OlivasGAHH() {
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
        List<HeuristicSequence> population = SolutionInitialization.getAllHeuristicPopulation(POP_SIZE);
        updatePopFitness(population, bestDomainSoln);

        int count = 0;
        while (!hasTimeExpired(bestDomainSoln.getObjectiveValue())) {
            count++;
            LoopOutput.println("##### Run " + count + " #####");
            LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
            LoopOutput.println("Population");
            for (HeuristicSequence ch : population) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            if (MsspRun.IS_APPLY_POP) {
                updatePopFitness(population, bestDomainSoln);
                LoopOutput.println("Applied population");
                for (HeuristicSequence ch : population) {
                    LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
                }
            }

//            for (HeuristicSequence ch : population) {
//                System.out.println("+ " + ch.getFitness());
//            }

            objVals.add(bestDomainSoln.getObjectiveValue());
            dispersions.add(DispersionCalculator.calculatePopulationDispersion(population));

            LoopOutput.println("Generate offspring");
            List<HeuristicSequence> offspring = generateOffspring(population);
            updatePopFitness(offspring, bestDomainSoln);
            LoopOutput.println("Offspring");
            for (HeuristicSequence ch : offspring) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            List<HeuristicSequence> combinedPopulation = new ArrayList<>();
            for (HeuristicSequence ch : population) {
                combinedPopulation.add(ch);
            }
            for (HeuristicSequence ch : offspring) {
                combinedPopulation.add(ch);
            }

            Collections.sort(combinedPopulation, new ObjectiveValueComparator());

            MasterPlan popBestDomainSoln = combinedPopulation.get(0).getMasterPlan();
            candidateSolns.add(popBestDomainSoln.getObjectiveValue());
            hamDists.add(DistanceCalculator.calculateHammingDistance(bestDomainSoln, popBestDomainSoln));

            LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
            LoopOutput.println("Cand obj fn val: " + popBestDomainSoln.getObjectiveValue());
            boolean isImproving = popBestDomainSoln.getObjectiveValue() < bestDomainSoln.getObjectiveValue();
            if (isImproving) {
                bestDomainSoln = popBestDomainSoln;
                LoopOutput.println("===== isImprovingBest =====");
            } else {
                LoopOutput.println("===== isNonImproving =====");
            }

            population.clear();
            population.addAll(getNewPopulation(combinedPopulation));
//            LoopOutput.println("Updated population");
//            for (HeuristicSequence ch : population) {
//                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
//            }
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

    private static List<HeuristicSequence> generateOffspring(List<HeuristicSequence> population) {
        List<HeuristicSequence> populationClone = new ArrayList<>();
        for (HeuristicSequence ch : population) {
            populationClone.add(ch);
        }

        // Tournament selection
        HeuristicSequence parentA = GA.selectByTournament(populationClone, TOURNAMENT_SIZE);
        populationClone.remove(parentA);
        HeuristicSequence parentB = GA.selectByTournament(populationClone, TOURNAMENT_SIZE);
        populationClone.remove(parentB);
        LoopOutput.println("\tSelection");
        LoopOutput.println("\t\t" + parentA.getHeuristicSequence() + " " + parentA.getFitness());
        LoopOutput.println("\t\t" + parentB.getHeuristicSequence() + " " + parentB.getFitness());

        List<HeuristicSequence> offspring = new ArrayList<>();

        // Two-point crossover
        LoopOutput.println("\tCrossover");
        double cxP = Math.random();
        if (cxP < CX_RATE) {
            // Ensure parents are over min ch length for 2p cx
            while (parentA.getChromosomeLength() < GA.TWO_PT_CX_MIN_LN && !populationClone.isEmpty()) {
                parentA = GA.selectByTournament(populationClone, TOURNAMENT_SIZE);
                populationClone.remove(parentA);
            }

            while (parentB.getChromosomeLength() < GA.TWO_PT_CX_MIN_LN && !populationClone.isEmpty()) {
                parentB = GA.selectByTournament(populationClone, TOURNAMENT_SIZE);
                populationClone.remove(parentB);
            }

            boolean isFeasibleParents = parentA.getChromosomeLength() < GA.TWO_PT_CX_MIN_LN
                    && parentB.getChromosomeLength() < GA.TWO_PT_CX_MIN_LN;
            if (isFeasibleParents) {
                offspring.addAll(GA.crossoverTwoPointRnd(parentA, parentB));
                for (HeuristicSequence child : offspring) {
                    LoopOutput.println("\t\t" + child.getHeuristicSequence() + " " + child.getFitness());
                }
            } else {
                offspring.add(parentA.copy());
                offspring.add(parentB.copy());
                LoopOutput.println("\t\t-(No feasible parent)");
            }
        } else {
            offspring.add(parentA.copy());
            offspring.add(parentB.copy());
            LoopOutput.println("\t\t-");
        }

        // Random mutation
        LoopOutput.println("\tMutation");
        double mxP = Math.random();
        if (mxP < MX_RATE) {
            for (HeuristicSequence ch : offspring) {
                int noOfGenesToMutate = AppMath.getRandomNumber(0, ch.getChromosomeLength());
                GA.mutateNRnd(ch, noOfGenesToMutate);
            }
        } else {
            LoopOutput.println("\t\t\t-");
        }

        return offspring;
    }

    private static List<HeuristicSequence> getNewPopulation(List<HeuristicSequence> combinedPopulation) {
        List<HeuristicSequence> combinedPopulationClone = new ArrayList<>();
        for (HeuristicSequence ch : combinedPopulation) {
            combinedPopulationClone.add(ch);
        }

        List<HeuristicSequence> newPopulation = new ArrayList<>();

        for (int i = 0; i < POP_SIZE; i++) {
            HeuristicSequence selectedCH = GA.selectByTournament(combinedPopulationClone, TOURNAMENT_SIZE);
            newPopulation.add(selectedCH);
            combinedPopulationClone.remove(selectedCH);
        }

        return newPopulation;
    }

    private static void updatePopFitness(List<HeuristicSequence> population, MasterPlan domainSoln) {
        for (HeuristicSequence popSeq : population) {
            MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(domainSoln, popSeq,
                    domainSoln.getObjectiveValue());
            popSeq.setMasterPlan(popDomainSoln);
        }
    }
}
