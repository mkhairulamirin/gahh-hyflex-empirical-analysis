package highlevel;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import AbstractClasses.HyperHeuristic;
import AbstractClasses.ProblemDomain;
import AbstractClasses.ProblemDomain.HeuristicType;
import abstractclasses.MyHyperHeuristic;
import algorithmic_components.tabu_mechanism.TabuHeuMechanism;
import entities.ApplicationRecord;
import entities.GenRecord;
import entities.HeuAppRecord;
import entities.HeuristicSequence;
import entities.LoopOutput;
import lowlevel.LowLevelHeuristics;
import lowlevel.SolutionInitialization;
import util.AppUtil;
import util.Constants;
import util.OutputStore;

public class HFUtil {
    private static final long LS_TIME_LIMIT = 600000;
    private static final int PROFILE_APPLICATION = 1;
    private static final long PROFILE_DIFF_THRESHOLD = 900;
    private static List<Integer> cxSolnPos = new ArrayList<>();
    private static List<Integer> curSolnPos = new ArrayList<>();
    private static double[] cxSolnFitness;
    private static double[] curSolnFitness;

    private static MyHyperHeuristic myhh;
    private static ProblemDomain problem;

    private static boolean isHillClimbLS = false;

    public static void init(MyHyperHeuristic hyp, ProblemDomain pb) {
        myhh = hyp;
        problem = pb;
        cxSolnPos.clear();
        curSolnPos.clear();
        cxSolnFitness = null;
        curSolnFitness = null;
        isHillClimbLS = false;
    }

    public static void setHillClimbLS(boolean isHC) {
        isHillClimbLS = isHC;
    }

    public static double applySequence(ProblemDomain problem, HeuristicSequence ch, int origin, int dest,
            HyperHeuristic hh, double curObjFnVal, double bestObjFnVal, ApplicationRecord apprec) {
        List<Integer> seq = ch.getHeuristicSequence();
        double objFnVal = problem.getFunctionValue(origin);
        int stateLLH = LowLevelHeuristics.getLlhPool().size();
        for (int i = 0; i < seq.size(); i++) {
            int llh = seq.get(i);
            if (TabuHeuMechanism.check(llh)) {
                problem.copySolution(i == 0 ? origin : dest, dest);
                if (Constants.IS_PRINT_GEN_RECORD) {
                    HeuAppRecord rec = new HeuAppRecord(stateLLH);
                    rec.setIsTabuHeu(true);
                    apprec.addSeqRecord(rec);
                }
                continue;
            }
            HFHeuristicParams.set(problem, hh, ch, llh);
            double objFnValBefore = objFnVal;
            HeuAppRecord rec = null;
            if (Constants.IS_PRINT_GEN_RECORD)
                rec = new HeuAppRecord(llh, getHeuParamVal(problem, llh), stateLLH, objFnValBefore);
            objFnVal = apply(problem, llh, i == 0 ? origin : dest, dest, rec);
            LoopOutput.println("\t\t\t" + llh + " " + getHeuParamVal(problem, llh) + " " + objFnValBefore + " "
                    + objFnVal + " " + (objFnValBefore - objFnVal) + " " + stateLLH);
            if (Constants.IS_PRINT_GEN_RECORD) {
                rec.setObjFnValAfter(objFnVal);
                rec.updateLlhRewards(Learning.getRewardList(stateLLH), LowLevelHeuristics.getChromosomeLlhPool());
                rec.updateParamRewards(HFHeuristicParams.getParamRewardList(llh));
            }
            if (Constants.IS_USE_ONLINE_LEARNING && Learning.IS_DELAYED_REWARD) {
                Learning.addDelayedRewardHeu(llh, stateLLH);
                if (i == 0)
                    Learning.setDelayedRewardObjFnValBef(objFnValBefore);
            } else if (Constants.IS_USE_ONLINE_LEARNING) {
                Learning.reward(llh, stateLLH, objFnValBefore, objFnVal, bestObjFnVal);
                if (Constants.IS_PRINT_GEN_RECORD)
                    rec.updateUpdatedLlhRewards(Learning.getRewardList(stateLLH), Learning.getOtherStats(stateLLH),
                            LowLevelHeuristics.getChromosomeLlhPool());
            }
            HFHeuristicParams.updateReward(llh, getHeuParamVal(problem, llh), objFnValBefore, objFnVal);
            if (Constants.IS_PRINT_GEN_RECORD) {
                apprec.addSeqRecord(rec);
                OutputStore.addHeuAppRecord(rec);
            }
            if (myhh.checkTimeExpired())
                break;
            stateLLH = llh;
        }
        ch.setFitness(objFnVal);
        ch.setPos(dest);
        return objFnVal;
    }

