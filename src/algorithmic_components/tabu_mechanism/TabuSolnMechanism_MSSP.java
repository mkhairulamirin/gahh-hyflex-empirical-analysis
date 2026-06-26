package algorithmic_components.tabu_mechanism;

import java.util.ArrayList;
import java.util.List;

import entities.MasterPlan;

public class TabuSolnMechanism_MSSP {
    public static final int NO_TABU_SOLN = 0;
    public static final int LEHRBAUM_HAHA_TABU_SOLN = 1;
    private static int TABU_SOLN_MECHANISM = NO_TABU_SOLN;
    
    private static int tabuSize = 50; 
    private static List<MasterPlan> tabuSolnList = new ArrayList<>();
    
    public static void init() {
        reset();
        switch (TABU_SOLN_MECHANISM) {
            case LEHRBAUM_HAHA_TABU_SOLN:
                tabuSize = 50;
                break;
        }
    }
    
    private static void reset() {
        tabuSolnList.clear();
    }
    
    public static void setMethod(int id) {
        TABU_SOLN_MECHANISM = id;
    }
    
    public static boolean check(MasterPlan mp) {
        return tabuSolnList.contains(mp);
    }

    public static void add(MasterPlan mp) {
        if (tabuSolnList.size() >= tabuSize) {
            tabuSolnList.remove(0);
        }
        tabuSolnList.add(mp);
    }

    public static void remove(MasterPlan mp) {
        tabuSolnList.remove(mp);
    }
}
