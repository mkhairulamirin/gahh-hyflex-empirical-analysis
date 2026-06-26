package highlevel;

import java.util.Map;
import java.util.Random;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import abstractclasses.HeuParams;
import algorithmic_components.heuristic_parameters.DMABHeuParams;
import entities.HeuristicSequence;

public class HFHeuristicParams {
    public static final int STATIC_PARAMS = 1;
    public static final int DYNAMIC_PARAMS = 2;
    public static final int ADAPTIVE_PARAMS = 3;
    public static final int SELF_ADAPT_PARAMS = 4;
    public static final int DMAB_PARAMS = 5;
    private static int PARAM_CONTROL = STATIC_PARAMS;
    public static boolean IS_SELF_ADAPTIVE = false;
    public static double defaultDOS = 0.2;
    public static double defaultIM = 0.2;
    private static HeuParams h;
    
    public static void reset() {
        PARAM_CONTROL = STATIC_PARAMS;
        IS_SELF_ADAPTIVE = false;
        defaultDOS = 0.2;
        defaultIM = 0.2;
        h = null;
    }

    public static void setMethod(int id) {
        PARAM_CONTROL = id;
    }

    public static void init(ProblemDomain problem) {
        switch (PARAM_CONTROL) {
            case STATIC_PARAMS:
                defaultDOS = problem.getDepthOfSearch();
                defaultIM = problem.getIntensityOfMutation();
                break;
            case ADAPTIVE_PARAMS:
                HeuParamsAdapHH.init();
                break;
            case SELF_ADAPT_PARAMS:
                IS_SELF_ADAPTIVE = true;
                break;
            case DMAB_PARAMS:
                h = new DMABHeuParams(problem);
                break;
        }
    }
    
    public static void set(ProblemDomain problem, HyperHeuristic hh, int llh) {
        set(problem, hh, null, llh);
    }

    public static void set(ProblemDomain problem, HyperHeuristic hh, HeuristicSequence ch, int llh) {
        switch (PARAM_CONTROL) {
            case STATIC_PARAMS:
                problem.setDepthOfSearch(defaultDOS);
                problem.setIntensityOfMutation(defaultIM);
                break;
            case DYNAMIC_PARAMS:
                double dos = new Random().nextDouble();
                double im = new Random().nextDouble()
                        * (1.0 - (double) hh.getElapsedTime() / (double) hh.getTimeLimit());
                problem.setDepthOfSearch(dos);
                problem.setIntensityOfMutation(im);
                break;
            case ADAPTIVE_PARAMS:
                problem.setDepthOfSearch(HeuParamsAdapHH.depthOfSearch);
                problem.setIntensityOfMutation(HeuParamsAdapHH.mutationIntensity);
                break;
            case SELF_ADAPT_PARAMS:
                if (ch != null ) {
                    problem.setDepthOfSearch(ch.getDOS());
                    problem.setIntensityOfMutation(ch.getIM());
                }
                break;
            case DMAB_PARAMS:
                double paramVal = h.getParamVal(llh);
                h.set(problem, llh, paramVal);
                break;
        }
    }

    // TODO: Refactor these 4 (update, updateReward, setChParams, updateChParams) into 1 function
    public static void update(double candObjFnVal, double curObjFnVal, double bestObjFnVal) {
        switch (PARAM_CONTROL) {
            case ADAPTIVE_PARAMS:
                HeuParamsAdapHH.updateVals(candObjFnVal, curObjFnVal, bestObjFnVal);
                break;
        }
    }
    
    public static void updateReward(int llh, double paramVal, double objFnValBefore, double objFnValAfter) {
        switch (PARAM_CONTROL) {
            case DMAB_PARAMS:
                h.updateReward(llh, paramVal, objFnValBefore, objFnValAfter);
                break;
        }
    }
    
    public static void setChParams(HeuristicSequence ch) {
        switch (PARAM_CONTROL) {
            case SELF_ADAPT_PARAMS:
                HeuParamsISEA.initVals(ch);
        }
    }
    
    public static void updateChParams(HeuristicSequence ch) {
        switch (PARAM_CONTROL) {
            case SELF_ADAPT_PARAMS:
                HeuParamsISEA.updateVals(ch);
        }
    }
    
    public static double getParamVal(int llh) {
        if (h == null)
            return -1;
        return h.getParamVal(llh);
    }
    
    public static Map<Double, Double> getParamRewardList(int llh) {
        if (h == null)
            return null;
        return h.getParamRewardList(llh);
    }
}