    public static double applyMultiLS(ProblemDomain problem, int origin, int dest, int tempPos, int lastHeu,
            HyperHeuristic hh, double curObjFnVal, double bestObjFnVal, ApplicationRecord apprec) {
        int stateLLH = lastHeu;
        double objFnVal = problem.getFunctionValue(origin);
        List<Integer> enabledPool = new ArrayList<>(LowLevelHeuristics.getLsPhaseLlhPool());
        List<Integer> disabledPool = new ArrayList<>();
        int count = 0;
        long startTime = System.currentTimeMillis();
        long intervalTime = System.currentTimeMillis();
        long spentTime = intervalTime - startTime;
        while (!enabledPool.isEmpty() && spentTime < LS_TIME_LIMIT) {
            HeuAppRecord rec = null;
            if (Constants.IS_PRINT_GEN_RECORD)
                rec = new HeuAppRecord(stateLLH);
            int llh = HeuristicSelection.select(enabledPool, stateLLH, rec);
            HFHeuristicParams.set(problem, hh, llh);
//            if (isSeparateEiSeqAndLsReward)
//                llh = MultiListLsDMAB.selectLsLLH(stateLLH, enabledPool);
//            else
//                llh = GA.selectLlhByMaxMultiDMAB(stateLLH, enabledPool);
            int llhIdx = enabledPool.indexOf(llh);
            double objFnValBefore = objFnVal;
            double appliedObjFnVal = apply(problem, llh, count == 0 ? origin : dest, tempPos, rec);
            if (Constants.IS_PRINT_GEN_RECORD) {
                rec.setLLH(llh);
                rec.setParam(getHeuParamVal(problem, llh));
                rec.setObjFnValBefore(objFnValBefore);
                rec.setObjFnValAfter(appliedObjFnVal);
                rec.updateLlhRewards(Learning.getRewardList(stateLLH), enabledPool);
                rec.updateParamRewards(HFHeuristicParams.getParamRewardList(llh));
            }
            LoopOutput.println("\t\t\t\t" + llh + " " + getHeuParamVal(problem, llh) + " " + objFnValBefore + " "
                    + appliedObjFnVal + " " + (objFnValBefore - appliedObjFnVal) + " " + stateLLH);
            Learning.reward(llh, stateLLH, objFnValBefore, appliedObjFnVal, bestObjFnVal);
            HFHeuristicParams.updateReward(llh, getHeuParamVal(problem, llh), objFnValBefore, appliedObjFnVal);
            if (Constants.IS_PRINT_GEN_RECORD) {
                rec.updateUpdatedLlhRewards(Learning.getRewardList(stateLLH), Learning.getOtherStats(stateLLH),
                        enabledPool);
                apprec.addLsRecord(rec);
                OutputStore.addHeuAppRecord(rec);
            }
            if (myhh.checkTimeExpired())
                break;
            if (appliedObjFnVal >= objFnValBefore) {
                if (!isHillClimbLS) {
                    problem.copySolution(tempPos, dest);
                    objFnVal = appliedObjFnVal;
                } else if (count == 0) {
                    problem.copySolution(origin, dest);
                }
                enabledPool.remove(llhIdx);
                disabledPool.add(llh);
            } else {
                problem.copySolution(tempPos, dest);
                objFnVal = appliedObjFnVal;
                if (!disabledPool.isEmpty()) {
                    enabledPool.addAll(disabledPool);
                    disabledPool.clear();
                }
            }
            stateLLH = llh;
            count++;
            intervalTime = System.currentTimeMillis();
            spentTime = intervalTime - startTime;
        }

        return objFnVal;
    }

