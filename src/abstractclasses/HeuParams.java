package abstractclasses;

import java.util.Map;

import AbstractClasses.ProblemDomain;

public abstract class HeuParams {
    protected static double[] IM_VALUES = { 0, 0.1, 0.2, 0.3, 0.4, 0.5, 0.6 }; // @adubi2022
    protected static double[] DOS_VALUES = { 0.5, 0.6, 0.7 }; // @adubi2022
    protected static int[] imLLH;
    protected static int[] dosLLH;
    
    public HeuParams(ProblemDomain problem) {
        imLLH = problem.getHeuristicsThatUseIntensityOfMutation();
        dosLLH = problem.getHeuristicsThatUseDepthOfSearch();
    }
    
    public void set(ProblemDomain problem, int llh, double paramVal) {
        if (isUseIM(llh))
            problem.setIntensityOfMutation(paramVal);
        else if (isUseDOS(llh))
            problem.setDepthOfSearch(paramVal);
    }
    
    protected static boolean isUseIM(int llh) {
        for (int i = 0; i < imLLH.length; i++) {
            if (imLLH[i] == llh)
                return true;
        }
        return false;
    }

    protected static boolean isUseDOS(int llh) {
        for (int i = 0; i < dosLLH.length; i++) {
            if (dosLLH[i] == llh)
                return true;
        }
        return false;
    }
    
    public abstract void updateReward(int llh, double paramVal, double objFnValBefore, double objFnValAfter);
    public abstract double getParamVal(int llh);
    public abstract Map<Double, Double> getParamRewardList(int llh);
    
}
