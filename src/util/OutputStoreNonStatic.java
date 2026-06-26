package util;

import java.util.ArrayList;
import java.util.List;

import entities.GenRecord;
import entities.HeuAppRecord;

public class OutputStoreNonStatic {
    public List<Integer> searchStages = new ArrayList<>();
    public List<Double> objVals = new ArrayList<>();
    public List<Double> candidateSolns = new ArrayList<>();
    public List<Integer> mxLLH = new ArrayList<>();
    public List<String> tabuHeu = new ArrayList<>();
    public List<Integer> tabuCandSoln = new ArrayList<>();
    public List<Integer> restart = new ArrayList<>();
    public List<Integer> acceptance = new ArrayList<>();
    public List<HeuAppRecord> heuAppRecord = new ArrayList<>();
    public List<GenRecord> genRecord = new ArrayList<>();
    public long elapsedTimeBefTerminate = 0;

    public OutputStoreNonStatic() {
        for (Integer ss : OutputStore.searchStages) {
            searchStages.add(ss);
        }
        for (Double ov : OutputStore.objVals) {
            objVals.add(ov);
        }
        for (Double cs : OutputStore.candidateSolns) {
            candidateSolns.add(cs);
        }
        for (Integer ml : OutputStore.mxLLH) {
            mxLLH.add(ml);
        }
        for (String th : OutputStore.tabuHeu) {
            tabuHeu.add(th);
        }
        for (Integer tcs : OutputStore.tabuCandSoln) {
            tabuCandSoln.add(tcs);
        }
        for (Integer res : OutputStore.restart) {
            restart.add(res);
        }
        for (Integer acc : OutputStore.acceptance) {
            acceptance.add(acc);
        }
        for (HeuAppRecord hrec : OutputStore.heuAppRecord) {
            heuAppRecord.add(hrec.copy());
        }
        for (GenRecord grec : OutputStore.genRecord) {
            genRecord.add(grec.copy());
        }
        elapsedTimeBefTerminate = OutputStore.elapsedTimeBefTerminate;
    }
}
