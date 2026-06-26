package entities;

import java.util.ArrayList;
import java.util.List;

public class MutateChRecord {
    public HeuristicSequence ogCh;
    public List<MutationRecord> mutation = new ArrayList<>();
    public HeuristicSequence mutatedCh;

    public MutateChRecord(HeuristicSequence ch) {
        this.ogCh = ch.copy();
    }

    public void addMxRecord(MutationRecord mxrec) {
        this.mutation.add(mxrec);
    }

    public void setMutatedCH(HeuristicSequence ch) {
        this.mutatedCh = ch.copy();
    }
}
