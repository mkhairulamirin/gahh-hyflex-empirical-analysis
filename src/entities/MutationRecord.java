package entities;

import abstractclasses.SelectionRecord;

public class MutationRecord extends SelectionRecord {
    public int ogLLH;
    public int stateLLH;
    public boolean isMutated;
    public int mutatedLLH;

    public MutationRecord(int llh) {
        this.ogLLH = llh;
    }

    public void setStateLLH(int llh) {
        this.stateLLH = llh;
    }

    public void setIsMutated(boolean isMutated) {
        this.isMutated = isMutated;
    }

    public void setMutatedLLH(int llh) {
        this.mutatedLLH = llh;
    }
}
