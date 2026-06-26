package util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import algorithmic_components.tabu_mechanism.TabuHeuMechanism;
import algorithmic_components.tabu_mechanism.TabuSolnMechanism;
import entities.AcceptanceRecord;
import entities.ApplicationRecord;
import entities.GenRecord;
import entities.HeuAppRecord;
import entities.HeuristicSequence;
import entities.LoopOutput;
import entities.MutateChRecord;
import entities.MutationRecord;
import entities.TnmtEvalRecord;
import lowlevel.LowLevelHeuristics;

public class GenRecordExFormatPrinter {
    static String batchIdentifier;
    static String runIdentifier;
    static String testName;
    static String extraDir;
    static int heuappcount = 0;
    static int llhrewcount = 0;
    static int paramvalrewcount = 0;
    static int updatedllhrewcount = 0;
    static int mxcount = 0;
    static int mxrewcount = 0;

    public static void print(List<GenRecord> genRecords, String bIdentifier, String rIdentifier, String name,
            String problem, int instance, String test) {
        if (genRecords.isEmpty()) {
            System.err.println("Error! GenRecord is empty.");
            return;
        }
        batchIdentifier = bIdentifier;
        runIdentifier = rIdentifier;
        testName = name;
        extraDir = problem + "/" + instance + "/" + test + "/" + rIdentifier + "/";
        boolean isOldPrintLoopOutput = Constants.IS_PRINT_LOOP_OUTPUT;
        Constants.IS_PRINT_LOOP_OUTPUT = true;
        printSummaryExFormat(genRecords);
        printCurSolnPopExFormat(genRecords);
        printChPopExFormat(genRecords);
        printMutationExFormat(genRecords);
        printMutationRewardsExFormat(genRecords);
        printHeuAppExFormat(genRecords);
        printLlhRewardsExFormat(genRecords);
        printParamValExFormat(genRecords);
        printUpdatedLlhRewardsExFormat(genRecords);
        printTnmtPopEvalExFormat(genRecords);
        printTabuHeuExFormat(genRecords);
        printTabuSolnExFormat(genRecords);
        Constants.IS_PRINT_LOOP_OUTPUT = isOldPrintLoopOutput;
    }