    public static double applySingleLS(ProblemDomain problem, int origin, int dest, int lastHeu, HyperHeuristic hh,
            double curObjFnVal, double bestObjFnVal, ApplicationRecord apprec) {
        int stateLLH = lastHeu;
        double objFnVal = problem.getFunctionValue(origin);
        List<Integer> exploitationPool = new ArrayList<>(LowLevelHeuristics.getLsPhaseLlhPool());
        int count = 0;
        long startTime = System.currentTimeMillis();
        long intervalTime = System.currentTimeMillis();
        long spentTime = intervalTime - startTime;
        while (!exploitationPool.isEmpty() && spentTime < LS_TIME_LIMIT) {
            HeuAppRecord rec = new HeuAppRecord(stateLLH);
            int llh = HeuristicSelection.select(exploitationPool, stateLLH, rec);
            HFHeuristicParams.set(problem, hh, llh);
            exploitationPool.remove(exploitationPool.indexOf(llh));
            double objFnValBefore = objFnVal;
            objFnVal = apply(problem, llh, count == 0 ? origin : dest, dest, rec);
            rec.setLLH(llh);
            rec.setParam(getHeuParamVal(problem, llh));
            rec.setObjFnValBefore(objFnValBefore);
            rec.setObjFnValAfter(objFnVal);
            rec.updateLlhRewards(Learning.getRewardList(stateLLH), exploitationPool);
            rec.updateParamRewards(HFHeuristicParams.getParamRewardList(llh));
            LoopOutput.println("\t\t\t\t" + llh + " " + getHeuParamVal(problem, llh) + " " + objFnValBefore + " "
                    + objFnVal + " " + (objFnValBefore - objFnVal) + " " + stateLLH);

            Learning.reward(llh, stateLLH, objFnValBefore, objFnVal, bestObjFnVal);
            HFHeuristicParams.updateReward(llh, getHeuParamVal(problem, llh), objFnValBefore, objFnVal);
            rec.updateUpdatedLlhRewards(Learning.getRewardList(stateLLH), Learning.getOtherStats(stateLLH),
                    exploitationPool);
            apprec.addLsRecord(rec);
            OutputStore.addHeuAppRecord(rec);
            if (myhh.checkTimeExpired())
                break;
            stateLLH = llh;
            count++;
            intervalTime = System.currentTimeMillis();
            spentTime = intervalTime - startTime;
        }
        return objFnVal;
    }

    public static double apply(ProblemDomain problem, int llh, int origin, int dest, HeuAppRecord rec) {
        if (isCxLLH(problem, llh)) {
            int cxSolnPos = getCxSoln(rec);
            return problem.applyHeuristic(llh, origin, cxSolnPos > -1 ? cxSolnPos : origin, dest);
        } else {
            return problem.applyHeuristic(llh, origin, dest);
        }
    }

    public static void acceptance(ProblemDomain problem, int curPos, int candPos, int bestPos, int nonImprovingIter,
            long elapsedTime, int ksatsNonImproveIterLimit) {
        double curObjFnVal = problem.getFunctionValue(curPos);
        double candObjFnVal = problem.getFunctionValue(candPos);
        double bestObjFnVal = problem.getFunctionValue(bestPos);

        boolean isAccepted = MoveAcceptance.check(curObjFnVal, candObjFnVal, bestObjFnVal, nonImprovingIter,
                elapsedTime, ksatsNonImproveIterLimit);

        if (isAccepted) {
            problem.copySolution(candPos, curPos);
            if (candObjFnVal < bestObjFnVal)
                problem.copySolution(candPos, bestPos);
        }
    }

    public static void triggerRestart(ProblemDomain problem, int curPos, int bestPos) {
        switch (RestartMechanism.RESTART_TRIGGER) {
            case RestartMechanism.REINIT_TRIGGER:
                problem.initialiseSolution(curPos);
                break;
            case RestartMechanism.PERT_BEST_TRIGGER:
                int llh = HeuristicSelection.select(LowLevelHeuristics.getRestartLlhPool(),
                        LowLevelHeuristics.getLlhPool().size());
                problem.applyHeuristic(llh, bestPos, curPos);
                break;
            case RestartMechanism.PERT_CUR_TRIGGER:
                llh = HeuristicSelection.select(LowLevelHeuristics.getRestartLlhPool(),
                        LowLevelHeuristics.getLlhPool().size());
                problem.applyHeuristic(llh, curPos, curPos);
                break;
            default:
                System.out.println("Error! No restart trigger.");
        }
    }

    public static int profileInstance(ProblemDomain problem) {
        if (getAvgTime(problem) < PROFILE_DIFF_THRESHOLD)
            return Constants.PROFILE_EASY_INSTANCE;
        else
            return Constants.PROFILE_HARD_INSTANCE;
    }

