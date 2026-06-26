package abstractclasses;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class SelectionRecord {
    public Map<Integer, Double> llhRewards = new HashMap<>();
    public Map<Integer, Map<String, Double>> updatedLlhRewards = new HashMap<>();
    public List<Integer> tabuHeuristics = new ArrayList<>();

    public void updateLlhRewards(Map<Integer, Double> rewardList, List<Integer> pool) {
        if (rewardList == null)
            return;
        
        for (Map.Entry<Integer, Double> entry : rewardList.entrySet()) {
            int llh = entry.getKey();
            if (!pool.contains(entry.getKey()))
                continue;
            double reward = entry.getValue();
            llhRewards.put(llh, reward);
        }
    }
    
    public void updateUpdatedLlhRewards(Map<Integer, Double> rewardList, Map<Integer, Map<String, Double>> otherStats, List<Integer> pool) {
        if (rewardList == null)
            return;
        
        for (Map.Entry<Integer, Double> entry : rewardList.entrySet()) {
            int llh = entry.getKey();
            if (!pool.contains(entry.getKey()))
                continue;
            double reward = entry.getValue();
            Map<String, Double> rstat = new HashMap<String, Double>();
            rstat.put("Reward", reward);
            updatedLlhRewards.put(llh, rstat);
        }
        
        if (otherStats == null)
            return;
        
        for (Map.Entry<Integer, Map<String, Double>> entry : otherStats.entrySet()) {
            int llh = entry.getKey();
            if (!pool.contains(entry.getKey()))
                continue;
            Map<String, Double> stat = entry.getValue();
            updatedLlhRewards.put(llh, stat);
        }
    }
    
    public void addTabuHeuristic(int llh) {
        this.tabuHeuristics.add(llh);
    }
    
    public void copySR(SelectionRecord sr) {
        //
        if (sr.llhRewards == null)
            return;
        
        for (Map.Entry<Integer, Double> entry : sr.llhRewards.entrySet()) {
            int llh = entry.getKey();
            double reward = entry.getValue();
            llhRewards.put(llh, reward);
        }
        
        //
        if (sr.updatedLlhRewards == null)
            return;
        
        for (Map.Entry<Integer, Map<String, Double>> entry : sr.updatedLlhRewards.entrySet()) {
            int llh = entry.getKey();
            
            //
            Map<String, Double> stat = entry.getValue();
            Map<String, Double> statCopy = new HashMap<>();
            
            if (stat == null)
                return;
            
            for (Map.Entry<String, Double> entry2 : stat.entrySet()) {
                String statName = entry2.getKey();
                double statVal = entry2.getValue();
                statCopy.put(statName, statVal);
            }
            
            updatedLlhRewards.put(llh, statCopy);
        }
        
        // 
        for (Integer th : sr.tabuHeuristics) {
            tabuHeuristics.add(th);
        }
    }
}
