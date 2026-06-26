package entities;

import java.util.ArrayList;
import java.util.List;

public class HeuristicSequence {
	public int id;
    private int index;
    private int pos;
    private List<Integer> seq = new ArrayList<>();
//	private List<Integer> mutatedIndices = new ArrayList<>();
    private MasterPlan mss;
    private double selectProb;
    private double fitness;
    private int nonImprovingCount = 0;
    private int disabledCount = 0;
    private boolean isEnabled = true;
    private double depthOfSearch = 0.2;
    private double mutationIntensity = 0.2;

    public HeuristicSequence() {
    }
    
    public HeuristicSequence(int id) {
    	this.id = id;
    }
    
    public void setId(int id) {
    	this.id = id;
    }
    
    public void setIndex(int idx) {
        this.index = idx;
    }

    public void resetIndex() {
        this.index = 0;
    }

    public int getIndex() {
        return this.index;
    }

    public void setPos(int pos) {
        this.pos = pos;
    }

    public int getPos() {
        return this.pos;
    }

    public void setHeuristicSequence(List<Integer> seq) {
        List<Integer> newSeq = new ArrayList<>();
        for (Integer i : seq) {
            newSeq.add(i);
        }
        this.seq = newSeq;
    }

    public List<Integer> getHeuristicSequence() {
        return this.seq;
    }

    public void addSequence(int heuristic) {
        this.seq.add(heuristic);
    }

    public void addSequence(int idx, int heuristic) {
        this.seq.add(idx, heuristic);
    }

    public void removeSequence(int idx) {
        this.seq.remove(idx);
    }

    public void replaceSequence(int heuristic, int idx) {
        this.seq.set(idx, heuristic);
    }

    public void clearSequence() {
        this.seq.clear();
    }

//	public void addMutatedIdx(int idx) {
//	    this.mutatedIndices.add(idx);
//	}
//	
//	public List<Integer> getMutatedIndices() {
//	    return this.mutatedIndices;
//	}

    public void setMasterPlan(MasterPlan mss) {
        this.mss = mss;
    }

    public MasterPlan getMasterPlan() {
        return this.mss;
    }

    public void setSelectProb(double selectProb) {
        this.selectProb = selectProb;
    }

    public double getSelectProb() {
        return this.selectProb;
    }

    public void setFitness(double fitness) {
        this.fitness = fitness;
    }

    public double getFitness() {
        return this.fitness;
    }

    public void disable() {
        this.isEnabled = false;
    }

    public void enable() {
        this.isEnabled = true;
    }

    public boolean isEnabled() {
        return this.isEnabled == true;
    }

    public void increaseNonImprovingCount() {
        this.nonImprovingCount++;
    }

    public void resetNonImprovingCount() {
        this.nonImprovingCount = 0;
    }

    public void setNonImprovingCount(int c) {
        this.nonImprovingCount = c;
    }

    public int getNonImprovingCount() {
        return this.nonImprovingCount;
    }

    public void increaseDisabledCount() {
        this.disabledCount++;
    }

    public void setDisabledCount(int c) {
        this.disabledCount = c;
    }

    public int getDisabledCount() {
        return this.disabledCount;
    }

    public double getMasterPlanFitness() {
        return this.getMasterPlan().getObjectiveValue();
    }

    public int getChromosomeLength() {
        return this.getHeuristicSequence().size();
    }
    
    public double getDOS() {
        return this.depthOfSearch;
    }
    
    public double getIM() {
        return this.mutationIntensity;
    }
    
    public void setDOS(double dos) {
        this.depthOfSearch = dos;
    }
    
    public void setIM(double im) {
        this.mutationIntensity = im;
    }

    public HeuristicSequence copy() {
        HeuristicSequence hs = new HeuristicSequence();
        hs.setHeuristicSequence(this.seq);
        hs.setFitness(this.fitness);
        hs.setMasterPlan(this.mss);
        hs.setId(this.id);
        hs.setIndex(this.index);
        hs.setPos(this.pos);
        hs.setSelectProb(this.selectProb);
        hs.setNonImprovingCount(this.nonImprovingCount);
        hs.setDisabledCount(this.disabledCount);
        hs.setDOS(this.depthOfSearch);
        hs.setIM(this.mutationIntensity);
        if (this.isEnabled)
            hs.enable();
        else
            hs.disable();

        return hs;
    }

    public HeuristicSequence copySequence() {
        HeuristicSequence hs = new HeuristicSequence();
        hs.setHeuristicSequence(this.seq);
        return hs;
    }

    @Override
    public boolean equals(Object o) {
        // If the object is compared with itself then return true
        if (o == this) {
            return true;
        }

        if (!(o instanceof HeuristicSequence)) {
            return false;
        }

        HeuristicSequence c = (HeuristicSequence) o;

        if (c.getIndex() != index || c.getFitness() != fitness)
            return false;
        
        // Compare the data members and return accordingly
        List<Integer> cSeq = c.getHeuristicSequence();
        
        if (cSeq.size() != seq.size())
            return false;
        
        for (int i = 0; i < cSeq.size(); i++) {
            if (cSeq.get(i) != seq.get(i))
                return false;
        }
        return true;
    }
}