    public static long getAvgTime(ProblemDomain problem) {
//        long timeStart = System.currentTimeMillis();
        List<Integer> llhPool = LowLevelHeuristics.getLlhPool();

        int noOfSolutions = 3 + llhPool.size() * PROFILE_APPLICATION;
        problem.setMemorySize(noOfSolutions);
        problem.initialiseSolution(0);
        if (myhh.checkTimeExpired())
            return 0;
        problem.initialiseSolution(1); // For CX
        if (myhh.checkTimeExpired())
            return 0;

        long[][] timeRecord = new long[PROFILE_APPLICATION][llhPool.size()];
        long[] totalTimeRecord = new long[llhPool.size()];
        long[] averageTimeRecord = new long[llhPool.size()];

        for (int i = 0; i < PROFILE_APPLICATION; i++) {
            double objFnVal = problem.getFunctionValue(0);
//            int stateLLH = LowLevelHeuristics.getLlhPool().size();
            for (int j = 0; j < llhPool.size(); j++) {
                Integer llh = llhPool.get(j);
                int afterPos = i * llhPool.size() + j;

//                HFHeuristicParams.set(problem, hh, llh);
//                double paramVal = -1;
//                if (isUseDmabHeuParams && isUseDmabHeuParamsWhenPreP) {
//                    paramVal = MultiListHeuDMAB.selectParamVal(llh);
//                    if (MultiListHeuDMAB.isUseIM(llh))
//                        problem.setIntensityOfMutation(paramVal);
//                    else if (MultiListHeuDMAB.isUseDOS(llh))
//                        problem.setDepthOfSearch(paramVal);
//                }

                long timeBefore;
//                double objFnValBefore = objFnVal;
                if (isCxLLH(problem, llh)) {
                    timeBefore = System.currentTimeMillis();
                    objFnVal = problem.applyHeuristic(llh, 0, 1, afterPos);
                    if (myhh.checkTimeExpired())
                        return 0;
                } else {
                    timeBefore = System.currentTimeMillis();
                    objFnVal = problem.applyHeuristic(llh, 0, afterPos);
                    if (myhh.checkTimeExpired())
                        return 0;
                }
                long timeAfter = System.currentTimeMillis();
                timeRecord[i][j] = timeAfter - timeBefore;

//                Learning.reward(llh, stateLLH, objFnValBefore, objFnVal);
//                HFHeuristicParams.updateReward(llh, HFHeuristicParams.getParamVal(llh), objFnValBefore, objFnVal);
//                if (IS_USE_DMAB && isRewardHeuWhenPreP) {
//                    if (IS_USE_ML_DMAB) {
//                        MultiListDMAB.updateDmabReward(stateLLH, llh, objFnValBefore, objFnVal);
////                        MultiListDMAB.updateHyFlexDmabReward(stateLLH, llh, problem, DMAB_BEF_POS, destPos, beforeObjFnVal, afterObjFnVal);
//                        stateLLH = llh;
//                        if (isUseDmabHeuParams)
//                            MultiListHeuDMAB.updateDmabReward(llh, paramVal, objFnValBefore, objFnVal);
//                    } else {
//                        SingleListDMAB.updateDmabReward(llh, objFnValBefore, objFnVal);
//                    }
//                }

                problem.copySolution(afterPos, 0);
            }
        }

        long totalAvgTime = 0;
        for (int j = 0; j < llhPool.size(); j++) {
            totalTimeRecord[j] = 0;
            for (int i = 0; i < PROFILE_APPLICATION; i++) {
                totalTimeRecord[j] += timeRecord[i][j];
            }
            averageTimeRecord[j] = totalTimeRecord[j] / PROFILE_APPLICATION;
            totalAvgTime += averageTimeRecord[j];
        }
        return totalAvgTime;
    }

    public static void groupHeuHF(ProblemDomain problem) {
        int[] ls = problem.getHeuristicsOfType(HeuristicType.LOCAL_SEARCH);
        int[] cx = problem.getHeuristicsOfType(HeuristicType.CROSSOVER);
        int[] mx = problem.getHeuristicsOfType(HeuristicType.MUTATION);
        int[] rr = problem.getHeuristicsOfType(HeuristicType.RUIN_RECREATE);
        int[] o = problem.getHeuristicsOfType(HeuristicType.OTHER);

        if (ls != null) {
            for (int i = 0; i < ls.length; i++) {
                LowLevelHeuristics.getExploitationPool().add(ls[i]);
            }
        }
        if (cx != null) {
            for (int i = 0; i < cx.length; i++) {
                LowLevelHeuristics.getExplorationPool().add(cx[i]);
            }
        }
        if (mx != null) {
            for (int i = 0; i < mx.length; i++) {
                LowLevelHeuristics.getExplorationPool().add(mx[i]);
            }
        }
        if (rr != null) {
            for (int i = 0; i < rr.length; i++) {
                LowLevelHeuristics.getExplorationPool().add(rr[i]);
            }
        }
        if (o != null) {
            for (int i = 0; i < o.length; i++) {
                LowLevelHeuristics.getExplorationPool().add(o[i]);
            }
        }
    }

