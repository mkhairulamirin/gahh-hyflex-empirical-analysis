package params;

import java.util.ArrayList;
import java.util.List;

import entities.MasterPlan;
import highlevel.DMAB;
import highlevel.MoveAcceptance;
import highlevel.ProposedGAHHGMX;
import lowlevel.DomainSolution;
import main.Tuning;
import util.AppUtil;

public class JoshiParameterTuning extends ParameterTuning {
    private final int iter = 1;
    private final int N = 15;
    private final int TUNE_ITER = 2;
    private MasterPlan mp;
    private List<MasterPlan> candidateSolns = new ArrayList<>(N);

    public JoshiParameterTuning(long seed, MasterPlan mp) {
        super(seed);
        this.mp = mp;
        for (int i = 0; i < N; i++) {
            candidateSolns.add(DomainSolution.generateRandomSolution(mp));
        }
    }

    @Override
    public void tune() {
        estimateTime();

        // Run multiple times to re-tune with tuned parameters
        for (int i = 0; i < TUNE_ITER; i++) {
            for (String varName : tunableParams) {
                double tunedValue = tuneVar(getVals(varName), varName);
                setTuned(varName, tunedValue);
            }
        }
    }

    private double tuneVar(double[] vals, String varName) {
        int M = vals.length;
        double[][] deltaF = new double[N][M];

        // Apply algorithm with the parameter value, and store fitness delta
        for (int n = 0; n < iter; n++) {
            for (int i = 0; i < N; i++) {
                MasterPlan cnd = candidateSolns.get(i);

                for (int j = 0; j < M; j++) {
                    double val = vals[j];

                    double beforeF = cnd.getObjectiveValue();

                    ProposedGAHHGMX alg = new ProposedGAHHGMX(AppUtil.getDateIdentifier() + " - " + varName);
                    if (tunedPopSize != 0)
                        alg.setPopSize(tunedPopSize);
                    if (tunedCxRate != 0)
                        alg.setCxRate(tunedCxRate);
                    if (tunedMxRate != 0)
                        alg.setMxRate(tunedMxRate);
                    if (tunedInitChLn != 0)
                        alg.setInitChLn(tunedInitChLn);
                    if (tunedRestartIter != 0)
                        alg.setRestartIter(tunedRestartIter);
                    if (tunedReinitT1 != 0)
                        alg.setReinitT1(tunedReinitT1);
                    if (tunedReinitT2 != 0)
                        alg.setReinitT2(tunedReinitT2);
                    if (tunedNoOfSamples != 0)
                        alg.setNoOfSamples(tunedNoOfSamples);
                    if (tunedNoOfFnCalls != 0)
                        alg.setNoOfFnCalls(tunedNoOfFnCalls);
                    if (tunedSsMaxNonImprov != 0)
                        alg.setMaxNonImprov(tunedSsMaxNonImprov);
                    alg.setTimeLimit(Tuning.TIME_LIMIT);
                    alg.loadMasterPlan(cnd);

                    if (tunedTimeWindow != 0)
                        DMAB.setTimeWindow(tunedTimeWindow);
                    if (tunedScalingFactor != 0)
                        DMAB.setScalingFactor(tunedScalingFactor);
                    if (tunedPhThreshold != 0)
                        DMAB.setPhThreshold(tunedPhThreshold);
                    if (tunedPhTolerance != 0)
                        DMAB.setPhTolerance(tunedPhTolerance);

                    if (tunedEmcqMaxNonImprov != 0)
                        MoveAcceptance.setEmcqMaxNonImprov(tunedEmcqMaxNonImprov);
                    
                    alter(varName, val, alg);

                    alg.execute();

                    deltaF[i][j] = beforeF - alg.getBestSolutionValue();
                }
            }
        }

        int largestIdx = tune(deltaF, M);
        return vals[largestIdx];
    }

    private int tune(double[][] deltaF, int M) {
        double[][] ewMatrix = new double[N][M];

        // Update weight
        for (int j = 0; j < M; j++) {
            boolean hasPositiveSign = false;
            boolean hasNegativeSign = false;
            for (int i = 0; i < N; i++) {
                double deltaFi = deltaF[i][j];

                if (deltaFi > 0) {
                    hasPositiveSign = true;
                } else if (deltaFi < 0) {
                    hasNegativeSign = true;
                }
            }

            boolean hasMixedSign = false;
            if (hasPositiveSign && hasNegativeSign) {
                hasMixedSign = true;
            }

            boolean hasEqualSign = false;
            if (!hasPositiveSign && !hasNegativeSign) {
                hasEqualSign = true;
            }

            for (int i = 0; i < N; i++) {
                double deltaFi = deltaF[i][j];

                if (hasMixedSign) {
                    double weightI = Math.tanh(deltaFi / N);
                    ewMatrix[i][j] = weightI;
                } else if (hasEqualSign) {
                    ewMatrix[i][j] = -2;
                } else {
                    double weightI = Math.abs(Math.tanh(deltaFi / N));
                    ewMatrix[i][j] = weightI;
                }
            }
        }

        // Calculate mean value
        double[] muJ = new double[M];
        for (int j = 0; j < M; j++) {
            double totalWeight = 0;
            for (int i = 0; i < N; i++) {
                totalWeight += ewMatrix[i][j];
            }
            muJ[j] = totalWeight / N;
        }

        // Find largest mean value
        int largest = 0;
        for (int j = 0; j < M; j++) {
            if (muJ[j] > muJ[largest])
                largest = j;
        }
        return largest;
    }

