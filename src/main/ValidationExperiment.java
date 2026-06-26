package main;

import java.util.Map;
import java.util.Random;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import BinPacking.BinPacking;
import FlowShop.FlowShop;
import KP.KnapsackProblem;
import MAC.MaxCut;
import PersonnelScheduling.PersonnelScheduling;
import QAP.QAP;
import SAT.SAT;
import VRP.VRP;
import algorithms_hyperheuristics.BasicGA_HH;
import algorithms_hyperheuristics.BasicGA_HHParams;
import algorithms_hyperheuristics.EPH_HH;
import algorithms_hyperheuristics.EPH_HHParams;
import entities.LoopOutput;
import entities.Output;
import travelingSalesmanProblem.TSP;
import util.AppUtil;
import util.Constants;
import util.GenRecordExFormatPrinter;
import util.GenRecordExcelPrinter;
import util.GenRecordPrinter;
import util.OutputPrinter;
import util.OutputStore;

public class ValidationExperiment {
    private static final int NUM_RUNS = 31;
    private static final long TIME_LIMIT = 276000; // 276000 (R5600), 392000 (R3600)
    private static Random rnd = new Random(123456789);

    public static final String[] algIDs = {
            "BasicGAHH",
//            "EPH",
    };

    public static final String[] problemIDs = {
            "SAT",
            "BinPacking",
            "PersonnelScheduling",
            "FSP",
            "TSP",
            "VRP",
//            "QAP",
//            "KnapsackProblem",
//            "MaxCut",
    };