    public static boolean isCxLLH(ProblemDomain problem, int llhID) {
        int[] cxLLH = problem.getHeuristicsOfType(HeuristicType.CROSSOVER);
        for (int i = 0; i < cxLLH.length; i++) {
            if (cxLLH[i] == llhID)
                return true;
        }
        return false;
    }

    /**
     * Cx soln pop
     */
    public static void initCxSolnPop(ProblemDomain problem, int offset, int size) {
        cxSolnPos.clear();
        cxSolnFitness = new double[size];
        for (int i = 0; i < size; i++) {
            problem.initialiseSolution(offset + i);
            if (myhh.checkTimeExpired())
                break;
            cxSolnPos.add(offset + i);
            cxSolnFitness[i] = problem.getFunctionValue(offset + i);
        }
    }

    public static int getCxSoln(HeuAppRecord rec) {
        if (cxSolnPos.isEmpty()) {
            System.err.println("Error! Crossover solution position not set.");
            return -1;
        } else if (cxSolnPos.size() == 1) {
            if (Constants.IS_PRINT_GEN_RECORD) {
                rec.setCxSolnPop(cxSolnFitness);
                rec.setSelectedCxSoln(cxSolnFitness[0]);
            }
            return cxSolnPos.get(0);
        } else {
//			LoopOutput.println("\t\t\t\tCx soln pop");
//			for (int i = 0; i < cxSolnPos.size(); i++) {
//				LoopOutput.println("\t\t\t\t" + cxSolnFitness[i]);
//			}
            int rndIdx = AppUtil.getRandomNumber(0, cxSolnPos.size());
//			LoopOutput.println("\t\t\t\tSelected: " + cxSolnFitness[rndIdx]);
            if (Constants.IS_PRINT_GEN_RECORD) {
                rec.setCxSolnPop(cxSolnFitness);
                rec.setSelectedCxSoln(cxSolnFitness[rndIdx]);
            }
            return cxSolnPos.get(rndIdx);
        }
    }

    public static void updateCxSoln(ProblemDomain problem, int candPos) {
        if (cxSolnPos.isEmpty())
            return;
        int rndIdx = AppUtil.getRandomNumber(0, cxSolnPos.size());
        problem.copySolution(candPos, cxSolnPos.get(rndIdx));
        cxSolnFitness[rndIdx] = problem.getFunctionValue(candPos);
    }

    public static void restartCxSolnPop(ProblemDomain problem, int bestPos) {
        for (int i = 0; i < cxSolnPos.size(); i++) {
            int pos = cxSolnPos.get(i);
            triggerRestart(problem, pos, bestPos);
            cxSolnFitness[i] = problem.getFunctionValue(pos);
        }
    }

    /**
     * Cur soln pop
     */
    // TODO: Refactor - common functions for cur and cx soln pops
    public static void initCurSolnPop(ProblemDomain problem, int offset, int size) {
        curSolnPos.clear();
        curSolnFitness = new double[size];
        for (int i = 0; i < size; i++) {
            problem.initialiseSolution(offset + i);
            if (myhh.checkTimeExpired())
                break;
            curSolnPos.add(offset + i);
            curSolnFitness[i] = problem.getFunctionValue(offset + i);
        }
    }

    public static int getCurSoln(ProblemDomain problem, int tnmtSize) {
        return getCurSoln(problem, tnmtSize, null);
    }

    public static int getCurSoln(ProblemDomain problem, int tnmtSize, GenRecord grec) {
        if (curSolnPos.isEmpty()) {
            System.err.println("Error! Current solution position not set.");
            return -1;
        } else if (curSolnPos.size() == 1) {
            if (grec != null)
                grec.setCurSolnPop(curSolnFitness);
            return curSolnPos.get(0);
        } else {
            LoopOutput.println("\tCur soln pop");
            for (int i = 0; i < curSolnPos.size(); i++) {
                LoopOutput.println("\t" + curSolnFitness[i]);
            }
            if (grec != null)
                grec.setCurSolnPop(curSolnFitness);
            List<Integer> curSolnPopClone = new ArrayList<>(curSolnPos);
            int selectedPos = -1;
            double bestObjFnVal = Double.POSITIVE_INFINITY;
            for (int i = 0; i < tnmtSize; i++) {
                int idx = AppUtil.getRandomNumber(0, curSolnPopClone.size());
                int pos = curSolnPopClone.get(idx);
                double objFnVal = problem.getFunctionValue(pos);
                if (objFnVal < bestObjFnVal) {
                    selectedPos = pos;
                    bestObjFnVal = objFnVal;
                }
                curSolnPopClone.remove(idx);
            }
            LoopOutput.println("\tSelected: " + curSolnFitness[curSolnPos.indexOf(selectedPos)]);
            return selectedPos;
        }
    }

