package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Random;

import entities.LoopOutput;
import util.AppMath;
import util.AppUtil;

public class SuperHeuristicSelection {
    public static final int RND_HEU_SEL = 1;
    public static final int RWS_HEU_SEL = 2;
    public static final int TNMT_HEU_SEL = 3;
    public static final int GREEDY_HEU_SEL = 4;
    
    protected static int selectRandom(List<Integer> pool) {
        int rndIdx = AppMath.getRandomNumber(0, pool.size());
        return pool.get(rndIdx);
    }

    protected static int selectRWS(List<Integer> pool, Map<Integer, Double> rewardList) {
        double[] rewards = new double[pool.size()];
        for (int i = 0; i < pool.size(); i++) {
            int llh = pool.get(i);
            rewards[i] = rewardList.get(llh);
        }

        int selectedIdx = -1;
        double[] probabilities = AppUtil.getSelectProb(rewards);
        // TODO: Add seed
        double rnd = new Random().nextDouble();
        double cumulative = 0;
        for (int i = 0; i < pool.size(); i++) {
            cumulative += probabilities[i];
            if (rnd < cumulative) {
                selectedIdx = i;
                break;
            }
        }
        int selectedLLH = pool.get(selectedIdx);
        printRewardList(rewardList, pool, selectedLLH);
        return selectedLLH;
    }

    protected static int selectTournament(List<Integer> pool, Map<Integer, Double> rewardList, int tnmtSize) {
        if (pool.size() == 1)
            return pool.get(0);

        List<Integer> poolClone = new ArrayList<>(pool);
        List<Integer> tnmtSelected = new ArrayList<>();
        for (int j = 0; j < tnmtSize; j++) {
            int rndIdx = AppMath.getRandomNumber(0, poolClone.size());
            tnmtSelected.add(pool.get(rndIdx));
            poolClone.remove(rndIdx);
        }
        int tnmtBest = -1;
        for (Integer llh : tnmtSelected) {
            if (tnmtBest < 0) {
                tnmtBest = llh;
                continue;
            }
            if (rewardList.get(llh) > rewardList.get(tnmtBest)) // minimization
                tnmtBest = llh;
        }
        printRewardList(rewardList, pool, tnmtBest);
        return tnmtBest;
    }

    protected static int selectGreedy(List<Integer> pool, Map<Integer, Double> rewardList) {
        int maxLLH = -1;
        double maxReward = Double.NEGATIVE_INFINITY;
        List<Integer> equalRewards = new ArrayList<>();
        for (Map.Entry<Integer, Double> entry : rewardList.entrySet()) {
            int llh = entry.getKey();
            if (!pool.contains(llh))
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

    protected static void printRewardList(Map<Integer, Double> rewardList, List<Integer> pool, int selectedLLH) {
//        LoopOutput.println("\t\t\t\t\tReward list");
        for (Map.Entry<Integer, Double> entry : rewardList.entrySet()) {
            int llh = entry.getKey();
            if (!pool.contains(llh))
                continue;
            double reward = entry.getValue();
            LoopOutput.println("\t\t\t\t\t" + llh + " " + reward);
        }
        LoopOutput.println("\t\t\t\t\tSelected: " + selectedLLH);
    }
}
