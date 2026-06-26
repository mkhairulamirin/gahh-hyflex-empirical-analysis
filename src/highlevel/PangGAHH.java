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
import lowlevel.LowLevelHeuristics;
import lowlevel.SolutionInitialization;
import main.MsspRun;

public class PangGAHH extends Algorithm {
    public static final int ID = 5;
    private String testFilename = "PangGAHH";
    private static final int POP_SIZE = 50;
    private static final int MAX_ITER = 30;
    private static final int NUM_RUNS = 5;
    private static final int TOUR_SIZE = 3;
    private static final double MX_RATE = 1 / (double) LowLevelHeuristics.getLlhPool().size();

    private static List<Double> objVals = new ArrayList<>();
    private static List<Integer> hamDists = new ArrayList<>();
    public static List<Integer> llhUsages = new ArrayList<>();
    private static List<Double> dispersions = new ArrayList<>();
    private static List<Double> candidateSolns = new ArrayList<>();

    public PangGAHH() {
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
        for (HeuristicSequence popSeq : population) {
            // @TODO: Try to use avg obj val as fitness
//            double totalFitness = 0;
//            for (int i = 0; i < NUM_RUNS; i++) {
//                MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, popSeq);
//                totalFitness += popDomainSoln.getObjectiveValue();
//            }
//            double avgFitness = totalFitness / NUM_RUNS;
//            popSeq.setAvgFitness(avgFitness);

            MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, popSeq,
                    bestDomainSoln.getObjectiveValue());
            popSeq.setMasterPlan(popDomainSoln);
        }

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
                LoopOutput.println("Applied population");
                for (HeuristicSequence popSeq : population) {
                    MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, popSeq,
                            bestDomainSoln.getObjectiveValue());
                    popSeq.setMasterPlan(popDomainSoln);
                }
            }

            objVals.add(bestDomainSoln.getObjectiveValue());
            dispersions.add(DispersionCalculator.calculatePopulationDispersion(population));

            List<HeuristicSequence> combinedPool = new ArrayList<>();

            for (int i = 0; i < POP_SIZE; i++) {
                LoopOutput.println("Generate offspring #" + (i + 1));
                HeuristicSequence offSeq = generateOffspring(population);
                MasterPlan offDomainSoln = HighLevelStrategy.applyHeuristics(bestDomainSoln, offSeq,
                        bestDomainSoln.getObjectiveValue());
                offSeq.setMasterPlan(offDomainSoln);
                combinedPool.add(offSeq);
                if (hasTimeExpired(bestDomainSoln.getObjectiveValue()))
                    break;
            }
            LoopOutput.println("Offspring");
            for (HeuristicSequence ch : combinedPool) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }
            if (hasTimeExpired(bestDomainSoln.getObjectiveValue()))
                break;

            for (HeuristicSequence popSeq : population) {
                combinedPool.add(popSeq);
            }

            Collections.sort(combinedPool, new ObjectiveValueComparator());

            population.clear();
            for (int i = 0; i < POP_SIZE; i++) {
                population.add(combinedPool.get(i));
            }
            LoopOutput.println("Updated population");
            for (HeuristicSequence ch : population) {
                LoopOutput.println(ch.getHeuristicSequence() + " " + ch.getFitness());
            }

            MasterPlan bestPopDomainSoln = population.get(0).getMasterPlan();
            candidateSolns.add(bestPopDomainSoln.getObjectiveValue());

            int hamDist = DistanceCalculator.calculateHammingDistance(bestDomainSoln, bestPopDomainSoln);
            hamDists.add(hamDist);

            LoopOutput.println("Best obj fn val: " + bestDomainSoln.getObjectiveValue());
            LoopOutput.println("Cand obj fn val: " + bestPopDomainSoln.getObjectiveValue());
            if (bestPopDomainSoln.getObjectiveValue() < bestDomainSoln.getObjectiveValue()) {
                bestDomainSoln = bestPopDomainSoln.copy();
                LoopOutput.println("===== isImprovingBest =====");
            } else {
                LoopOutput.println("===== isNonImproving =====");
            }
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

    private static HeuristicSequence generateOffspring(List<HeuristicSequence> population) {
        List<HeuristicSequence> populationClone = new ArrayList<>();
        for (HeuristicSequence ch : population) {
            populationClone.add(ch);
        }

        // Tournament selection size 3
        HeuristicSequence parentA = GA.selectByTournament(populationClone, TOUR_SIZE);
        populationClone.remove(parentA);
        HeuristicSequence parentB = GA.selectByTournament(populationClone, TOUR_SIZE);
        LoopOutput.println("\tSelection");
        LoopOutput.println("\t\t" + parentA.getHeuristicSequence() + " " + parentA.getFitness());
        LoopOutput.println("\t\t" + parentB.getHeuristicSequence() + " " + parentB.getFitness());

        // Uniform crossover
        LoopOutput.println("\tCrossover");
        HeuristicSequence child = GA.crossoverUniform(parentA, parentB);
        LoopOutput.println("\t\t" + child.getHeuristicSequence() + " " + child.getFitness());

        // Random mutation
        LoopOutput.println("\tMutation");
        GA.mutateAllProbAllRnd(child, MX_RATE, llhUsages);

        return child;
    }
}
