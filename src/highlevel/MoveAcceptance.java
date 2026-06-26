package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import main.GAHHGMXV3;

public class MoveAcceptance {
    public static final int IMPROVING_EQUAL_MA = 1;
    public static final int IE_THRESHOLD_MA = 2;
    public static final int ONLY_IMPROVING_MA = 3;
    public static final int OI_THRESHOLD_MA = 4;
    public static final int ALL_MOVES_MA = 5;
    public static final int SIM_ANNEAL_MA = 6;
    public static final int KSATS_SA_MA = 7;
    public static int MOVE_ACC = ALL_MOVES_MA;
    // checkWithEMCQ parameters
    public static int EMCQ_MAX_NON_IMRPOVEMENT = 3;
    public static int EMCQ_COUNTER = 1;
    // checkWithListBased parameters
    private static List<Double> bestList = new ArrayList<>();
    static int l = 6;
    static int index = 0;
    static int count = 0;
    static int listSize = 5;
    // checkWithSA parameters
    static double x0 = 0.5;
    static double t0;
    static double tfinal = 1;
    // checkImprovementEqualWithThreshold parameters
    public static int MA_THRESHOLD_ITER = 6;
    // checkWithKSATSHH parameters
    static double t = 0;
    static int countKSAT = 0;
    static double avg = 0;
    static double factor = 1;
    static double cooling = 0.99;
    static int iterNoImprovementLimit = 1000;

    public static void init() {
        MOVE_ACC = ALL_MOVES_MA;
        EMCQ_MAX_NON_IMRPOVEMENT = 3;
        EMCQ_COUNTER = 1;
        bestList = new ArrayList<>();
        resetNewerConstants();
    }

    public static void resetConstants() {
        EMCQ_MAX_NON_IMRPOVEMENT = 3;
        resetNewerConstants();
    }
    
    private static void resetNewerConstants() {
        l = 6;
        index = 0;
        count = 0;
        listSize = 5;
        x0 = 0.5;
        t0 = 0;
        tfinal = 1;
        MA_THRESHOLD_ITER = 6;
        t = 0;
        countKSAT = 0;
        avg = 0;
        factor = 1;
        cooling = 0.99;
        iterNoImprovementLimit = 1000;
    }

    public static void setMethod(int methodId) {
        MOVE_ACC = methodId;
    }

    public static void setIterThreshold(int iter) {
        MA_THRESHOLD_ITER = iter;
    }

    public static void setEmcqMaxNonImprov(int maxNonImprov) {
        EMCQ_MAX_NON_IMRPOVEMENT = maxNonImprov;
    }

    public static boolean check(double curObjFnVal, double candObjFnVal, double bestObjFnVal, int nonImprovingIter,
            double normElapsedTime, int ksatsNonImproveIterLimit) {
        switch (MOVE_ACC) {
            case IMPROVING_EQUAL_MA:
                return checkImprovementEqual(curObjFnVal, candObjFnVal);
            case IE_THRESHOLD_MA:
                return checkImprovementEqualWithThreshold(curObjFnVal, candObjFnVal, nonImprovingIter);
            case ONLY_IMPROVING_MA:
                return checkOnlyImproving(curObjFnVal, candObjFnVal);
            case OI_THRESHOLD_MA:
                return checkOnlyImprovingWithThreshold(curObjFnVal, candObjFnVal, nonImprovingIter);
            case ALL_MOVES_MA:
                return checkAllMoves();
            case SIM_ANNEAL_MA:
                return checkWithSA(curObjFnVal, candObjFnVal, normElapsedTime);
            case KSATS_SA_MA:
                return checkWithKSATS(curObjFnVal, candObjFnVal, nonImprovingIter, ksatsNonImproveIterLimit);
            default:
                return checkImprovementEqual(curObjFnVal, candObjFnVal);
        }
    }

    // Problem with Monte Carlo is our objective is normalized value, therefore the
    // differences are often small making it almost always accept worse solution
    public static boolean checkWithMonteCarlo(double curSolnVal, double candidateSolnVal) {
        boolean isAccepted = false;

        double r = Math.random();
        double deltaF = -(candidateSolnVal - curSolnVal); // -ve because minimization problem

        if (r < Math.exp(deltaF))
            isAccepted = true;

        return isAccepted;
    }

