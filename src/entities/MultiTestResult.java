package entities;

import java.util.ArrayList;
import java.util.List;

public class MultiTestResult {
    private List<HolmAdjustedP> holmAdjustedPList = new ArrayList<>();
    
    public void addAdjustedP(double p, int i, int j) {
        this.holmAdjustedPList.add(new HolmAdjustedP(i, j, p));
    }
    
    public List<HolmAdjustedP> getAdjustedPList() {
        return this.holmAdjustedPList;
    }
}
