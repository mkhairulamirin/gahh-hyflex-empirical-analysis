package entities;

import java.util.ArrayList;
import java.util.List;

public class TabuSolnRecord {
    public List<Double> tabuSolnList = new ArrayList<>();
    
    public void addTabuSoln(double fitness) {
        tabuSolnList.add(fitness);
    }
    
    public void setTabuSoln(List<Double> tabuSolnList) {
        this.tabuSolnList.clear();
        for (Double fitness : tabuSolnList) {
            this.tabuSolnList.add(fitness);
        }
    }
}
