package highlevel;

import java.util.Random;

public class RestartMechanism {
    public static final int THRESHOLD_RESTART = 1;
    public static final int STOCHASTIC_RESTART = 2;
    public static final int NO_RESTART = 3;
    public static final int TIME_RESTART = 4;
    public static final int ITER_RESTART = 5;
    public static final int FITNESS_RESTART = 6;
    private static int RESTART_METHOD = NO_RESTART;
    public static final int REINIT_TRIGGER = 1;
    public static final int PERT_BEST_TRIGGER = 2;
    public static final int PERT_CUR_TRIGGER = 3;
    public static int RESTART_TRIGGER = PERT_BEST_TRIGGER;
    // thresholdrestart parameters
    private static int maxNonImprovingIter = 6;
    private static long maxNonImprovingTime = 6000;
    private static double maxDiffToBestSoln = 1.5;
    // stochasticrestart parameters
    private static double restartProbability = 0.005;

    public void init() {
        maxNonImprovingIter = 6;
        maxNonImprovingTime = 6000;
        maxDiffToBestSoln = 1.5;
        restartProbability = 0.005;
    }

    public static void reset() {
        RESTART_METHOD = NO_RESTART;
        RESTART_TRIGGER = PERT_BEST_TRIGGER;
    }
    
    public static void setMethod(int methodId) {
        RESTART_METHOD = methodId;
    }
    
    public static void setTrigger(int id) {
        RESTART_TRIGGER = id;
    }

    public static boolean check(int nonImprovingIter, long nonImprovingTime, double curObjFnVal, double bestObjFnVal) {
        switch (RESTART_METHOD) {
            case THRESHOLD_RESTART:
                return checkByThreshold(nonImprovingIter, nonImprovingTime, curObjFnVal, bestObjFnVal);
            case STOCHASTIC_RESTART:
                return checkByStochastic();
            case TIME_RESTART:
                return checkByTime(nonImprovingTime);
            case ITER_RESTART:
                return checkByIter(nonImprovingIter);
            case FITNESS_RESTART:
                return checkByFitness(curObjFnVal, bestObjFnVal);
            default:
                return false;
        }
    }

    // @HAHA
    private static boolean checkByThreshold(int nonImprovingIter, long nonImprovingTime, double curObjFnVal,
            double bestObjFnVal) {
        double diffToBestSoln = curObjFnVal / bestObjFnVal;
        if (nonImprovingIter > maxNonImprovingIter || nonImprovingTime > maxNonImprovingTime
                || diffToBestSoln > maxDiffToBestSoln)
            return true;
        return false;
    }

    private static boolean checkByTime(long nonImprovingTime) {
        if (nonImprovingTime > maxNonImprovingTime)
            return true;
        return false;
    }

    private static boolean checkByIter(int nonImprovingIter) {
        if (nonImprovingIter > maxNonImprovingIter)
            return true;
        return false;
    }

    private static boolean checkByFitness(double curObjFnVal, double bestObjFnVal) {
        double diffToBestSoln = curObjFnVal / bestObjFnVal;
        if (diffToBestSoln > maxDiffToBestSoln)
            return true;
        return false;
    }

    private static boolean checkByStochastic() {
        double r = new Random().nextDouble();
        if (r < restartProbability)
            return true;
        return false;
    }
}
