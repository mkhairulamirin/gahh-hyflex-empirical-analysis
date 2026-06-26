package highlevel;

import java.util.List;

import entities.HeuristicSequence;
import entities.MasterPlan;
import util.Constants;

public class SelectSearchStage {
    private static double CUR_DISPERSION = 0;
    private static int MAX_NON_IMPROV_ITER = 3;

    public static final int NON_IMPROV_ITER_SWITCH = 1;
    public static final int FTINESS_DISPERSION_SWITCH = 2;
    public static final int DISPERSION_NON_IMPROV_ITER_SWITCH = 3;
    public static final int EMCQ_INSPIRED_SWITCH = 4;
    private static int STAGE_SWITCH_METHOD = DISPERSION_NON_IMPROV_ITER_SWITCH;

    public static int iterateStage() {
        int selectedStage = Constants.getSearchStage();
        if (selectedStage == Constants.EXPLORATION_STAGE)
            return Constants.EXPLOITATION_STAGE;
        return Constants.EXPLORATION_STAGE;
    }

    public static int determineStage(int curIter, int maxIter, int nonImprovingIter, MasterPlan oldMSS,
            MasterPlan newMSS, MasterPlan bestMSS, List<HeuristicSequence> population, int hamDistCandidateToCurrent) {

//        double avgPopFitness = PopulationManager.calculateAvgFitness(population);

        int selectedStage = Constants.getSearchStage();
        switch (STAGE_SWITCH_METHOD) {
            case NON_IMPROV_ITER_SWITCH:
                return determineWithConsecutiveNonImprovingIter(nonImprovingIter);
            case FTINESS_DISPERSION_SWITCH:
                return determineWithFitnessAndDispersion(oldMSS.getObjectiveValue(), newMSS.getObjectiveValue(),
                        population);
            case DISPERSION_NON_IMPROV_ITER_SWITCH:
                return determineWithDispersionAndNonImprovIter(population, nonImprovingIter);
            case EMCQ_INSPIRED_SWITCH:
                return determineWithEmcqInspired(oldMSS.getObjectiveValue(), newMSS.getObjectiveValue(), curIter,
                        nonImprovingIter);
            default:
        }
        return selectedStage;
    }

    // @TODO: Find ref // Explore after 3 consecutive non-improving iterations
    public static int determineWithConsecutiveNonImprovingIter(int nonImprovingIter) {
        if (nonImprovingIter >= 3) {
            return Constants.EXPLORATION_STAGE;
        }

        return Constants.EXPLOITATION_STAGE;
    }

    // @tilahun2019
    public static int determineWithFitnessAndDispersion(double curSolnVal, double candidateSolnVal,
            List<HeuristicSequence> population) {
        // Evaluate intensification performance @tilahun2019
        boolean isImprovingFitness = false;
        if (candidateSolnVal < curSolnVal) // improving
            isImprovingFitness = true;

        // Evaluate diversification performance @tilahun2019
        boolean isReducedDispersion = false;
        if (!population.isEmpty()) {
            double newDispersion = DispersionCalculator.calculatePopulationDispersion(population);
            if (newDispersion < CUR_DISPERSION)
                isReducedDispersion = true;
            CUR_DISPERSION = newDispersion;
        }

        // @TODO: Finalize decision
        if (isImprovingFitness && isReducedDispersion)
            return Constants.EXPLORATION_STAGE;
        else if (isImprovingFitness && !isReducedDispersion)
            return Constants.getSearchStage(); // @tilahun2019 maintains intensification & diversification probability
        else if (!isImprovingFitness && isReducedDispersion)
            return Constants.getSearchStage(); // @tilahun2019 increase both intensification & diversification
                                               // probability
        else
            return Constants.EXPLOITATION_STAGE;
    }

    public static int determineWithDispersionAndNonImprovIter(List<HeuristicSequence> population,
            int nonImprovingIter) {
        if (nonImprovingIter < MAX_NON_IMPROV_ITER) {
            if (!population.isEmpty())
                setCurDispersion(population);
            return Constants.EXPLOITATION_STAGE;
        }

        boolean isReducedDispersion = false;
        if (!population.isEmpty()) {
            double newDispersion = DispersionCalculator.calculatePopulationDispersion(population);
            if (newDispersion < CUR_DISPERSION)
                isReducedDispersion = true;
            CUR_DISPERSION = newDispersion;
        }

        return isReducedDispersion ? Constants.EXPLORATION_STAGE : Constants.getSearchStage();
    }

    public static int determineWithNonImprovIterate(List<HeuristicSequence> population,
            int nonImprovingIter, int maxNonImprov) {
        if (nonImprovingIter < maxNonImprov)
            return Constants.EXPLOITATION_STAGE;
        
        int counter = nonImprovingIter / maxNonImprov;
        if (counter % 2 == 1)
            return Constants.EXPLORATION_STAGE;

        return Constants.EXPLOITATION_STAGE;
    }

    private static int determineWithEmcqInspired(double curSolnVal, double candidateSolnVal, int curIter,
            int nonImprovingIter) {
        if (candidateSolnVal < curSolnVal) // improving
            return Constants.EXPLOITATION_STAGE;

        boolean isAcceptedByEMCQ = MoveAcceptance.checkWithEMCQ(curSolnVal, candidateSolnVal, curIter,
                nonImprovingIter);

        return isAcceptedByEMCQ ? Constants.EXPLORATION_STAGE : Constants.EXPLOITATION_STAGE;
    }

    public static void setCurDispersion(List<HeuristicSequence> population) {
        CUR_DISPERSION = DispersionCalculator.calculatePopulationDispersion(population);
    }

    public static double getCurDispersion() {
        return CUR_DISPERSION;
    }

    public static void setStageSwitchMethod(int id) {
        STAGE_SWITCH_METHOD = id;
    }
}
