package abstractclasses;

import java.util.Map;

public abstract class LearningMechanism {
    public abstract void reward(int llh, int stateLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal);
    public abstract Map<Integer, Double> getRewardList(int stateLLH);
    public abstract Map<Integer, Map<String, Double>> getOtherStats(int stateLLH);
}
