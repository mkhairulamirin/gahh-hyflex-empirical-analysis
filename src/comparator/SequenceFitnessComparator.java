package comparator;

import java.util.Comparator;
import java.util.Random;

import entities.HeuristicSequence;

public class SequenceFitnessComparator implements Comparator<HeuristicSequence> {
    private final long seed = new Random().nextLong();

    @Override
    public int compare(HeuristicSequence seq1, HeuristicSequence seq2) {
        if (seq1.getFitness() == seq2.getFitness()) {
            long seq1Value = new Random(seed * seq1.hashCode()).nextLong();
            long seq2Value = new Random(seed * seq2.hashCode()).nextLong();

            return Long.compare(seq1Value, seq2Value);
        }
        
        return seq1.getFitness() < seq2.getFitness() ? -1 : 1;
    }

}
