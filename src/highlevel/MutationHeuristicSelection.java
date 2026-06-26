package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import algorithmic_components.mutation.MxDiversity;
import algorithmic_components.tabu_mechanism.TabuHeuMechanism;
import entities.LoopOutput;
import entities.MutationRecord;
import util.AppUtil;
import util.Constants;

public class MutationHeuristicSelection extends SuperHeuristicSelection {
    private static int MX_HEU_SEL = RND_HEU_SEL;
    
    public static void reset() {
        MX_HEU_SEL = RND_HEU_SEL;
    }

    public static void setMethod(int hs) {
        MX_HEU_SEL = hs;
    }

    public static int select(List<Integer> pool, int stateLLH, MutationRecord mxrec) {
        return select(pool, Learning.getRewardList(stateLLH), stateLLH, Constants.TNMT_SIZE, mxrec);
    }

    private static int select(List<Integer> pool, Map<Integer, Double> rewardList, int stateLLH, int tnmtSize,
            MutationRecord mxrec) {
        List<Integer> availablePool = new ArrayList<>(pool);
        if (TabuHeuMechanism.isEnabled())
            availablePool = TabuHeuMechanism.getNonTabuHeu(availablePool, mxrec);

        switch (MX_HEU_SEL) {
            case RND_HEU_SEL:
                return MutationHeuristicSelection.selectRandom(availablePool);
            case RWS_HEU_SEL:
                return MutationHeuristicSelection.selectRWS(availablePool, rewardList);
            case TNMT_HEU_SEL:
                return MutationHeuristicSelection.selectTournament(availablePool, rewardList, tnmtSize);
            case GREEDY_HEU_SEL:
                return selectGreedy(availablePool, rewardList, stateLLH);
            default:
                return MutationHeuristicSelection.selectRandom(availablePool);
        }
    }

    private static int selectGreedy(List<Integer> pool, Map<Integer, Double> rewardList, int stateLLH) {
        int maxLLH = -1;
        double maxReward = Double.NEGATIVE_INFINITY;
        List<Integer> equalRewards = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : rewardList.entrySet()) {
            int llh = entry.getKey();
            if (!pool.contains(llh))
                continue;
            if (MxDiversity.isTabuMx(stateLLH, llh))
                continue;
            double reward = entry.getValue();
            if (reward > maxReward) {
                maxLLH = llh;
                maxReward = reward;
                equalRewards.clear();
                equalRewards.add(llh);
            } else if (reward == maxReward) {
                equalRewards.add(llh);
            }
        }
        if (!equalRewards.isEmpty()) {
            int rndIdx = AppUtil.getRandomNumber(0, equalRewards.size());
            maxLLH = equalRewards.get(rndIdx);
        }
        printRewardList(rewardList, pool, maxLLH);
        return maxLLH;
    }
}
