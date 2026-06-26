package highlevel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import AbstractClasses.ProblemDomain;
import abstractclasses.LearningMechanism;
import algorithmic_components.learning.DMABLearning;
import algorithmic_components.learning.MDPDMABLearning;
import algorithmic_components.learning.MDPRLLearning;
import entities.ApplicationRecord;
import entities.HeuAppRecord;
import lowlevel.LowLevelHeuristics;
import util.Constants;
import util.OutputStore;

public class Learning {
    private static final int DELAYED_REW_SIZE = 2;
    private static final int LLH_IDX = 0;
    private static final int STATE_LLH_IDX = 1;
    public static final int NO_LEARNING = 0;
    public static final int OFFLINE_LEARNING = 1;
    public static final int ONLINE_LEARNING = 2;
    public static final int MIXED_LEARNING = 3;
    public static final int DMAB_LEARNING = 4;
    public static final int MDP_DMAB_LEARNING = 5;
    public static final int MDP_RL_LEARNING = 6;
    public static int LEARNING_METHOD = NO_LEARNING;
    public static final int FITNESS_MEASURE = 1;
    public static final int IMPROVEMENT_MEASURE = 2;
    public static final int FOUND_BEST_MEASURE = 3; // @misir2012's AdapHH
    public static int LEARNING_MEASURE = FITNESS_MEASURE;
    public static final int NO_UPD = 0;
    public static final int REWARD_PENALTY_UPD = 1; // From @misir2012c
    public static final int REWARD_INACTION_UPD = 2;
    public static final int REWARD_EPSILON_PENALTY_UPD = 3;
    public static int LEARNING_UPD_SCHEME = NO_UPD;
    public static boolean IS_DELAYED_REWARD = false;
    private static List<int[]> delayedRewardList = new ArrayList<>();
    private static double delayedRewardObjFnValBef;
    private static LearningMechanism l;
    public static boolean IS_USE_UPD_ALPHA = false;
    private static double rewardAlpha = 0.5;
    private static double penaltyAlpha = 0;

    private static Map<Integer, Double> rewardList = new HashMap<Integer, Double>();

    public static void reset() {
        LEARNING_METHOD = NO_LEARNING;
        LEARNING_MEASURE = FITNESS_MEASURE;
        IS_DELAYED_REWARD = false;
        delayedRewardList = new ArrayList<>();
        delayedRewardObjFnValBef = 0;
        l = null;
        rewardList = new HashMap<Integer, Double>();
    }

    public static void init() {
        if (!hasLearning())
            return;
        switch (LEARNING_METHOD) {
            case ONLINE_LEARNING:
                for (Integer llh : LowLevelHeuristics.getLlhPool()) {
                    rewardList.put(llh, 1.0);
                }
                break;
            case MIXED_LEARNING:
                for (Integer llh : LowLevelHeuristics.getLlhPool()) {
                    rewardList.put(llh, 1.0);
                }
                break;
            case DMAB_LEARNING:
                l = new DMABLearning();
                break;
            case MDP_DMAB_LEARNING:
                l = new MDPDMABLearning();
                break;
            case MDP_RL_LEARNING:
                l = new MDPRLLearning();
                break;
        }
        if (IS_USE_UPD_ALPHA) {
            switch (LEARNING_UPD_SCHEME) {
                case REWARD_PENALTY_UPD:
                    rewardAlpha = 0.5;
                    penaltyAlpha = 0.5;
                    break;
                case REWARD_INACTION_UPD:
                    rewardAlpha = 0.5;
                    penaltyAlpha = 0;
                    break;
                case REWARD_EPSILON_PENALTY_UPD:
                    rewardAlpha = 0.6; // Get proper values (from literature)
                    penaltyAlpha = 0.4;
                    break;
            }
        }
    }

    public static void setMethod(int id) {
        LEARNING_METHOD = id;
    }

    public static void setMeasure(int meas) {
        LEARNING_MEASURE = meas;
    }

    public static void setUpdScheme(int upd) {
        LEARNING_UPD_SCHEME = upd;
    }

    public static void setIsUseUpdAlpha(boolean isUseAlpha) {
        IS_USE_UPD_ALPHA = isUseAlpha;
    }

    public static void setDelayedReward(boolean isDelayed) {
        IS_DELAYED_REWARD = isDelayed;
    }

    public static void reward(int llh, int stateLLH, double objFnValBefore, double objFnValAfter, double bestObjFnVal) {
        if (!hasLearning())
            return;
        switch (LEARNING_METHOD) {
            case ONLINE_LEARNING:
                double reward = getReward(objFnValBefore, objFnValAfter);
                updateReward(llh, reward);
                break;
            case MIXED_LEARNING:
                reward = getReward(objFnValBefore, objFnValAfter);
                updateReward(llh, reward);
                break;
            case DMAB_LEARNING:
                // TODO: Refactor - to use getReward() - currently using one in Constants
                l.reward(llh, -1, objFnValBefore, objFnValAfter, bestObjFnVal);
                break;
            case MDP_DMAB_LEARNING:
                l.reward(llh, stateLLH, objFnValBefore, objFnValAfter, bestObjFnVal);
                break;
            case MDP_RL_LEARNING:
                l.reward(llh, stateLLH, objFnValBefore, objFnValAfter, bestObjFnVal);
                break;
        }

    }

