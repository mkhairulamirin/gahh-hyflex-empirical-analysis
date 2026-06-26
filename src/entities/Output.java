package entities;

import java.util.ArrayList;
import java.util.List;

public class Output {
    private List<Double> objVals = new ArrayList<>();
    private List<Long> timestamps = new ArrayList<>();
    private List<Integer> hamDists = new ArrayList<>();
    private List<Integer> searchStages = new ArrayList<>();
    private List<Integer> explorationPool = new ArrayList<>();
    private List<Integer> exploitationPool = new ArrayList<>();
    private List<Integer> llhUsages = new ArrayList<>();
    private List<Double> dispersions = new ArrayList<>();
    private List<Double> candidateSolns = new ArrayList<>();
    private List<Integer> restart = new ArrayList<>();
    private List<Integer> acceptance = new ArrayList<>();
    private MasterPlan bestDomainSoln;
    private double bestObjectiveValue;
    private double executionTime;
    private String bIdentifier;
    private String rIdentifier;
    
    public Output() {}
    
    public List<Double> getObjVals() {
        return this.objVals;
    }
    
    public List<Long> getTimestamps() {
        return this.timestamps;
    }
    
    public List<Integer> getHamDists() {
        return this.hamDists;
    }
    
    public List<Integer> getSearchStages() {
        return this.searchStages;
    }
    
    public List<Integer> getExplorationPool() {
        return this.explorationPool;
    }
    
    public List<Integer> getExploitationPool() {
        return this.exploitationPool;
    }
    
    public List<Integer> getLlhUsages() {
        return this.llhUsages;
    }
    
    public List<Double> getDispersions() {
        return this.dispersions;
    }
    
    public List<Integer> getRestart() {
        return restart;
    }
    
    public List<Integer> getAcceptance() {
        return acceptance;
    }
    
    public MasterPlan getBestDomainSoln() {
        return this.bestDomainSoln;
    }
    
    public double getBestObjectiveValue() {
        return this.bestObjectiveValue;
    }

    public double getExecutionTime() {
        return this.executionTime;
    }
    
    public List<Double> getCandidateSolns() {
        return this.candidateSolns;
    }
    
    public String getBatchIdentifier() {
        return this.bIdentifier;
    }
    
    public String getRunIdentifier() {
        return this.rIdentifier;
    }
    
    public void setObjVals(List<Double> objVals) {
        this.objVals = objVals;
    }
    
    public void setTimestamps(List<Long> timestamps) {
        this.timestamps = timestamps;
    }
    
    public void setHamDists(List<Integer> hamDists) {
        this.hamDists = hamDists;
    }
    
    public void setSearchStages(List<Integer> searchStages) {
        this.searchStages = searchStages;
    }
    
    public void setExplorationPool(List<Integer> explorationPool) {
        this.explorationPool = explorationPool;
    }
    
    public void setExploitationPool(List<Integer> exploitationPool) {
        this.exploitationPool = exploitationPool;
    }
    
    public void setLlhUsages(List<Integer> llhUsages) {
        this.llhUsages = llhUsages;
    }
    
    public void setDispersions(List<Double> dispersions) {
        this.dispersions = dispersions;
    }
    
    public void setCandidateSolns(List<Double> candidateSolns) {
        this.candidateSolns = candidateSolns;
    }
    
    public void setRestart(List<Integer> restart) {
        this.restart = restart;
    }
    
    public void setAcceptance(List<Integer> acceptance) {
        this.acceptance = acceptance;
    }
    
    public void setBestDomainSoln(MasterPlan bestDomainSoln) {
        this.bestDomainSoln = bestDomainSoln;
    }
    
    public void setBestObjectiveValue(double bestObjectiveValue) {
        this.bestObjectiveValue = bestObjectiveValue;
    }
    
    public void setExecutionTime(double executionTime) {
        this.executionTime = executionTime;
    }
    
    public void setBatchIdentifier(String id) {
        this.bIdentifier = id;
    }
    
    public void setRunIdentifier(String id) {
        this.rIdentifier = id;
    }
    
    public void reset() {
        this.objVals.clear();
        this.timestamps.clear();
        this.hamDists.clear();
        this.searchStages.clear();
        this.explorationPool.clear();
        this.exploitationPool.clear();
        this.llhUsages.clear();
        this.dispersions.clear();
        this.candidateSolns.clear();
        this.restart.clear();
        this.acceptance.clear();
    }
}