    public static void reduceCurSolnPop(ProblemDomain problem) {
        if (curSolnPos.size() == 1)
            return;
        int bestPos = -1;
        double bestObjFnVal = Double.POSITIVE_INFINITY;
        for (int i = 0; i < curSolnPos.size(); i++) {
            int pos = curSolnPos.get(i);
            double objFnVal = problem.getFunctionValue(pos);
            if (objFnVal < bestObjFnVal) {
                bestPos = pos;
                bestObjFnVal = objFnVal;
            }
        }
        curSolnPos.clear();
        curSolnPos.add(bestPos);
        curSolnFitness = new double[1];
        curSolnFitness[0] = problem.getFunctionValue(bestPos);
    }

    public static void updateCurSolnPop(ProblemDomain problem, int curPos, int candPos, int tnmtSize,
            boolean isAccepted) {
        double curFitness = problem.getFunctionValue(curPos);
        double candFitness = problem.getFunctionValue(candPos);
        boolean isImproving = curFitness - candFitness > 0;
        if (curSolnPos.size() == 1) {
            if (isAccepted) {
                problem.copySolution(candPos, curSolnPos.get(0));
                curSolnFitness[0] = candFitness;
            }
        } else {
            if (isImproving) {
                problem.copySolution(candPos, curPos);
                curSolnFitness[curSolnPos.indexOf(curPos)] = candFitness;
            } else {
                List<Integer> curSolnPopClone = new ArrayList<>(curSolnPos);
                int worstPos = -1;
                double worstObjFnVal = Double.NEGATIVE_INFINITY; // minimization
                for (int j = 0; j < tnmtSize; j++) {
                    int idx = AppUtil.getRandomNumber(0, curSolnPopClone.size());
                    int pos = curSolnPopClone.get(idx);
                    double objFnVal = problem.getFunctionValue(pos);
                    if (objFnVal > worstObjFnVal) {
                        worstPos = pos;
                        worstObjFnVal = objFnVal;
                    }
                    curSolnPopClone.remove(idx);
                }
                problem.copySolution(candPos, worstPos);
                curSolnFitness[curSolnPos.indexOf(worstPos)] = candFitness;
            }
        }
    }

    public static void restartCurSolnPop(ProblemDomain problem, int bestPos) {
        for (int i = 0; i < curSolnPos.size(); i++) {
            int pos = curSolnPos.get(i);
            triggerRestart(problem, pos, bestPos);
            curSolnFitness[i] = problem.getFunctionValue(pos);
        }
    }

    /**
     * Chromosome
     */
    public static HeuristicSequence generateChromosome(int chLn, List<Integer> pool) {
        HeuristicSequence ch = SolutionInitialization.generateRandomHighLevelSoln(chLn, pool);
        if (HFHeuristicParams.IS_SELF_ADAPTIVE) {
            HFHeuristicParams.setChParams(ch);
        }
        return ch;
    }

    public static List<HeuristicSequence> generateSequencePop(int popSize, int chLn, List<Integer> pool) {
        List<HeuristicSequence> pop = new ArrayList<>();
        for (int i = 0; i < popSize; i++) {
            pop.add(generateChromosome(chLn, pool));
        }
        return pop;
    }

    public static double getHeuParamVal(ProblemDomain problem, int llh) {
        if (isUseIM(problem, llh))
            return problem.getIntensityOfMutation();
        else if (isUseDOS(problem, llh))
            return problem.getDepthOfSearch();
        return -1;
    }

    public static boolean isUseIM(ProblemDomain problem, int llh) {
        for (Integer h : problem.getHeuristicsThatUseIntensityOfMutation()) {
            if (h == llh)
                return true;
        }
        return false;
    }

    public static boolean isUseDOS(ProblemDomain problem, int llh) {
        for (Integer h : problem.getHeuristicsThatUseDepthOfSearch()) {
            if (h == llh)
                return true;
        }
        return false;
    }
}