    private static Map<String, int[]> problemInstances = Map.ofEntries(
            Map.entry("SAT", new int[] {
//                    3,
                    5,
//                    4,
//                    10,
                    11
            }),
            Map.entry("BinPacking", new int[] {
//                    7,
                    1,
//                    9,
//                    10,
                    11
            }),
            Map.entry("FSP", new int[] {
                    1,
//                    8,
//                    3,
//                    10,
                    11
            }),
            Map.entry("PersonnelScheduling", new int[] {
                    5,
                    9,
//                    8,
//                    10,
//                    11
            }),
            Map.entry("TSP", new int[] {
//                    0,
                    8,
                    2,
//                    7,
//                    6
            }),
            Map.entry("VRP", new int[] {
                    6,
//                    2,
//                    5,
                    1,
//                    9
            }),
            Map.entry("KnapsackProblem", new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }),
            Map.entry("QAP", new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }),
            Map.entry("MaxCut", new int[] { 0, 1, 2, 3, 4, 5, 6, 7, 8, 9 }));

    public static void main(String[] args) throws Exception {
        estimateTime();
        
        Constants.IS_PRINT_GEN_RECORD = false;
        Constants.IS_PRINT_LOOP_OUTPUT = false;
        Constants.IS_PRINT_IND_RUN_RECORD = false;
        Constants.IS_PRINT_MASTER_PLAN_OUTPUT = false;

        String bIdentifier = AppUtil.getDateIdentifier();
        LoopOutput.setupBatch(bIdentifier);
        for (String algID : algIDs) {
            String[] testIDs = getTestIDs(algID);
            for (int i = 0; i < NUM_RUNS; i++) {
                System.out.println("Run: " + (i + 1));
                for (String testID : testIDs) {
                    System.out.println("\t Test: " + testID);
                    for (String probID : problemIDs) {
                        System.out.println("\t \t Prob: " + probID);
                        int[] instances = problemInstances.get(probID);
                        for (int j = 0; j < instances.length; j++) {
                            int instanceToUse = instances[j];
                            System.out.println("\t \t \t Instance: " + instanceToUse);
                            double bestObjFnVal = runTest(algID, testID, TIME_LIMIT, probID, instanceToUse,
                                    bIdentifier);
                            System.out.println("\t \t \t \t Result: " + bestObjFnVal);
                        }
                    }
                }
            }
        }
    }

    private static ProblemDomain getProblemDomain(String problemID) throws Exception {
        ProblemDomain p;
        switch (problemID) {
            case "SAT":
                p = new SAT(1234);
                break;
            case "BinPacking":
                p = new BinPacking(1234);
                break;
            case "FSP":
                p = new FlowShop(1234);
                break;
            case "PersonnelScheduling":
                p = new PersonnelScheduling(1234);
                break;
            case "TSP":
                p = new TSP(1234);
                break;
            case "VRP":
                p = new VRP(1234);
                break;
            case "KnapsackProblem":
                p = new KnapsackProblem(1234);
                break;
            case "QAP":
                p = new QAP(1234);
                break;
            case "MaxCut":
                p = new MaxCut(1234);
                break;
            default:
                throw new Exception("There is no problem domain with this id: " + problemID);
        }
        return p;
    }

    private static String[] getTestIDs(String algID) throws Exception {
        String[] arr;
        switch (algID) {
            case "BasicGAHH":
                arr = BasicGA_HHParams.testIDs;
                break;
            case "EPH":
                arr = EPH_HHParams.testIDs;
                break;
            default:
                throw new Exception("There is no test IDs for this alg: " + algID);
        }
        return arr;
    }

    private static HyperHeuristic getHyperHeuristic(String algID, String testID, long timeLimit, String problemID,
            int instanceToUse) throws Exception {
        HyperHeuristic h;
        switch (algID) {
            case "BasicGAHH":
                BasicGA_HH b = new BasicGA_HH(rnd.nextLong(), testID);
                b.setTestFilename(problemID + " " + instanceToUse + " " + testID + " BasicGA_HH");
                h = b;
                break;
            case "EPH":
                h = new EPH_HH(rnd.nextLong(), testID);
                break;
            default:
                throw new Exception("There is no hyper-heuristic with this id: " + algID);
        }
        h.setTimeLimit(timeLimit);
        return h;
    }

    private static double runTest(String algID, String testID, long time, String problemID, int instance,
            String bIdentifier)
            throws Exception {
        String rIdentifier = AppUtil.getDateIdentifier();
        ProblemDomain p = getProblemDomain(problemID);
        HyperHeuristic h = getHyperHeuristic(algID, testID, time, problemID, instance);
        LoopOutput.setupRun(rIdentifier, h.toString());
        p.loadInstance(instance);
        h.loadProblemDomain(p);
        h.run();

		if (Constants.IS_PRINT_GEN_RECORD) {
//        GenRecordPrinter.print(OutputStore.genRecord, bIdentifier, rIdentifier, h.toString(), problemID, instance,
//                testID);
        GenRecordExFormatPrinter.print(OutputStore.genRecord, bIdentifier, rIdentifier, h.toString(), problemID,
                instance, testID);
//        GenRecordExcelPrinter.printExcel(OutputStore.genRecord, bIdentifier, rIdentifier, h.toString());
		}

        Output o = new Output();
        o.setBatchIdentifier(bIdentifier);
        o.setRunIdentifier(rIdentifier);
        o.setBestObjectiveValue(h.getBestSolutionValue());
        o.setExecutionTime(h.getElapsedTime());
        if (Constants.IS_PRINT_IND_RUN_RECORD) {
        o.setSearchStages(OutputStore.searchStages);
        o.setObjVals(OutputStore.objVals);
        o.setCandidateSolns(OutputStore.candidateSolns);
        o.setLlhUsages(OutputStore.mxLLH);
        o.setRestart(OutputStore.restart);
        o.setAcceptance(OutputStore.acceptance);
        }
        OutputPrinter.printOutput(o, h.toString());

        return h.getBestSolutionValue();
    }

    private static void estimateTime() {
        double estimatedTime = 0;
        for (String probName : problemIDs) {
            estimatedTime += problemInstances.get(probName).length * BasicGA_HHParams.testIDs.length * NUM_RUNS
                    * TIME_LIMIT;
        }

        double estimatedSecs = estimatedTime / 1000;
        double estimatedMins = estimatedSecs / 60;
        double estimatedHrs = estimatedMins / 60;
        System.out.println((estimatedTime / 1000) + "s / " + estimatedMins + "m / " + estimatedHrs + "h");
    }
}
