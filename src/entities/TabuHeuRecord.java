package entities;

import java.util.ArrayList;
import java.util.List;

public class TabuHeuRecord {
public List<Integer> tabuHeuList = new ArrayList<>();
    
    public void addTabuHeu(int llh) {
        tabuHeuList.add(llh);
    }
    
    public void setTabuHeu(List<Integer> tabuHeuList) {
        this.tabuHeuList = tabuHeuList;
    }
}
