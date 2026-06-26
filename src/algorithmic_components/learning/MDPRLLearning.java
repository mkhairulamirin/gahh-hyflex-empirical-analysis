package algorithmic_components.learning;

import java.util.HashMap;
import java.util.Map;

import abstractclasses.LearningMechanism;
import lowlevel.LowLevelHeuristics;

public class MDPRLLearning extends LearningMechanism {
    public static Map<Integer, RL> mdpRewardsList = new HashMap<>();

    public MDPRLLearning() {
        for (Integer llh : LowLevelHeuristics.getLlhPool()) {
            RL rl = new RL(llh, LowLevelHeuristics.getLlhPool());
            mdpRewardsList.put(llh, rl);
        }
        
        // To be used by no stateLLH mutation
        RL rl = new RL(LowLevelHeuristics.getLlhPool().size(), LowLevelHeuristics.getLlhPool());
        mdpRewardsList.put(LowLevelHeuristics.getLlhPool().size(), rl);
    }
    
    @Override
    public void reward(int llh, int stateLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal) {
        if (mdpRewardsList.isEmpty()) {
            System.err.println("Error! MDP rewards list not initialized.");
            return;
        }
        RL rl = mdpRewardsList.get(stateLLH);
        rl.reward(llh, objFnValBefore, objFnValAfter, bestObjFnVal);
    }

    @Override
    public Map<Integer, Double> getRewardList(int stateLLH) {
        if (mdpRewardsList.isEmpty()) {
            System.err.println("Error! MDP rewards list not initialized.");
            return null;
        }
        RL rl = mdpRewardsList.get(stateLLH);
        return rl.rewardsList;
    }

    @Override
    public Map<Integer, Map<String, Double>> getOtherStats(int stateLLH) {
        return null;
    }
}
