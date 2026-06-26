package params;

import java.util.Random;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;

public abstract class ParameterTuning {
    protected Random rng;
    protected static final int[] popSizeVals = { 5, 10, 15, 20, 25, 30, 35, 40, 45, 50 };
    protected static final int[] maxIterVals = { 10, 20, 30, 40, 50 }; // @TODO: remove since using time as stopping
                                                                       // criterion
    protected static final double[] cxRateVals = { 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9 };
    protected static final double[] mxRateVals = { 0.1, 0.2, 0.3, 0.4, 0.5, 0.6, 0.7, 0.8, 0.9 };
    protected static final int[] initChLnVals = { 2, 3, 4, 5, 6, 7, 8, 9, 10 };
    protected static final int[] restartIterVals = { 5, 10, 15, 20 };
    protected static final int[] reinitT1Vals = { 15000, 30000, 45000, 60000 };
    protected static final int[] reinitT2Vals = { 15000, 30000, 45000, 60000 };
    protected static final int[] timeWindowVals = { 5, 10, 15, 20 };
    protected static final int[] scalingFactorVals = { 1, 2, 3, 4, 5, 6, 7, 8, 9, 10 };
    protected static final double[] phThresholdVals = { 25, 50, 75, 100 };
    protected static final double[] phToleranceVals = { 0.05, 0.10, 0.15, 0.20 };
    protected static final int[] emcqMaxNonImprovVals = { 2, 3, 4, 5 };
    protected static final int[] noOfSamplesVals = { 5, 10, 15, 20, 25, 30 };
    protected static final int[] noOfFnCallsVals = { 5, 10, 15, 20, 25, 30 };
    protected static final int[] ssMaxNonImprovVals = { 5, 6, 7, 8, 9, 10 };

    protected int tunedPopSize;
    protected int tunedMaxIter;
    protected double tunedCxRate;
    protected double tunedMxRate;
    protected int tunedInitChLn;
    protected int tunedRestartIter;
    protected int tunedReinitT1;
    protected int tunedReinitT2;
    protected int tunedTimeWindow;
    protected int tunedScalingFactor;
    protected double tunedPhThreshold;
    protected double tunedPhTolerance;
    protected int tunedEmcqMaxNonImprov;
    protected int tunedNoOfSamples;
    protected int tunedNoOfFnCalls;
    protected int tunedSsMaxNonImprov;

    public static final String[] tunableParams = {
//            "popSize",
//            "cxRate",
//            "mxRate",
//            "initChLn",
//            "restartIter",
//            "reinitT1",
//            "reinitT2",
//            "timeWindow",
//            "scalingFactor",
//            "phThreshold",
//            "phTolerance",
//            "emcqMaxNonImprov",
//            "noOfSamples",
//            "noOfFnCalls",
            "ssMaxNonImprov",
    };

    public ParameterTuning(long seed) {
        this.rng = new Random(seed);
    }

    public int getTunedPopSize() {
        checkTuned(tunedPopSize, popSizeVals);
        return tunedPopSize;
    }

    public int getTunedMaxIter() {
        checkTuned(tunedMaxIter, maxIterVals);
        return tunedMaxIter;
    }

    public double getTunedCxRate() {
        checkTuned(tunedCxRate, cxRateVals);
        return tunedCxRate;
    }

    public double getTunedMxRate() {
        checkTuned(tunedMxRate, mxRateVals);
        return tunedMxRate;
    }

    public int getTunedInitChLn() {
        checkTuned(tunedInitChLn, initChLnVals);
        return tunedInitChLn;
    }

    public int getTunedRestartIter() {
        checkTuned(tunedRestartIter, restartIterVals);
        return tunedRestartIter;
    }

    public int getTunedReinitT1() {
        checkTuned(tunedReinitT1, reinitT1Vals);
        return tunedReinitT1;
    }

    public int getTunedReinitT2() {
        checkTuned(tunedReinitT2, reinitT2Vals);
        return tunedReinitT2;
    }

    public int getTunedTimeWindow() {
        checkTuned(tunedTimeWindow, timeWindowVals);
        return tunedTimeWindow;
    }

    public int getTunedScalingFactor() {
        checkTuned(tunedScalingFactor, scalingFactorVals);
        return tunedScalingFactor;
    }

    public double getTunedPhThreshold() {
        checkTuned(tunedPhThreshold, phThresholdVals);
        return tunedPhThreshold;
    }

    public double getTunedPhTolerance() {
        checkTuned(tunedPhTolerance, phToleranceVals);
        return tunedPhTolerance;
    }

    public int getTunedEmcqMaxNonImprov() {
        checkTuned(tunedEmcqMaxNonImprov, emcqMaxNonImprovVals);
        return tunedEmcqMaxNonImprov;
    }

    public int getTunedNoOfSamples() {
        checkTuned(tunedNoOfSamples, noOfSamplesVals);
        return tunedNoOfSamples;
    }

    public int getTunedNoOfFnCalls() {
        checkTuned(tunedNoOfFnCalls, noOfFnCallsVals);
        return tunedNoOfFnCalls;
    }

    public int getTunedSsMaxNonImprov() {
        checkTuned(tunedSsMaxNonImprov, ssMaxNonImprovVals);
        return tunedSsMaxNonImprov;
    }

    private void checkTuned(int tuned, int[] vals) {
        try {
            if (IntStream.of(vals).noneMatch(j -> j == tuned))
                throw new Exception("int not tuned");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    private void checkTuned(double tuned, double[] vals) {
        try {
            if (DoubleStream.of(vals).noneMatch(j -> j == tuned))
                throw new Exception("double not tuned");
        } catch (Exception e) {
            System.err.println(e.getMessage());
            System.exit(1);
        }
    }

    public abstract void tune();
}
