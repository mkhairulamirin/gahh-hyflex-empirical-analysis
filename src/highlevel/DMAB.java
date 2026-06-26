package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import entities.Credit;
import entities.CreditDMAB;
import lowlevel.LowLevelHeuristics;
import util.Constants;

public class DMAB {
    public static int TIME_WINDOW = 20; // @sabar2015
    public static int SCALING_FACTOR = 10; // C @soriaalcaraz2020
    public static int EI_SCALING_FACTOR = 10; // fitness
    public static int EX_SCALING_FACTOR = 10; // Hamming
    public static double PH_THRESHOLD = 100; // \gamma_{ph} @soriaalcaraz2020
    public static double PH_TOLERANCE = 0.15; // \delta @soriaalcaraz2020

    private int stateLLH;
    private int neutralUsageFrequency;
    private int explorationUsageFrequency;
    private int exploitationUsageFrequency;

    private List<CreditDMAB> creditList = new ArrayList<>();

    public static void resetConstants() {
        TIME_WINDOW = 20;
        SCALING_FACTOR = 10;
        EI_SCALING_FACTOR = 1;
        EX_SCALING_FACTOR = 10;
        PH_THRESHOLD = 100;
        PH_TOLERANCE = 0.15;
    }

    public DMAB(int stateLLH, List<Integer> llhPool) {
        this.stateLLH = stateLLH;
        for (Integer actionLLH : llhPool) {
            creditList.add(new CreditDMAB(this, actionLLH));
        }
    }

    public static void setTimeWindow(int timeWindow) {
        TIME_WINDOW = timeWindow;
    }

    public static void setScalingFactor(int scalingFactor) {
        SCALING_FACTOR = scalingFactor;
    }

    public static void setExplorationScalingFactor(int sf) {
        EX_SCALING_FACTOR = sf;
    }

    public static void setExploitationScalingFactor(int sf) {
        EI_SCALING_FACTOR = sf;
    }

    public static void setPhThreshold(double phThreshold) {
        PH_THRESHOLD = phThreshold;
    }

    public static void setPhTolerance(double phTolerance) {
        PH_TOLERANCE = phTolerance;
    }

    public int getStateLLH() {
        return this.stateLLH;
    }

    public List<CreditDMAB> getCreditList() {
        return this.creditList;
    }

    public CreditDMAB getLlhCredit(int llhId) {
        return creditList.stream().filter(c -> llhId == c.getActionLLH()).findFirst().orElse(null);
    }

    public CreditDMAB getMaxActionLLH(List<Integer> pool) {
//        System.out.println("Select " + stateLLH);
        CreditDMAB maxCredit = null;
        for (CreditDMAB crd : this.creditList) {
            if (!pool.contains(crd.getActionLLH()))
                continue;

//            System.out.println("CR " + crd.getActionLLH() + " ("
//                    + (Constants.isUseSearchStage()
//                            ? LowLevelHeuristics.isExploitationLLH(crd.getActionLLH())
//                                    ? crd.getExploitationNoOfTimesUsed()
//                                    : crd.getExplorationNoOfTimesUsed()
//                            : crd.getNeutralNoOfTimesUsed())
//                    + "): " + crd.getComputedQty());
            if (maxCredit == null) {
                maxCredit = crd;
                continue;
            }

            if (crd.getComputedQty() > maxCredit.getComputedQty()) {
                maxCredit = crd;
            } else if (crd.getComputedQty() == maxCredit.getComputedQty()) {
                if (new Random().nextBoolean())
                    maxCredit = crd;
            }
        }
//        System.out.println("Selected -> " + maxCredit.getActionLLH() + " = " + maxCredit.getComputedQty());
        return maxCredit;
    }
    
    public CreditDMAB getMinActionLLH(List<Integer> pool) {
      CreditDMAB minCredit = null;
      for (CreditDMAB crd : this.creditList) {
          if (!pool.contains(crd.getActionLLH()))
              continue;

          if (minCredit == null) {
              minCredit = crd;
              continue;
          }

          if (crd.getComputedQty() < minCredit.getComputedQty()) {
              minCredit = crd;
          } else if (crd.getComputedQty() == minCredit.getComputedQty()) {
              if (new Random().nextBoolean())
                  minCredit = crd;
          }
      }
      return minCredit;
  }

