package comparator;

import java.util.Comparator;
import java.util.Random;

import entities.HolmAdjustedP;

public class AdjustedPValueComparator implements Comparator<HolmAdjustedP> {
    private final long seed = new Random().nextLong();
    
    @Override
    public int compare(HolmAdjustedP p1, HolmAdjustedP p2) {
        double apv1 = p1.getAdjustedP();
        double apv2 = p2.getAdjustedP();
        
        if (apv1 == apv2) {
            long apv1Val = new Random(seed * p1.hashCode()).nextLong();
            long apv2Val = new Random(seed * p2.hashCode()).nextLong();
            
            return Long.compare(apv1Val, apv2Val);
        }
        
        return apv1 < apv2 ? -1 : 1;
    }

}