    private double[] getVals(String varName) {
        try {
            switch (varName) {
                case "popSize":
                    return convertIntVals(popSizeVals);
                case "cxRate":
                    return cxRateVals;
                case "mxRate":
                    return mxRateVals;
                case "initChLn":
                    return convertIntVals(initChLnVals);
                case "restartIter":
                    return convertIntVals(restartIterVals);
                case "reinitT1":
                    return convertIntVals(reinitT1Vals);
                case "reinitT2":
                    return convertIntVals(reinitT2Vals);
                case "timeWindow":
                    return convertIntVals(timeWindowVals);
                case "scalingFactor":
                    return convertIntVals(scalingFactorVals);
                case "phThreshold":
                    return phThresholdVals;
                case "phTolerance":
                    return phToleranceVals;
                case "emcqMaxNonImprov":
                    return convertIntVals(emcqMaxNonImprovVals);
                case "noOfSamples":
                    return convertIntVals(noOfSamplesVals);
                case "noOfFnCalls":
                    return convertIntVals(noOfFnCallsVals);
                case "ssMaxNonImprov":
                    return convertIntVals(ssMaxNonImprovVals);
                default:
                    throw new Exception("Variable not found!");
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
        return null;
    }

    private void alter(String varName, double val, ProposedGAHHGMX alg) {
        try {
            switch (varName) {
                case "popSize":
                    alg.setPopSize((int) val);
                    break;
                case "cxRate":
                    alg.setCxRate(val);
                    break;
                case "mxRate":
                    alg.setMxRate(val);
                    break;
                case "initChLn":
                    alg.setInitChLn((int) val);
                    break;
                case "restartIter":
                    alg.setRestartIter((int) val);
                    break;
                case "reinitT1":
                    alg.setReinitT1((int) val);
                    break;
                case "reinitT2":
                    alg.setReinitT2((int) val);
                    break;
                case "timeWindow":
                    DMAB.setTimeWindow((int) val);
                    break;
                case "scalingFactor":
                    DMAB.setScalingFactor((int) val);
                    break;
                case "phThreshold":
                    DMAB.setPhThreshold(val);
                    break;
                case "phTolerance":
                    DMAB.setPhTolerance(val);
                    break;
                case "emcqMaxNonImprov":
                    MoveAcceptance.setEmcqMaxNonImprov((int) val);
                    break;
                case "noOfSamples":
                    alg.setNoOfSamples((int) val);
                    break;
                case "noOfFnCalls":
                    alg.setNoOfFnCalls((int) val);
                    break;
                case "ssMaxNonImprov":
                    alg.setMaxNonImprov((int) val);
                    break;
                default:
                    throw new Exception("Variable not found!");
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void setTuned(String varName, double val) {
        try {
            switch (varName) {
                case "popSize":
                    tunedPopSize = (int) val;
                    break;
                case "cxRate":
                    tunedCxRate = val;
                    break;
                case "mxRate":
                    tunedMxRate = val;
                    break;
                case "initChLn":
                    tunedInitChLn = (int) val;
                    break;
                case "restartIter":
                    tunedRestartIter = (int) val;
                    break;
                case "reinitT1":
                    tunedReinitT1 = (int) val;
                    break;
                case "reinitT2":
                    tunedReinitT2 = (int) val;
                    break;
                case "timeWindow":
                    tunedTimeWindow = (int) val;
                    break;
                case "scalingFactor":
                    tunedScalingFactor = (int) val;
                    break;
                case "phThreshold":
                    tunedPhThreshold = val;
                    break;
                case "phTolerance":
                    tunedPhTolerance = val;
                    break;
                case "emcqMaxNonImprov":
                    tunedEmcqMaxNonImprov = (int) val;
                    break;
                case "noOfSamples":
                    tunedNoOfSamples = (int) val;
                    break;
                case "noOfFnCalls":
                    tunedNoOfFnCalls = (int) val;
                    break;
                case "ssMaxNonImprov":
                    tunedSsMaxNonImprov = (int) val;
                    break;
                default:
                    throw new Exception("Variable not found!");
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private double[] convertIntVals(int[] iVals) {
        double[] dVals = new double[iVals.length];
        for (int i = 0; i < dVals.length; i++) {
            dVals[i] = iVals[i];
        }
        return dVals;
    }

    private void estimateTime() {
        double time = 0;
        for (String varName : tunableParams) {
            time += getVals(varName).length * N * Tuning.TIME_LIMIT;
        }
        double estimatedTime = TUNE_ITER * time;
        double estimatedSecs = estimatedTime / 1000;
        double estimatedMins = estimatedSecs / 60;
        double estimatedHrs = estimatedMins / 60;
        System.out.println((estimatedTime / 1000) + "s / " + estimatedMins + "m / " + estimatedHrs + "h");
    }
}
