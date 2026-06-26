package highlevel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import comparator.ObjectiveValueComparator;
import entities.HeuristicSequence;
import entities.MasterPlan;
import lowlevel.SolutionInitialization;
import util.Constants;

public class BasicGAHH {
    public static final int ID = 1;
    private static final int POP_SIZE = 50;
    private static final int CHROMOSOME_LENGTH = 4;
    private static final int MAX_ITER = 100;
    public static final double CX_RATE = 1; // @pang2021
    public static final double MX_RATE = 1 / CHROMOSOME_LENGTH; // @pang2021

    public static void run(MasterPlan initMasterPlan) {
        MasterPlan curDomainSoln = new MasterPlan(initMasterPlan.getOtAssignmentList());
        MasterPlan bestDomainSoln = new MasterPlan(curDomainSoln.getOtAssignmentList());

        List<HeuristicSequence> population = SolutionInitialization.getRandomFixedLengthPopulation(POP_SIZE, CHROMOSOME_LENGTH);

        Constants.setSearchStage(Constants.EXPLORATION_STAGE); // Start with exploration

        // Main loop
        int count = 0;
        int nonImprovingCount = 0;
        while (count < MAX_ITER) {
            List<HeuristicSequence> combinedPopulation = new ArrayList<>();

            System.out.println("Gen " + (count + 1));
            System.out.println("Current");
            System.out.println(curDomainSoln.getObjectiveValue());

            // Apply genetic operators including GMX
            List<HeuristicSequence> offspring = GA.generateOffspring(population);

            // Fitness evaluation (apply high-level soln to domain soln)
            System.out.println("Population");
            for (HeuristicSequence popSeq : population) {
                MasterPlan popDomainSoln = HighLevelStrategy.applyHeuristics(curDomainSoln, popSeq, bestDomainSoln.getObjectiveValue());
                System.out.println(popDomainSoln.getObjectiveValue());
                popSeq.setMasterPlan(popDomainSoln);
                combinedPopulation.add(popSeq);
            }
//          System.out.println(offspring);

            System.out.println("Offspring");
            for (HeuristicSequence offSeq : offspring) {
                MasterPlan offDomainSoln = HighLevelStrategy.applyHeuristics(curDomainSoln, offSeq, bestDomainSoln.getObjectiveValue());
                System.out.println(offDomainSoln.getObjectiveValue());
                offSeq.setMasterPlan(offDomainSoln);
                combinedPopulation.add(offSeq);
            }

            // Generate new population (µ + λ strategy)
            Collections.sort(combinedPopulation, new ObjectiveValueComparator());

            population.clear();
            for (int i = 0; i < POP_SIZE; i++) {
                population.add(combinedPopulation.get(i));
            }

            // Update credit assignment

            // Update solutions
            if (!population.isEmpty()) {
                MasterPlan popBestDomainSoln = population.get(0).getMasterPlan();
                
                int hamDist = DistanceCalculator.calculateHammingDistance(curDomainSoln, popBestDomainSoln);

                if (popBestDomainSoln.getObjectiveValue() >= curDomainSoln.getObjectiveValue()) { // non-improving
                    nonImprovingCount++;
                } else {
                    nonImprovingCount = 0;
                    bestDomainSoln = popBestDomainSoln;
                }

                // Set search stage
                Constants.setSearchStage(SelectSearchStage.determineStage(count + 1, MAX_ITER, nonImprovingCount,
                        curDomainSoln, popBestDomainSoln, bestDomainSoln, population, hamDist));

                curDomainSoln = popBestDomainSoln; // @TODO: Review whether to always apply seq to the best solution
            }

            count++;
        }

        System.out.println(bestDomainSoln);
    }
}