    private static void printSummaryExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (summary) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        printSummaryHeader();
        for (GenRecord rec : genRecords) {
            printSummaryContent(rec);
        }
    }

    private static void printSummaryHeader() {
        String str = "";
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("Stage");
        str = str.concat("\t");
        str = str.concat("Cur obj fn val");
        str = str.concat("\t");
        str = str.concat("Best obj fn val");
        str = str.concat("\t");
        str = str.concat("Cand obj fn val");
        str = str.concat("\t");
        str = str.concat("Acceptance");
        str = str.concat("\t");
        str = str.concat("Restart");
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printSummaryContent(GenRecord rec) {
        String str = "";
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.searchStage));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.curObjFnVal));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.bestObjFnVal));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.candObjFnVal));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.accRecord != null ? rec.accRecord.decision : ""));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.restart));
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printCurSolnPopExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (cursolnpop) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        printCurSolnPopHeader(genRecords.get(0));
        for (GenRecord rec : genRecords) {
            printCurSolnPopContent(rec);
        }
    }

    private static void printCurSolnPopHeader(GenRecord rec) {
        String str = "";
        str = str.concat("Run");
        str = str.concat("\t");
        if (rec.curSolnPop != null) {
            for (int i = 0; i < rec.curSolnPop.length; i++) {
                str = str.concat("Item " + (i + 1));
                str = str.concat("\t");

            }
        }
        LoopOutput.println(str);
    }

    private static void printCurSolnPopContent(GenRecord rec) {
        String str = "";
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        if (rec.curSolnPop != null) {
            for (int i = 0; i < rec.curSolnPop.length; i++) {
                str = str.concat(String.valueOf(rec.curSolnPop[i]));
                str = str.concat("\t");
            }
        }
        LoopOutput.println(str);
    }

    private static void printChPopExFormat(List<GenRecord> genRecords) {
        if (!genRecords.get(0).pop.isEmpty()) {
            LoopOutput.setupBatch(batchIdentifier);
            LoopOutput.setupRun(runIdentifier, "genRecord (chpop) " + testName);
            LoopOutput.setupExtraDir(extraDir);
            printChPopHeader(genRecords.get(0));
            for (GenRecord rec : genRecords) {
                printChPopContent(rec);
            }
        }
    }

    private static void printChPopHeader(GenRecord rec) {
        String str = "";
        str = str.concat("Run");
        str = str.concat("\t");
        for (int i = 0; i < rec.pop.size(); i++) {
            str = str.concat("Chromosome " + (i + 1));
            str = str.concat("\t");
            str = str.concat("Fitness CH " + (i + 1));
            str = str.concat("\t");
        }
        for (int i = 0; i < rec.offspring.mutation.size(); i++) {
            str = str.concat("Offspring " + (i + 1));
            str = str.concat("\t");
            str = str.concat("Fitness offspring " + (i + 1));
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }

    private static void printChPopContent(GenRecord rec) {
        heuappcount++;
        String str = "";
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        for (HeuristicSequence ch : rec.pop) {
            str = str.concat(ch.getHeuristicSequence().toString());
            str = str.concat("\t");
            str = str.concat(String.valueOf(ch.getFitness()));
            str = str.concat("\t");
        }
        for (MutateChRecord mcrec : rec.offspring.mutation) {
            HeuristicSequence offspring = mcrec.mutatedCh;
            str = str.concat(offspring.getHeuristicSequence().toString());
            str = str.concat("\t");
            str = str.concat(String.valueOf(offspring.getFitness()));
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }

    private static void printHeuAppExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (heuapp) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        heuappcount = 0;
        printHeuAppHeader();
        for (GenRecord rec : genRecords) {
            if (!rec.appliedPop.isEmpty()) {
                for (ApplicationRecord apprec : rec.appliedPop) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printHeuAppContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printHeuAppContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.offspring != null) {
                for (ApplicationRecord apprec : rec.offspring.offspring) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printHeuAppContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printHeuAppContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.singlePoint != null) {
                ApplicationRecord ogchapprec = rec.singlePoint.appRecord;
                for (HeuAppRecord heuapprec : ogchapprec.seqRecord) {
                    printHeuAppContent(rec, ogchapprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : ogchapprec.lsRecord) {
                    printHeuAppContent(rec, ogchapprec, heuapprec);
                }
                for (ApplicationRecord mxchapprec : rec.singlePoint.offspringRecord.offspring) {
                    for (HeuAppRecord heuapprec : mxchapprec.seqRecord) {
                        printHeuAppContent(rec, mxchapprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : mxchapprec.lsRecord) {
                        printHeuAppContent(rec, mxchapprec, heuapprec);
                    }
                }
            }
            if (!rec.tnmtEvalRec.isEmpty()) {
                for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                    for (ApplicationRecord apprec : tnmtrec.participants) {
                        for (HeuAppRecord heuapprec : apprec.seqRecord) {
                            printHeuAppContent(rec, apprec, heuapprec);
                        }
                        for (HeuAppRecord heuapprec : apprec.lsRecord) {
                            printHeuAppContent(rec, apprec, heuapprec);
                        }
                    }
                }
            }
        }
    }

    private static void printHeuAppHeader() {
        String str = "";
        str = str.concat("Record");
        str = str.concat("\t");
        str = str.concat("At run");
        str = str.concat("\t");
        str = str.concat("Chromosome");
        str = str.concat("\t");
        str = str.concat("LLH");
        str = str.concat("\t");
        str = str.concat("State LLH");
        str = str.concat("\t");
        str = str.concat("Param val");
        str = str.concat("\t");
        str = str.concat("Obj fn val before");
        str = str.concat("\t");
        str = str.concat("Obj fn val after");
        LoopOutput.println(str);
    }

    private static void printHeuAppContent(GenRecord rec, ApplicationRecord apprec, HeuAppRecord heuapprec) {
        heuappcount++;
        String str = "";
        str = str.concat(String.valueOf(heuappcount));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(apprec.ch.getHeuristicSequence().toString());
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.llh));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.stateLLH));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.param));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.objFnValBefore));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.objFnValAfter));
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printLlhRewardsExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (llhrewards) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        llhrewcount = 0;
        printLlhRewardsHeader();
        for (GenRecord rec : genRecords) {
            if (!rec.appliedPop.isEmpty()) {
                for (ApplicationRecord apprec : rec.appliedPop) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printLlhRewardsContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printLlhRewardsContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.offspring != null) {
                for (ApplicationRecord apprec : rec.offspring.offspring) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printLlhRewardsContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printLlhRewardsContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.singlePoint != null) {
                ApplicationRecord ogchapprec = rec.singlePoint.appRecord;
                for (HeuAppRecord heuapprec : ogchapprec.seqRecord) {
                    printLlhRewardsContent(rec, ogchapprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : ogchapprec.lsRecord) {
                    printLlhRewardsContent(rec, ogchapprec, heuapprec);
                }
                for (ApplicationRecord mxchapprec : rec.singlePoint.offspringRecord.offspring) {
                    for (HeuAppRecord heuapprec : mxchapprec.seqRecord) {
                        printLlhRewardsContent(rec, mxchapprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : mxchapprec.lsRecord) {
                        printLlhRewardsContent(rec, mxchapprec, heuapprec);
                    }
                }
            }
            if (!rec.tnmtEvalRec.isEmpty()) {
                for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                    for (ApplicationRecord apprec : tnmtrec.participants) {
                        for (HeuAppRecord heuapprec : apprec.seqRecord) {
                            printLlhRewardsContent(rec, apprec, heuapprec);
                        }
                        for (HeuAppRecord heuapprec : apprec.lsRecord) {
                            printLlhRewardsContent(rec, apprec, heuapprec);
                        }
                    }
                }
            }
        }
    }

    private static void printLlhRewardsHeader() {
        String str = "";
        str = str.concat("Record");
        str = str.concat("\t");
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("State LLH");
        str = str.concat("\t");
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            str = str.concat("LLH " + llh);
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }

    private static void printLlhRewardsContent(GenRecord rec, ApplicationRecord apprec, HeuAppRecord heuapprec) {
        llhrewcount++;
        String str = "";
        str = str.concat(String.valueOf(llhrewcount));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.stateLLH));
        str = str.concat("\t");
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            str = str.concat(String.valueOf(heuapprec.llhRewards.get(llh)));
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }

    private static void printParamValExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (paramvalrewards) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        paramvalrewcount = 0;
        printParamRewardsHeader();
        for (GenRecord rec : genRecords) {
            if (!rec.appliedPop.isEmpty()) {
                for (ApplicationRecord apprec : rec.appliedPop) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printParamRewardsContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printParamRewardsContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.offspring != null) {
                for (ApplicationRecord apprec : rec.offspring.offspring) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printParamRewardsContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printParamRewardsContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.singlePoint != null) {
                ApplicationRecord ogchapprec = rec.singlePoint.appRecord;
                for (HeuAppRecord heuapprec : ogchapprec.seqRecord) {
                    printParamRewardsContent(rec, ogchapprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : ogchapprec.lsRecord) {
                    printParamRewardsContent(rec, ogchapprec, heuapprec);
                }
                for (ApplicationRecord mxchapprec : rec.singlePoint.offspringRecord.offspring) {
                    for (HeuAppRecord heuapprec : mxchapprec.seqRecord) {
                        printParamRewardsContent(rec, mxchapprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : mxchapprec.lsRecord) {
                        printParamRewardsContent(rec, mxchapprec, heuapprec);
                    }
                }
            }
            if (!rec.tnmtEvalRec.isEmpty()) {
                for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                    for (ApplicationRecord apprec : tnmtrec.participants) {
                        for (HeuAppRecord heuapprec : apprec.seqRecord) {
                            printParamRewardsContent(rec, apprec, heuapprec);
                        }
                        for (HeuAppRecord heuapprec : apprec.lsRecord) {
                            printParamRewardsContent(rec, apprec, heuapprec);
                        }
                    }
                }
            }
        }
    }

    private static void printParamRewardsHeader() {
        String str = "";
        str = str.concat("Record");
        str = str.concat("\t");
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("LLH");
        LoopOutput.println(str);
    }

    private static void printParamRewardsContent(GenRecord rec, ApplicationRecord apprec, HeuAppRecord heuapprec) {
        paramvalrewcount++;
        String str = "";
        str = str.concat(String.valueOf(paramvalrewcount));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.llh));
        str = str.concat("\t");
        for (Map.Entry<Double, Double> entry : heuapprec.paramRewards.entrySet()) {
            str = str.concat(String.valueOf(entry.getKey()));
            str = str.concat("\t");
            str = str.concat(String.valueOf(entry.getValue()));
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }

    private static void printUpdatedLlhRewardsExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (updatedllhrewards) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        updatedllhrewcount = 0;
        boolean isHeaderPrinted = false;
        for (GenRecord rec : genRecords) {
            if (!rec.appliedPop.isEmpty()) {
                for (ApplicationRecord apprec : rec.appliedPop) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        if (!isHeaderPrinted) {
                            printUpdatedLlhRewardsHeader(heuapprec);
                            isHeaderPrinted = true;
                        }
                        printUpdatedLlhRewardsContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printUpdatedLlhRewardsContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.offspring != null) {
                for (ApplicationRecord apprec : rec.offspring.offspring) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        if (!isHeaderPrinted) {
                            printUpdatedLlhRewardsHeader(heuapprec);
                            isHeaderPrinted = true;
                        }
                        printUpdatedLlhRewardsContent(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printUpdatedLlhRewardsContent(rec, apprec, heuapprec);
                    }
                }
            }
            if (rec.singlePoint != null) {
                ApplicationRecord ogchapprec = rec.singlePoint.appRecord;
                for (HeuAppRecord heuapprec : ogchapprec.seqRecord) {
                    if (!isHeaderPrinted) {
                        printUpdatedLlhRewardsHeader(heuapprec);
                        isHeaderPrinted = true;
                    }
                    printUpdatedLlhRewardsContent(rec, ogchapprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : ogchapprec.lsRecord) {
                    printUpdatedLlhRewardsContent(rec, ogchapprec, heuapprec);
                }
                for (ApplicationRecord mxchapprec : rec.singlePoint.offspringRecord.offspring) {
                    for (HeuAppRecord heuapprec : mxchapprec.seqRecord) {
                        printUpdatedLlhRewardsContent(rec, mxchapprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : mxchapprec.lsRecord) {
                        printUpdatedLlhRewardsContent(rec, mxchapprec, heuapprec);
                    }
                }
            }
            if (!rec.tnmtEvalRec.isEmpty()) {
                for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                    for (ApplicationRecord apprec : tnmtrec.participants) {
                        for (HeuAppRecord heuapprec : apprec.seqRecord) {
                            if (!isHeaderPrinted) {
                                printUpdatedLlhRewardsHeader(heuapprec);
                                isHeaderPrinted = true;
                            }
                            printUpdatedLlhRewardsContent(rec, apprec, heuapprec);
                        }
                        for (HeuAppRecord heuapprec : apprec.lsRecord) {
                            printUpdatedLlhRewardsContent(rec, apprec, heuapprec);
                        }
                    }
                }
            }
        }
    }

    private static void printUpdatedLlhRewardsHeader(HeuAppRecord heuapprec) {
        String str = "";
        str = str.concat("Record");
        str = str.concat("\t");
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("State LLH");
        str = str.concat("\t");
        str = str.concat("LLH");
        str = str.concat("\t");
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            str = str.concat("LLH " + llh);
            str = str.concat("\t");
        }
        for (String statName : getStatsNames(heuapprec.updatedLlhRewards)) {
            for (int llh : LowLevelHeuristics.getLlhPool()) {
                str = str.concat("LLH" + llh + " - ");
                str = str.concat(String.valueOf(statName));
                str = str.concat("\t");
            }
        }
        LoopOutput.println(str);
    }

    private static void printUpdatedLlhRewardsContent(GenRecord rec, ApplicationRecord apprec, HeuAppRecord heuapprec) {
        updatedllhrewcount++;
        String str = "";
        str = str.concat(String.valueOf(updatedllhrewcount));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.stateLLH));
        str = str.concat("\t");
        str = str.concat(String.valueOf(heuapprec.llh));
        str = str.concat("\t");
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            str = str.concat(String.valueOf(heuapprec.llhRewards.get(llh)));
            str = str.concat("\t");
        }
        for (String statName : getStatsNames(heuapprec.updatedLlhRewards)) {
            for (int llh : LowLevelHeuristics.getLlhPool()) {
                Map<String, Double> stat = heuapprec.updatedLlhRewards.get(llh);
                if (stat != null) {
                    str = str.concat(String.valueOf(stat.get(statName)));
                    str = str.concat("\t");

                } else {
                    str = str.concat("null");
                    str = str.concat("\t");

                }
            }
        }
        LoopOutput.println(str);
    }

    private static List<String> getStatsNames(Map<Integer, Map<String, Double>> stats) {
        List<String> statNames = new ArrayList<>();
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            Map<String, Double> stat = stats.get(llh);
            if (stat != null) {
                for (Map.Entry<String, Double> entry : stat.entrySet()) {
                    statNames.add(entry.getKey());
                }
                break;
            }
        }
        return statNames;
    }

    private static void printMutationExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (mutation) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        mxcount = 0;
        printMutationHeader();
        for (GenRecord rec : genRecords) {
            if (!rec.pop.isEmpty()) {
                List<MutateChRecord> mcrecs = rec.offspring.mutation;
                for (MutateChRecord mcrec : mcrecs) {
                    List<MutationRecord> mxrecs = mcrec.mutation;
                    for (MutationRecord mxrec : mxrecs) {
                        if (mxrec.isMutated) {
                            printMutationContent(rec, mcrec, mxrec);
                        }
                    }
                }
            }
            if (rec.singlePoint != null) {
                List<MutateChRecord> mcrecs = rec.singlePoint.offspringRecord.mutation;
                for (MutateChRecord mcrec : mcrecs) {
                    List<MutationRecord> mxrecs = mcrec.mutation;
                    for (MutationRecord mxrec : mxrecs) {
                        if (mxrec.isMutated) {
                            printMutationContent(rec, mcrec, mxrec);
                        }
                    }
                }
            }
        }
    }

    private static void printMutationHeader() {
        String str = "";
        str = str.concat("Record");
        str = str.concat("\t");
        str = str.concat("At run");
        str = str.concat("\t");
        str = str.concat("Chromosome");
        str = str.concat("\t");
        str = str.concat("Original LLH");
        str = str.concat("\t");
        str = str.concat("State LLH");
        str = str.concat("\t");
        str = str.concat("Mutated LLH");
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printMutationContent(GenRecord rec, MutateChRecord mcrec, MutationRecord mxrec) {
        mxcount++;
        String str = "";
        str = str.concat(String.valueOf(mxcount));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(mcrec.ogCh.getHeuristicSequence().toString());
        str = str.concat("\t");
        str = str.concat(String.valueOf(mxrec.ogLLH));
        str = str.concat("\t");
        str = str.concat(String.valueOf(mxrec.stateLLH));
        str = str.concat("\t");
        str = str.concat(String.valueOf(mxrec.mutatedLLH));
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printMutationRewardsExFormat(List<GenRecord> genRecords) {
        LoopOutput.setupBatch(batchIdentifier);
        LoopOutput.setupRun(runIdentifier, "genRecord (mxrewards) " + testName);
        LoopOutput.setupExtraDir(extraDir);
        mxrewcount = 0;
        boolean isHeaderPrinted = false;
        for (GenRecord rec : genRecords) {
            if (!rec.pop.isEmpty()) {
                List<MutateChRecord> mcrecs = rec.offspring.mutation;
                for (MutateChRecord mcrec : mcrecs) {
                    List<MutationRecord> mxrecs = mcrec.mutation;
                    for (MutationRecord mxrec : mxrecs) {
                        if (mxrec.isMutated) {
                            if (!isHeaderPrinted) {
                                printMutationRewardsHeader(mxrec);
                                isHeaderPrinted = true;
                            }
                            printMutationRewardsContent(rec, mxrec);
                        }
                    }
                }
            }
            if (rec.singlePoint != null) {
                List<MutateChRecord> mcrecs = rec.singlePoint.offspringRecord.mutation;
                for (MutateChRecord mcrec : mcrecs) {
                    List<MutationRecord> mxrecs = mcrec.mutation;
                    for (MutationRecord mxrec : mxrecs) {
                        if (mxrec.isMutated) {
                            if (!isHeaderPrinted) {
                                printMutationRewardsHeader(mxrec);
                                isHeaderPrinted = true;
                            }
                            printMutationRewardsContent(rec, mxrec);
                        }
                    }
                }
            }
        }
    }

    private static void printMutationRewardsHeader(MutationRecord mxrec) {
        String str = "";
        str = str.concat("Record");
        str = str.concat("\t");
        str = str.concat("At run");
        str = str.concat("\t");
        str = str.concat("State LLH");
        str = str.concat("\t");
        str = str.concat("Selected LLH");
        str = str.concat("\t");
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            str = str.concat("LLH " + llh);
            str = str.concat("\t");
        }
        for (String statName : getStatsNames(mxrec.updatedLlhRewards)) {
            for (int llh : LowLevelHeuristics.getLlhPool()) {
                str = str.concat("LLH" + llh + " - ");
                str = str.concat(String.valueOf(statName));
                str = str.concat("\t");
            }
        }
        LoopOutput.println(str);
    }

    private static void printMutationRewardsContent(GenRecord rec, MutationRecord mxrec) {
        mxrewcount++;
        String str = "";
        str = str.concat(String.valueOf(mxrewcount));
        str = str.concat("\t");
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(String.valueOf(mxrec.stateLLH));
        str = str.concat("\t");
        str = str.concat(String.valueOf(mxrec.mutatedLLH));
        str = str.concat("\t");
        for (int llh : LowLevelHeuristics.getLlhPool()) {
            str = str.concat(String.valueOf(mxrec.llhRewards.get(llh)));
            str = str.concat("\t");
        }
        for (String statName : getStatsNames(mxrec.updatedLlhRewards)) {
            for (int llh : LowLevelHeuristics.getLlhPool()) {
                Map<String, Double> stat = mxrec.updatedLlhRewards.get(llh);
                if (stat != null) {
                    str = str.concat(String.valueOf(stat.get(statName)));
                    str = str.concat("\t");
                } else {
                    str = str.concat("null");
                    str = str.concat("\t");

                }
            }
        }

        LoopOutput.println(str);
    }

    private static void printTnmtPopEvalExFormat(List<GenRecord> genRecords) {
        if (!genRecords.get(0).tnmtEvalRec.isEmpty()) {
            LoopOutput.setupBatch(batchIdentifier);
            LoopOutput.setupRun(runIdentifier, "genRecord (tnmtpopeval) " + testName);
            LoopOutput.setupExtraDir(extraDir);
            printTnmtEvalHeader(genRecords.get(0).tnmtEvalRec.get(0));
            for (GenRecord rec : genRecords) {
                if (!rec.tnmtEvalRec.isEmpty()) {
                    for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                        printTnmtEvalContent(rec, tnmtrec);
                    }
                }
            }
        }
    }

    private static void printTnmtEvalHeader(TnmtEvalRecord tnmtrec) {
        String str = "";
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("Tournament no.");
        str = str.concat("\t");
        for (int i = 0; i < tnmtrec.participants.size(); i++) {
            str = str.concat("Chromosome " + (i + 1));
            str = str.concat("\t");
            str = str.concat("CH" + (i + 1) + " fitness");
            str = str.concat("\t");
        }
        str = str.concat("Cur obj fn val");
        str = str.concat("\t");
        str = str.concat("Tournament winner");
        str = str.concat("\t");
        str = str.concat("Cand obj fn val");
        str = str.concat("\t");
        str = str.concat("Acceptance");
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printTnmtEvalContent(GenRecord rec, TnmtEvalRecord tnmtrec) {
        String str = "";
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        str = str.concat(String.valueOf(tnmtrec.no));
        str = str.concat("\t");
        for (ApplicationRecord participant : tnmtrec.participants) {
            str = str.concat(participant.ch.getHeuristicSequence().toString());
            str = str.concat("\t");
            str = str.concat(String.valueOf(participant.ch.getFitness()));
            str = str.concat("\t");
        }
        str = str.concat(String.valueOf(tnmtrec.curObjFnVal));
        str = str.concat("\t");
        str = str.concat(tnmtrec.winner.getHeuristicSequence().toString());
        str = str.concat("\t");
        str = str.concat(String.valueOf(tnmtrec.winner.getFitness()));
        str = str.concat("\t");
        str = str.concat(String.valueOf(tnmtrec.accRecord.decision));
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printTabuHeuExFormat(List<GenRecord> genRecords) {
        if (TabuHeuMechanism.isEnabled()) {
            LoopOutput.setupBatch(batchIdentifier);
            LoopOutput.setupRun(runIdentifier, "genRecord (tabuheu) " + testName);
            LoopOutput.setupExtraDir(extraDir);
            printTabuHeuHeader();
            for (GenRecord rec : genRecords) {
                if (!rec.tnmtEvalRec.isEmpty()) {
                    for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                        if (tnmtrec.accRecord.tabuHeu != null)
                            printTabuHeuContent(rec, tnmtrec.accRecord);
                    }

                } else if (rec.accRecord != null) {
                    if (rec.accRecord.tabuHeu != null)
                        printTabuHeuContent(rec, rec.accRecord);
                }
            }
        }
    }

    private static void printTabuHeuHeader() {
        String str = "";
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("Heuristics");
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printTabuHeuContent(GenRecord rec, AcceptanceRecord accrec) {
        String str = "";
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        for (int llh : accrec.tabuHeu.tabuHeuList) {
            str = str.concat(String.valueOf(llh));
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }

    private static void printTabuSolnExFormat(List<GenRecord> genRecords) {
        if (TabuSolnMechanism.isEnabled()) {
            LoopOutput.setupBatch(batchIdentifier);
            LoopOutput.setupRun(runIdentifier, "genRecord (tabusoln) " + testName);
            LoopOutput.setupExtraDir(extraDir);
            printTabuSolnHeader();
            for (GenRecord rec : genRecords) {
                if (!rec.tnmtEvalRec.isEmpty()) {
                    for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                        if (tnmtrec.accRecord.tabuSoln != null)
                            printTabuSolnContent(rec, tnmtrec.accRecord);
                    }

                } else if (rec.accRecord != null) {
                    if (rec.accRecord.tabuSoln != null)
                        printTabuSolnContent(rec, rec.accRecord);
                }
            }
        }
    }

    private static void printTabuSolnHeader() {
        String str = "";
        str = str.concat("Run");
        str = str.concat("\t");
        str = str.concat("Solutions");
        str = str.concat("\t");
        LoopOutput.println(str);
    }

    private static void printTabuSolnContent(GenRecord rec, AcceptanceRecord accrec) {
        String str = "";
        str = str.concat(String.valueOf(rec.run));
        str = str.concat("\t");
        for (double fitness : accrec.tabuSoln.tabuSolnList) {
            str = str.concat(String.valueOf(fitness));
            str = str.concat("\t");
        }
        LoopOutput.println(str);
    }
}
