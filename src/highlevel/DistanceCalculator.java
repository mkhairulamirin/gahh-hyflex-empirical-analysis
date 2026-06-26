package highlevel;

import java.util.Arrays;
import java.util.List;

import AbstractClasses.ProblemDomain;
import BinPacking.BinPacking;
import FlowShop.FlowShop;
import KP.KnapsackProblem;
import MAC.MaxCut;
import PersonnelScheduling.PersonnelScheduling;
import QAP.QAP;
import SAT.SAT;
import VRP.VRP;
import entities.MasterPlan;
import entities.SurgeryGroup;
import hfu.BasicProblemDomain;
import travelingSalesmanProblem.TSP;
import util.Constants;

public class DistanceCalculator {
    public static int calculateHammingDistance(MasterPlan mssA, MasterPlan mssB) {
        int hammingDistance = 0;

        SurgeryGroup[][] scheduleA = mssA.getSchedule();
        SurgeryGroup[][] scheduleB = mssB.getSchedule();

        for (int i = 0; i < scheduleA.length; i++) {
            for (int j = 0; j < scheduleA[0].length; j++) {
                SurgeryGroup sgA = scheduleA[i][j];
                SurgeryGroup sgB = scheduleB[i][j];

                if (sgA.id != sgB.id)
                    hammingDistance++;
            }
        }

        return hammingDistance;
    }

    public static int calculateHyflexHammingDistance(ProblemDomain problem, int pos1, int pos2) {
        int hamDist = 0;

        String solnA = problem.solutionToString(pos1);
        String solnB = problem.solutionToString(pos2);

        if (problem instanceof SAT) {
            List<String> itemsA = Arrays.asList(solnA.split("\\s* \\s*"));
            List<String> itemsB = Arrays.asList(solnB.split("\\s* \\s*"));
            int maxCount = Math.max(itemsA.size(), itemsB.size());
            for (int i = 0; i < maxCount; i++) {
                if (!itemsA.get(i).equals(itemsB.get(i)))
                    hamDist++;
            }
        } else if (problem instanceof BinPacking) {
            // TODO: Implement
        } else if (problem instanceof PersonnelScheduling) {
            // TODO: Implement
        } else if (problem instanceof FlowShop) {
            // TODO: Implement
        } else if (problem instanceof TSP) {
            List<String> itemsA = Arrays.asList(solnA.split("\\s* \\s*"));
            List<String> itemsB = Arrays.asList(solnB.split("\\s* \\s*"));
            int maxCount = Math.max(itemsA.size(), itemsB.size()) - 3;
            for (int i = 0; i < maxCount; i++) {
                if (!itemsA.get(i).equals(itemsB.get(i)))
                    hamDist++;
            }
        } else if (problem instanceof VRP) {
            // TODO: Implement
        } else if (problem instanceof QAP) {
            // TODO: Implement
        } else if (problem instanceof KnapsackProblem) {
            // TODO: Implement
        } else if (problem instanceof MaxCut) {
            // TODO: Implement
        }

        return hamDist;
    }

    public static int calculateLeeDistance(MasterPlan mssA, MasterPlan mssB) {
        int leeDistance = 0;

        SurgeryGroup[][] scheduleA = mssA.getSchedule();
        SurgeryGroup[][] scheduleB = mssB.getSchedule();

        for (int i = 0; i < scheduleA.length; i++) {
            for (int j = 0; j < scheduleA[0].length; j++) {
                SurgeryGroup sgA = scheduleA[i][j];
                SurgeryGroup sgB = scheduleB[i][j];

                if (sgA.id != sgB.id) {
                    int maxIdx = Constants.SG_LIST.size() - 1;

                    int idxSgA = Constants.SG_LIST.indexOf(sgA);
                    int idxSgB = Constants.SG_LIST.indexOf(sgB);

                    int diffA = Math.abs(idxSgB - idxSgA);
                    int diffB = maxIdx - Math.abs(idxSgB - idxSgA);

                    int minDiff = Math.min(diffA, diffB);

                    leeDistance += minDiff;
                }
            }
        }

        return leeDistance;
    }

    public static double calculateFitnessDistance(MasterPlan mssA, MasterPlan mssB) {
        return Math.abs(mssB.getObjectiveValue() - mssA.getObjectiveValue());
    }
}
