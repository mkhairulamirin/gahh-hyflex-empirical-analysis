package util;

import java.util.ArrayList;
import java.util.List;

import entities.GenRecord;
import entities.HeuAppRecord;

public class OutputStore {
    public static final int isImprovingBest = 1;
    public static final int isImprovingCur = 2;
    public static final int isEqual = 3;
    public static final int isAccepted = 4;
    public static final int isWorsening = 5;
    public static final int isTabu = 6;
    
    public static List<Integer> searchStages = new ArrayList<>();
    public static List<Double> objVals = new ArrayList<>();
    public static List<Double> candidateSolns = new ArrayList<>();
    public static List<Integer> mxLLH = new ArrayList<>();
    public static List<String> tabuHeu = new ArrayList<>();
    public static List<Integer> tabuCandSoln = new ArrayList<>();
    public static List<Integer> restart = new ArrayList<>();
    public static List<Integer> acceptance = new ArrayList<>();
    public static List<HeuAppRecord> heuAppRecord = new ArrayList<>();
    public static List<GenRecord> genRecord = new ArrayList<>();
    public static long elapsedTimeBefTerminate = 0;
    
    public static void init() {
        searchStages.clear();
        objVals.clear();
        candidateSolns.clear();
        mxLLH.clear();
        tabuHeu.clear();
        tabuCandSoln.clear();
        restart.clear();
        acceptance.clear();
        heuAppRecord.clear();
        genRecord.clear();
        elapsedTimeBefTerminate = 0;
    }
    
    public static void addSearchStage(Integer stage) {
        if (stage == null)
            return;
        searchStages.add(stage);
    }
    
    public static void addObjVal(double curObjFnVal) {
        objVals.add(curObjFnVal);
    }
    
    public static void addCandSoln(double candObjFnVal) {
        candidateSolns.add(candObjFnVal);
    }
    
    public static void addMxLLH(int llh) {
        mxLLH.add(llh);
    }
    
    public static void addRestart(int res) {
        restart.add(res);
    }
    
    public static void addAcceptance(int acc) {
        acceptance.add(acc);
    }
    
    public static void addHeuAppRecord(HeuAppRecord hrec) {
        heuAppRecord.add(hrec);
    }
    
    public static void addGenRecord(GenRecord grec) {
        genRecord.add(grec);
    }
    
    public static void setElapsedTimeBefTerminate(long et) {
        elapsedTimeBefTerminate = et;
    }
}
