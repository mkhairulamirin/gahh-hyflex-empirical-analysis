package highlevel;

import java.util.ArrayList;
import java.util.List;

import entities.Credit;
import lowlevel.LowLevelHeuristics;

// @TODO: Safely remove, duplicate of DMAB
public class CreditAssignment {
    public static final int TIME_WINDOW = 20; // @sabar2015
    public static final int SCALING_FACTOR = 10; // C @soriaalcaraz2020
    public static final double PH_THRESHOLD = 100; // \gamma_{ph} @soriaalcaraz2020
    public static final double PH_TOLERANCE = 0.15; // \delta @soriaalcaraz2020

    public static List<Credit> llhCreditList = new ArrayList<>();
    
    private static int timeStep = 0; // t

    static {
        for (Integer llhId : LowLevelHeuristics.getLlhPool()) {
            llhCreditList.add(new Credit(llhId));
        }
    }
    
    public static void init() {
        llhCreditList.clear();
        timeStep = 0;
        for (Integer llhId : LowLevelHeuristics.getLlhPool()) {
            llhCreditList.add(new Credit(llhId));
        }
    }

    public static int getTotalNoOfTimesUsed() {
        int total = 0;
        for (Credit cr : llhCreditList) {
            total += cr.getNoOfTimesUsed();
        }
        return total;
    }
    
    public static void increaseTimeStep() {
        timeStep++;
    }
    
    public static int getTimeStep() {
        return timeStep;
    }
    
    public static void restartBandit() {
        for (Credit cr : llhCreditList) {
            cr.resetIndicators();
        }
    }
    
    public static void updateBanditCredit() {
        for (Credit cr : llhCreditList) {
            cr.updateComputedQty();
        }
    }
    
    public static Credit getCreditById(int llhId) {
        return llhCreditList.stream().filter(c -> c.getLlhID() == llhId).findFirst().orElse(null);
    }
}
