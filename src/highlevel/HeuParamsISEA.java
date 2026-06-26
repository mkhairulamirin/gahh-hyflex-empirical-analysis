package highlevel;

import java.util.Random;

import entities.HeuristicSequence;

public class HeuParamsISEA {
    private static final double min = 0.2;
    private static final double max = 1.0;
    private static final double startMin = 0.4;
    private static final double addValue = 0.5;
    private static final double changeValue = 0.3;
    
    public static void init() {
//        min = 0.2;
//        max = 1.0;
//        startMin = 0.4;
//        addValue = 0.5;
//        changeValue = 0.3;
    }
    
    public static void initVals(HeuristicSequence ch) {
        double paramVal = startMin + addValue * new Random().nextDouble();
        ch.setDOS(paramVal);
        ch.setIM(paramVal);
    }
    
    public static void updateVals(HeuristicSequence ch) {
        double paramVal = 0.01 + changeValue * new Random().nextDouble();
        if (new Random().nextBoolean())
            paramVal *= -1;
        ch.setDOS(paramVal);
        ch.setIM(paramVal);
    }
}
