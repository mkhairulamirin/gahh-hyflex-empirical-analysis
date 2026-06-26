package entities;

import java.util.HashMap;
import java.util.Map;

import abstractclasses.SelectionRecord;

public class HeuAppRecord extends SelectionRecord {
    public int llh;
    public double param;
    public int stateLLH;
    public double objFnValBefore;
    public double objFnValAfter;
    public Map<Double, Double> paramRewards = new HashMap<>();
    public double[] cxSolnPop;
    public double selectedCxSoln;
    public boolean isTabuHeu = false;

    public HeuAppRecord(int stateLLH) {
        this.stateLLH = stateLLH;
    }
    
    public HeuAppRecord(int llh, double param, int stateLLH, double objFnValBefore) {
        this.llh = llh;
        this.param = param;
        this.stateLLH = stateLLH;
        this.objFnValBefore = objFnValBefore;
    }
    
    public void setLLH(int llh) {
        this.llh = llh;
    }
    
    public void setParam(double param) {
        this.param = param;
    }
    
    public void setObjFnValBefore(double objFnVal) {
        this.objFnValBefore = objFnVal;
    }
    
    public void setObjFnValAfter(double objFnVal) {
        this.objFnValAfter = objFnVal;
    }
    
    public void updateParamRewards(Map<Double, Double> paramRewardList) {
        if (paramRewardList == null)
            return;
        
        for (Map.Entry<Double, Double> entry : paramRewardList.entrySet()) {
            double paramVal = entry.getKey();
            double reward = entry.getValue();
            paramRewards.put(paramVal, reward);
        }
    }
    
    public void setCxSolnPop(double[] cxSolnPop) {
        this.cxSolnPop = cxSolnPop.clone();
    }
    
    public void setSelectedCxSoln(double cxSolnFitness) {
        this.selectedCxSoln = cxSolnFitness;
    }
    
    public void setIsTabuHeu(boolean isTabuHeu) {
        this.isTabuHeu = isTabuHeu;
    }
    
    public HeuAppRecord copy() {
        HeuAppRecord hrec = new HeuAppRecord(stateLLH);
        hrec.setLLH(llh);
        hrec.setParam(param);
        hrec.setObjFnValBefore(objFnValBefore);
        hrec.setObjFnValAfter(objFnValAfter);
        if (cxSolnPop != null)
            hrec.setCxSolnPop(cxSolnPop.clone());
        hrec.updateParamRewards(paramRewards);
        hrec.setSelectedCxSoln(selectedCxSoln);
        hrec.setIsTabuHeu(isTabuHeu);
        hrec.copySR(this);
        return hrec;
    }
}
