package algorithms_hyperheuristics;

import java.util.ArrayList;
import java.util.List;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import entities.DistanceMetric;
import entities.Output;
import highlevel.DMAB;
import highlevel.GA;
import highlevel.SingleListDMAB;
import lowlevel.LowLevelHeuristics;
import util.OutputPrinter;

public class SoriaAlcarazILS_HH extends HyperHeuristic {
    private static final int NO_OF_SAMPLES = 30;
    private static final int NO_OF_FN_CALLS = 30;

    private static final int OFFSET = 4;
    private static final int POS_INIT = 0;
    private static final int POS_CUR = 1;
    private static final int POS_PERT = 2;
    private static final int POS_LS = 3;

    public static List<Integer> llhUsages = new ArrayList<>();
    private static List<Double> objVals = new ArrayList<>();
    private static List<Long> timestamps = new ArrayList<>();
    private static List<Double> candidateSolns = new ArrayList<>();
    
    private static String TEST_NAME = "ILSHH";

    public SoriaAlcarazILS_HH(long seed) {
        super(seed);
        resetResults();
    }

    @Override
    protected void solve(ProblemDomain problem) {
        int noOfHeuristics = problem.getNumberOfHeuristics();

        DMAB.resetConstants();
        LowLevelHeuristics.init(noOfHeuristics);
        SingleListDMAB.init();

        problem.setMemorySize(OFFSET + NO_OF_SAMPLES * 2);
        
        problem.initialiseSolution(POS_INIT);
//        for (int i = 0; i < OFFSET + NO_OF_SAMPLES * 2; i++) {
//            problem.copySolution(POS_INIT, i);
//        }
        
        int count = 0;
        while (!hasTimeExpired()) {
            if (count == 0) {
                groupLLH(problem, NO_OF_SAMPLES, NO_OF_FN_CALLS);
                if (hasTimeExpired())
                    break;

                int llhSelected = GA.selectLlhByMaxSingleDMAB(LowLevelHeuristics.getExploitationPool());
                llhUsages.add(llhSelected);
                problem.applyHeuristic(llhSelected, POS_INIT, POS_CUR);
                double initFitness = problem.getFunctionValue(POS_INIT);
                double curFitness = problem.getFunctionValue(POS_CUR);
                objVals.add(curFitness);
                SingleListDMAB.updateDmabReward(llhSelected, initFitness, curFitness, getBestSolutionValue());
                if (hasTimeExpired())
                    break;
            }

            int exLlhSelected = GA.selectLlhByMaxSingleDMAB(LowLevelHeuristics.getExplorationPool());
            llhUsages.add(exLlhSelected);
            problem.applyHeuristic(exLlhSelected, POS_CUR, POS_PERT);
            double curFitness = problem.getFunctionValue(POS_CUR);
            double pertFitness = problem.getFunctionValue(POS_PERT);
            SingleListDMAB.updateDmabReward(exLlhSelected, curFitness, pertFitness, getBestSolutionValue());
            if (hasTimeExpired())
                break;

            int eiLlhSelected = GA.selectLlhByMaxSingleDMAB(LowLevelHeuristics.getExploitationPool());
            llhUsages.add(eiLlhSelected);
            problem.applyHeuristic(eiLlhSelected, POS_PERT, POS_LS);
            double lsFitness = problem.getFunctionValue(POS_LS);
            SingleListDMAB.updateDmabReward(eiLlhSelected, pertFitness, lsFitness, getBestSolutionValue());
            if (hasTimeExpired())
                break;

            if (lsFitness < curFitness) {
                problem.copySolution(POS_LS, POS_CUR);
                curFitness = problem.getFunctionValue(POS_CUR);
            }
            
            timestamps.add(getElapsedTime());
            candidateSolns.add(lsFitness);
            objVals.add(curFitness);

            count++;
            
            System.out.println(curFitness + " at " + getElapsedTime());
        }

        Output o = new Output();
        o.setObjVals(objVals);
        o.setTimestamps(timestamps);
        o.setExplorationPool(LowLevelHeuristics.getExplorationPool());
        o.setExploitationPool(LowLevelHeuristics.getExploitationPool());
        o.setLlhUsages(llhUsages);
        o.setCandidateSolns(candidateSolns);
        o.setBestObjectiveValue(getBestSolutionValue());
        o.setExecutionTime(getElapsedTime());
        OutputPrinter.printOutput(o, toString());
    }

    @Override
    public String toString() {
        return TEST_NAME;
    }
    
    public void setTestName(String testName) {
        TEST_NAME = testName;
    }

    private void groupLLH(ProblemDomain problem, int noOfSamples, int noOfFnCalls) {
        LowLevelHeuristics.resetExplorationExploitationPool();
        LowLevelHeuristics.setupDistanceMetrics();

        generateRandomSolutions(problem, noOfSamples);

        for (int i = 0; i < noOfSamples; i++) {
            int beforePos = OFFSET + i;
            int afterPos = OFFSET + NO_OF_SAMPLES + i;

            for (Integer llh : LowLevelHeuristics.getLlhPool()) {
                for (int j = 0; j < noOfFnCalls; j++) {
                    if (j == 0)
                        problem.applyHeuristic(llh, beforePos, afterPos);
                    else
                        problem.applyHeuristic(llh, afterPos, afterPos);
                    if (hasTimeExpired())
                        break;
                }
                if (hasTimeExpired())
                    break;

                DistanceMetric dm = LowLevelHeuristics.getDM(llh);
                if (dm != null) {
                    double beforeObjFnVal = problem.getFunctionValue(beforePos);
                    double afterObjFnVal = problem.getFunctionValue(afterPos);
                    dm.addFitnessDistance(Math.abs(afterObjFnVal - beforeObjFnVal));
                }
            }
            if (hasTimeExpired())
                break;
        }
        if (hasTimeExpired())
            return;

        LowLevelHeuristics.rankAndGroupLLHs(false);
    }

    private void generateRandomSolutions(ProblemDomain problem, int noOfSamples) {
        int noOfHeuristics = problem.getNumberOfHeuristics();

        for (int i = 0; i < noOfSamples; i++) {
            int rndHeuristic = rng.nextInt(noOfHeuristics);
            problem.applyHeuristic(rndHeuristic, POS_INIT, OFFSET + i);
        }
    }

    private void resetResults() {
        llhUsages.clear();
        objVals.clear();
        timestamps.clear();
        candidateSolns.clear();
    }
    
    // debug code
//    private void printSolutions(ProblemDomain problem) {
//        for (int i = 0; i < OFFSET + NO_OF_SAMPLES * 2; i++) {
//            System.out.println("Pos " + i + ": " + problem.getFunctionValue(i));
//        }
//    }
}