    public void increaseNeutralUsageFrequency() {
        this.neutralUsageFrequency++;
    }

    public void increaseExplorationUsageFrequency() {
        this.explorationUsageFrequency++;
    }

    public void increaseExploitationUsageFrequency() {
        this.exploitationUsageFrequency++;
    }

    public void increaseUsageFrequency(int selectedActionLLH) {
        if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExplorationLLH(selectedActionLLH)) {
            this.explorationUsageFrequency++;
        } else if (Constants.IS_CH_EXPLORE_LLH_ONLY && LowLevelHeuristics.isExploitationLLH(selectedActionLLH)) {
            this.exploitationUsageFrequency++;
        } else {
            this.neutralUsageFrequency++;
        }

        // TODO: ILSHH - Safely remove
//        Integer searchStage = Constants.getSearchStage();
//        if (searchStage == null) {
//            this.neutralUsageFrequency++;
//            return;
//        }
//
//        switch (searchStage) {
//            case Constants.EXPLORATION_STAGE:
//                this.explorationUsageFrequency++;
//                break;
//            case Constants.EXPLOITATION_STAGE:
//                this.exploitationUsageFrequency++;
//                break;
//            default:
//                this.neutralUsageFrequency++;
//                break;
//        }
    }

    public int getTotalNoOfTimesUsed(int selectedActionLLH) {
        // TODO: ILSHH - Check for error in returning the correct type of usage
        // frequency
        int total = 0;
        for (CreditDMAB crd : creditList) {
            if (Constants.isUseSearchStage()) {
                int crdActionLLH = crd.getActionLLH();
                if (!isInvolvedPool(crdActionLLH, selectedActionLLH))
                    continue;
            }

            total += crd.getNoOfTimesUsed();
        }
        return total;
    }

    public void updateBanditCredit(int selectedActionLLH) {
//        System.out.println("Update " + stateLLH);
        for (CreditDMAB crd : creditList) {
            if (Constants.isUseSearchStage()) {
                int crdActionLLH = crd.getActionLLH();
                if (!isInvolvedPool(crdActionLLH, selectedActionLLH))
                    continue;
            }

            // TODO: ILSHH - Safely remove
//            Integer searchStage = Constants.getSearchStage();
//            if (searchStage != null) {
//                Integer llh = crd.getActionLLH();
//                boolean isLlhForCurrentStage = (searchStage == Constants.EXPLORATION_STAGE && LowLevelHeuristics.isExplorationLLH(llh))
//                        || (searchStage == Constants.EXPLOITATION_STAGE && LowLevelHeuristics.isExploitationLLH(llh));
//                if (!isLlhForCurrentStage)
//                    continue;
//            }

            crd.updateComputedQty();
//            System.out.println("CR " + crd.getActionLLH() + ": " + crd.getComputedQty());
        }

//        if (stateLLH > LowLevelHeuristics.getLlhPool().size()) {
//            System.out.println("Stage: " + (Constants.getSearchStage() == Constants.EXPLORATION_STAGE ? "R" : "I"));
//            for (CreditDMAB crd : creditList) {
//                System.out.println(crd.getActionLLH() + ": " + crd.getComputedQty());
//            }
//            System.out.println();
//        }
    }

    public void restartBandit() {
        for (CreditDMAB crd : creditList) {
            crd.resetIndicators();
        }
    }

    private boolean isInvolvedPool(int actionLLH, int refActionLLH) {
        boolean isMatchedExploration = LowLevelHeuristics.isExplorationLLH(refActionLLH)
                && LowLevelHeuristics.isExplorationLLH(actionLLH);
        boolean isMatchedExploitation = LowLevelHeuristics.isExploitationLLH(refActionLLH)
                && LowLevelHeuristics.isExploitationLLH(actionLLH);
        return isMatchedExploration || isMatchedExploitation;
    }
}
