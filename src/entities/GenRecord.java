package entities;

import java.util.ArrayList;
import java.util.List;

import highlevel.PopulationManager;

public class GenRecord {
    public int run;
    public int searchStage;
    public List<HeuristicSequence> pop = new ArrayList<>();
    public OffspringRecord offspring;
    public List<HeuristicSequence> updatedPop = new ArrayList<>();
    public SinglePointRecord singlePoint;
    public double[] curSolnPop;
    public double curObjFnVal;
    public double bestObjFnVal;
    public double candObjFnVal;
    public List<ApplicationRecord> appliedPop = new ArrayList<>();
    public List<TnmtEvalRecord> tnmtEvalRec = new ArrayList<>();
    public boolean restart;
    public AcceptanceRecord accRecord;
    
    public GenRecord(int run) {
        this.run = run;
    }
    
    public void setSearchStage(Integer stage) {
        if (stage == null)
            this.searchStage = -1; // Search stage not used
        else
            this.searchStage = stage;
    }
    
    public void setPopulation(List<HeuristicSequence> pop) {
        this.pop = PopulationManager.clonePopulation(pop);
    }
    
    public void addPopulation(HeuristicSequence ch) {
        this.pop.add(ch.copy());
    }
    
//    public void setOffspring(List<OffspringRecord> offrec) {
//        this.offspring = offrec;
//    }
    
    public void setOffspring(OffspringRecord offrec) {
        this.offspring = offrec;
    }
    
    public void setUpdatedPopulation(List<HeuristicSequence> pop) {
        this.updatedPop = PopulationManager.clonePopulation(pop);
    }
    
    public void addUpdatedPopulation(HeuristicSequence ch) {
        this.updatedPop.add(ch.copy());
    }
    
    public void setSinglePoint(SinglePointRecord sprec) {
        this.singlePoint = sprec;
    }
    
    public void setCurSolnPop(double[] curSolnPop) {
        if (curSolnPop != null)
            this.curSolnPop = curSolnPop.clone();
    }
    
    public void setCurObjFnVal(double curObjFnVal) {
        this.curObjFnVal = curObjFnVal;
    }
    
    public void setBestObjFnVal(double bestObjFnVal) {
        this.bestObjFnVal = bestObjFnVal;
    }
    
    public void setCandObjFnVal(double candObjFnVal) {
        this.candObjFnVal = candObjFnVal;
    }
    
    public void setAppliedPopulation(List<ApplicationRecord> apprec) {
        this.appliedPop = apprec;
    }
    
    public void addAppliedPopulation(ApplicationRecord apprec) {
        this.appliedPop.add(apprec);
    }
    
    public void setTnmtEvalRecord(List<TnmtEvalRecord> tnmtRec) {
        this.tnmtEvalRec = tnmtRec;
    }
    
    public void addTnmtEvalRecord(TnmtEvalRecord tnmtRec) {
        this.tnmtEvalRec.add(tnmtRec);
    }
    
    public void setRestart(boolean isRestarted) {
        this.restart = isRestarted;
    }
    
    public void setAcceptance(AcceptanceRecord accrec) {
        this.accRecord = accrec;
    }
    
    public GenRecord copy() {
        GenRecord grec = new GenRecord(run);
        grec.setSearchStage(searchStage);
        grec.setPopulation(pop);
        grec.setOffspring(offspring); // potential need deep copy
        grec.setUpdatedPopulation(updatedPop);
        grec.setSinglePoint(singlePoint);
        grec.setCurSolnPop(curSolnPop);
        grec.setCurObjFnVal(curObjFnVal);
        grec.setBestObjFnVal(bestObjFnVal);
        grec.setCandObjFnVal(candObjFnVal);
        grec.setAppliedPopulation(appliedPop); // need deep
        grec.setTnmtEvalRecord(tnmtEvalRec); // need deep
        grec.setRestart(restart);
        grec.setAcceptance(accRecord); // need deep
        return grec;
    }
}