    public static boolean checkWithEMCQ(double curSolnVal, double candidateSolnVal, int curIter, int nonImprovingIter) {
        boolean isAccepted = false;

//        updateEmcqCounter(nonImprovingIter);

        double r = Math.random();
        double delta = candidateSolnVal - curSolnVal;
        double psi = Math.exp(-(delta * curIter / EMCQ_COUNTER));

        if (r <= psi)
            isAccepted = true;

        return isAccepted;
    }

//    private static void updateEmcqCounter(int nonImprovingIter) {
//        if (nonImprovingIter >= EMCQ_MAX_NON_IMRPOVEMENT)
//            EMCQ_COUNTER++;
//    }

    /**
     * @zhao2021
     */
    public static boolean checkWithListBased(double curObjFnVal, double candidateObjFnVal) {
        if (candidateObjFnVal == curObjFnVal)
            return true;

        boolean isAccepted = false;

        double fromBestListObjFnVal = bestList.get(index);

        if (candidateObjFnVal < fromBestListObjFnVal) {
            isAccepted = true;
            count++;
        }

        if (count >= l) {
            count = 0;
            index++;
        }

        if (index >= bestList.size()) {
            GAHHGMXV3.isForceReinit = true; // do something (restart)
            index--;
        }

        return isAccepted;
    }

    public static void acceptListBased(double candidateObjFnVal) {
        if (bestList.size() <= listSize) {
            bestList.add(candidateObjFnVal);
            index = 0;
//            isAccepted = true;
            l = 0;
            return;
        }
        double fromBestListObjFnVal = bestList.get(0);
        if (candidateObjFnVal < fromBestListObjFnVal) {
            bestList.remove(0);
            bestList.add(candidateObjFnVal);
            index = 0;
//            isAccepted = true;
            l = 0;
        }
    }

    // TODO: Check for error (P > 1)
    public static boolean checkWithSA(double curObjFnVal, double candObjFnVal, double normalizedElapsedTime) {
        if (candObjFnVal == curObjFnVal)
            return true;

        t0 = 100; // TODO Follow @benameur2004 & @jackson2017
        double r = Math.random();
        double delta = candObjFnVal - curObjFnVal;
        double T = t0 * Math.pow(tfinal / t0, normalizedElapsedTime);
        double P = Math.exp(-delta / T);
        if (r < P)
            return true;

        return false;
    }

    public static boolean checkWithKSATS(double curObjFnVal, double candObjFnVal, int nonImprovingIter, int nonImprovingIterLimit) {
        double c = candObjFnVal - curObjFnVal;
        if (c <= 0)
            return true;
        c = (c / curObjFnVal) * 100;
        if (countKSAT % iterNoImprovementLimit == 0) {
            countKSAT = 0;
            avg = 0;
        }
        countKSAT++;
        avg = ((avg * (countKSAT - 1)) + c) / countKSAT;
        factor *= cooling;
        t = avg * factor;
        
        if (nonImprovingIter >= iterNoImprovementLimit) {
            factor = 0.5;
            avg = c;
            countKSAT = 1;
            nonImprovingIter = 0;
        }
        if (countKSAT == 15) {
            if (iterNoImprovementLimit > 5000) {
                iterNoImprovementLimit = 5000;
            }
            cooling = 1 - ((double) 1 / iterNoImprovementLimit);
        }
        
//        c = 1 - 1 / ((double) avgTime * (double) n);
//        t = t * c;
        double P = Math.exp(-c / t);
        double r = new Random().nextDouble();
        if (r < P)
            return true;
            
        return false;
    }

    public static boolean checkImprovementEqual(double curObjFnVal, double candObjFnVal) {
        if (candObjFnVal <= curObjFnVal)
            return true;
        return false;
    }

    public static boolean checkImprovementEqualWithThreshold(double curObjFnVal, double candObjFnVal,
            int nonImprovingIter) {
        if (candObjFnVal <= curObjFnVal)
            return true;
        if (nonImprovingIter >= MA_THRESHOLD_ITER)
            return true;
        return false;
    }

    public static boolean checkOnlyImproving(double curObjFnVal, double candObjFnVal) {
        if (candObjFnVal < curObjFnVal)
            return true;
        return false;
    }

    public static boolean checkOnlyImprovingWithThreshold(double curObjFnVal, double candObjFnVal,
            int nonImprovingIter) {
        if (candObjFnVal <= curObjFnVal)
            return true;
        if (nonImprovingIter >= MA_THRESHOLD_ITER)
            return true;
        return false;
    }

    public static boolean checkAllMoves() {
        return true;
    }
}