    private static double getReward(double objFnValBefore, double objFnValAfter) {
        double reward;
        switch (Learning.LEARNING_MEASURE) {
            case Learning.FITNESS_MEASURE:
                reward = Math.max(0, objFnValBefore - objFnValAfter);
                break;
            case Learning.IMPROVEMENT_MEASURE:
                if (objFnValAfter < objFnValBefore)
                    reward = 1;
                else
                    reward = 0;
                break;
            case Learning.FOUND_BEST_MEASURE:
                // TODO: Implement
                System.err.println("Error! Fitness measure not implemented.");
                reward = 0;
////                int res = objFnValAfter < bestObjFnVal ? 1 : 0;
////                reward = FB_MEAS_LEARNING_RATE * res * (1 - curReward);
//                reward = objFnValAfter < bestObjFnVal ? 1 : 0;
                break;
            default:
                System.err.println("Error! Fitness measure not implemented.");
                reward = 0;
                break;
        }
        return applyUpdScheme(reward);
    }

    private static void updateReward(int llh, double newReward) {
        rewardList.put(llh, rewardList.get(llh) + newReward);
    }

    public static double applyUpdScheme(double reward) {
        double updReward = 0;
        switch (LEARNING_UPD_SCHEME) {
            case REWARD_PENALTY_UPD:
            case REWARD_EPSILON_PENALTY_UPD:
                if (reward > 0)
                    updReward += (reward * (IS_USE_UPD_ALPHA ? rewardAlpha : 1));
                else
                    updReward += (reward * (IS_USE_UPD_ALPHA ? penaltyAlpha : 1));
                break;
            case REWARD_INACTION_UPD:
                if (reward > 0)
                    updReward += (reward * (IS_USE_UPD_ALPHA ? rewardAlpha : 1));
                else
                    updReward = 0;
                break;
            case NO_UPD:
                updReward += reward;
                break;
            default:
                System.err.println("Error! Invalid learning method.");
                break;
        }

        return updReward;
    }

    public static void addDelayedRewardHeu(int llh, int stateLLH) {
        if (!hasLearning() || !IS_DELAYED_REWARD)
            return;
        int[] delayedRewardLLH = new int[DELAYED_REW_SIZE];
        delayedRewardLLH[LLH_IDX] = llh;
        delayedRewardLLH[STATE_LLH_IDX] = stateLLH;
        delayedRewardList.add(delayedRewardLLH);
    }
    
    public static void setDelayedRewardObjFnValBef(double objFnValBefore) {
        delayedRewardObjFnValBef = objFnValBefore;
    }

    public static void updateDelayedReward(ProblemDomain problem, double delayedRewardObjFnValAft, double bestObjFnVal, ApplicationRecord apprec) {
        for (int[] dr : delayedRewardList) {
            int llh = dr[LLH_IDX];
            int stateLLH = dr[STATE_LLH_IDX];
            reward(llh, stateLLH, delayedRewardObjFnValBef, delayedRewardObjFnValAft, bestObjFnVal);
            // Disabled to prevent delayedReward from showing in apprec
//            if (Constants.IS_PRINT_GEN_RECORD) {
//                HeuAppRecord rec = new HeuAppRecord(llh, HFUtil.getHeuParamVal(problem, llh), stateLLH, delayedRewardObjFnValBef);
//                rec.setObjFnValAfter(delayedRewardObjFnValAft);
//                rec.updateLlhRewards(Learning.getRewardList(stateLLH),
//                        LowLevelHeuristics.isExploitationLLH(llh) ? LowLevelHeuristics.getExploitationPool()
//                                : LowLevelHeuristics.getExplorationPool());
//                rec.updateParamRewards(HFHeuristicParams.getParamRewardList(llh));
//                rec.updateUpdatedLlhRewards(Learning.getRewardList(stateLLH), Learning.getOtherStats(stateLLH),
//                        LowLevelHeuristics.isExploitationLLH(llh) ? LowLevelHeuristics.getExploitationPool()
//                                : LowLevelHeuristics.getExplorationPool());
//                apprec.addSeqRecord(rec);
//                OutputStore.addHeuAppRecord(rec);
//            }
        }
        delayedRewardList.clear();
        delayedRewardObjFnValBef = 0;
    }
    
    public static void updateDelayedReward(double delayedRewardObjFnValAft, double bestObjFnVal) {
        for (int[] dr : delayedRewardList) {
            int llh = dr[LLH_IDX];
            int stateLLH = dr[STATE_LLH_IDX];
            reward(llh, stateLLH, delayedRewardObjFnValBef, delayedRewardObjFnValAft, bestObjFnVal);
        }
        delayedRewardList.clear();
        delayedRewardObjFnValBef = 0;
    }

    public static Map<Integer, Double> getRewardList(int stateLLH) {
        if (!hasLearning())
            return null;
        switch (LEARNING_METHOD) {
            case OFFLINE_LEARNING:
                return null;
            case ONLINE_LEARNING:
                return rewardList;
            case MIXED_LEARNING:
                return rewardList;
            case DMAB_LEARNING:
                return l.getRewardList(-1);
            case MDP_DMAB_LEARNING:
                return l.getRewardList(stateLLH);
            case MDP_RL_LEARNING:
                return l.getRewardList(stateLLH);
            default:
                System.err.println("Error! Invalid learning method.");
                return null;
        }
    }

    public static Map<Integer, Map<String, Double>> getOtherStats(int stateLLH) {
        if (!hasLearning())
            return null;
        switch (LEARNING_METHOD) {
            case OFFLINE_LEARNING:
                return null;
            case ONLINE_LEARNING:
                return null;
            case MIXED_LEARNING:
                return null;
            case DMAB_LEARNING:
                return l.getOtherStats(-1);
            case MDP_DMAB_LEARNING:
                return l.getOtherStats(stateLLH);
            case MDP_RL_LEARNING:
                return l.getOtherStats(stateLLH);
            default:
                System.err.println("Error! Invalid learning method.");
                return null;
        }
    }

    private static boolean hasLearning() {
        return LEARNING_METHOD != NO_LEARNING;
    }
}
