package util;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.apache.poi.xssf.usermodel.XSSFRow;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import entities.AcceptanceRecord;
import entities.ApplicationRecord;
import entities.GenRecord;
import entities.HeuAppRecord;
import entities.HeuristicSequence;
import entities.MutateChRecord;
import entities.MutationRecord;
import entities.TnmtEvalRecord;
import lowlevel.LowLevelHeuristics;

public class GenRecordExcelPrinter {
    private static final String PATH = "./genrecord/excel/";
    private static final String OUTPUT_PATH = "./genrecord/excel/output/";
    static String batchIdentifier;
    static String runIdentifier;
    static String testName;
    static String filePath;
    static int mxcount;
    static int mxrewcount;
    static int appcount;
    static int paramvalcount;

    public static void printExcel(List<GenRecord> genRecords, String bIdentifier, String rIdentifier, String name) {
        batchIdentifier = bIdentifier;
        runIdentifier = rIdentifier;
        testName = name;
        try {
            filePath = PATH + batchIdentifier + "/" + runIdentifier + "/";
            new File(filePath).mkdirs();
        } catch (Exception e) {
            e.printStackTrace();
        }
        mxcount = 0;
        mxrewcount = 0;
        appcount = 0;
        paramvalcount = 0;
        for (GenRecord rec : genRecords) {
            printSummary(rec);
            printCurSolnPop(rec);
            if (!rec.pop.isEmpty()) {
            	printChPop(rec);
            }
            printMutation(rec);
            printMutationRewards(rec);
            printApplication(rec);
            printTnmtPopEval(rec);
            printTabu(rec);
        }
    }

    private static void printSummary(GenRecord rec) {
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (summary)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, rec.searchStage);
                cellId++;
                printCell(row, cellId, rec.curObjFnVal);
                cellId++;
                printCell(row, cellId, rec.bestObjFnVal);
                cellId++;
                printCell(row, cellId, rec.candObjFnVal);
                cellId++;
                printCell(row, cellId, rec.accRecord != null ? rec.accRecord.decision : "");
                cellId++;
                printCell(row, cellId, rec.restart);
                cellId++;

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Run");
                cellId++;
                printCell(row, cellId, "Stage");
                cellId++;
                printCell(row, cellId, "Cur obj fn val");
                cellId++;
                printCell(row, cellId, "Best obj fn val");
                cellId++;
                printCell(row, cellId, "Cand obj fn val");
                cellId++;
                printCell(row, cellId, "Acceptance");
                cellId++;
                printCell(row, cellId, "Restart");
                cellId++;

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, rec.searchStage);
                cellId++;
                printCell(row, cellId, rec.curObjFnVal);
                cellId++;
                printCell(row, cellId, rec.bestObjFnVal);
                cellId++;
                printCell(row, cellId, rec.candObjFnVal);
                cellId++;
                printCell(row, cellId, rec.accRecord != null ? rec.accRecord.decision : "");
                cellId++;
                printCell(row, cellId, rec.restart);
                cellId++;

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printCurSolnPop(GenRecord rec) {
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (cursolnpop)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (int i = 0; i < rec.curSolnPop.length; i++) {
                    printCell(row, cellId, rec.curSolnPop[i]);
                    cellId++;
                }

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Run");
                cellId++;
                for (int i = 0; i < rec.curSolnPop.length; i++) {
                    printCell(row, cellId, "Item " + (i + 1));
                    cellId++;
                }

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (int i = 0; i < rec.curSolnPop.length; i++) {
                    printCell(row, cellId, rec.curSolnPop[i]);
                    cellId++;
                }

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printChPop(GenRecord rec) {
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (chpop)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (HeuristicSequence ch : rec.pop) {
                    printCell(row, cellId, ch.getHeuristicSequence().toString());
                    cellId++;
                    printCell(row, cellId, ch.getFitness());
                    cellId++;
                }
                for (MutateChRecord mcrec : rec.offspring.mutation) {
                    HeuristicSequence offspring = mcrec.mutatedCh;
                    printCell(row, cellId, offspring.getHeuristicSequence().toString());
                    cellId++;
                    printCell(row, cellId, offspring.getFitness());
                    cellId++;
                }

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Run");
                cellId++;
                for (int i = 0; i < rec.pop.size(); i++) {
                    printCell(row, cellId, "Chromosome " + (i + 1));
                    cellId++;
                    printCell(row, cellId, "Fitness CH " + (i + 1));
                    cellId++;
                }
                for (int i = 0; i < rec.offspring.mutation.size(); i++) {
                    printCell(row, cellId, "Offspring " + (i + 1));
                    cellId++;
                    printCell(row, cellId, "Fitness offspring " + (i + 1));
                    cellId++;
                }

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (HeuristicSequence ch : rec.pop) {
                    printCell(row, cellId, ch.getHeuristicSequence().toString());
                    cellId++;
                    printCell(row, cellId, ch.getFitness());
                    cellId++;
                }
                for (MutateChRecord mcrec : rec.offspring.mutation) {
                    HeuristicSequence offspring = mcrec.mutatedCh;
                    printCell(row, cellId, offspring.getHeuristicSequence().toString());
                    cellId++;
                    printCell(row, cellId, offspring.getFitness());
                    cellId++;
                }

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printMutation(GenRecord rec) {
    	List<MutateChRecord> mcrecs = new ArrayList<>();
    	if (!rec.pop.isEmpty()) {
    		mcrecs.addAll(rec.offspring.mutation);
    	}
    	if (rec.singlePoint != null) {
    		mcrecs.addAll(rec.singlePoint.offspringRecord.mutation);
    	}
        for (MutateChRecord mcrec : mcrecs) {
            List<MutationRecord> mxrecs = mcrec.mutation;
            for (MutationRecord mxrec : mxrecs) {
                if (mxrec.isMutated) {
                    mxcount++;
                    try {
                        String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (mutation)" + ".xlsx";
                        File sumFile = new File(sumRunFilepath);

                        if (sumFile.exists() && !sumFile.isDirectory()) {
                            FileInputStream inputStream = new FileInputStream(sumFile);
                            Workbook workbook = WorkbookFactory.create(inputStream);
                            Sheet sheet = workbook.getSheetAt(0);
                            int rowCount = sheet.getLastRowNum();
                            Row row = sheet.createRow(++rowCount);

                            int cellId = 0;

                            printCell(row, cellId, mxcount);
                            cellId++;
                            printCell(row, cellId, rec.run);
                            cellId++;
                            printCell(row, cellId, mcrec.ogCh.getHeuristicSequence().toString());
                            cellId++;
                            printCell(row, cellId, mxrec.ogLLH);
                            cellId++;
                            printCell(row, cellId, mxrec.stateLLH);
                            cellId++;
                            printCell(row, cellId, mxrec.mutatedLLH);
                            cellId++;

                            inputStream.close();

                            FileOutputStream os = new FileOutputStream(sumFile);
                            workbook.write(os);
                            workbook.close();
                            os.close();
                        } else {
                            XSSFWorkbook wb = new XSSFWorkbook();
                            XSSFSheet sh = wb.createSheet(testName);
                            XSSFRow row;

                            int rowId = 0;
                            int cellId = 0;
                            row = sh.createRow(rowId++);

                            printCell(row, cellId, "Record");
                            cellId++;
                            printCell(row, cellId, "At run");
                            cellId++;
                            printCell(row, cellId, "Chromosome");
                            cellId++;
                            printCell(row, cellId, "Original LLH");
                            cellId++;
                            printCell(row, cellId, "State LLH");
                            cellId++;
                            printCell(row, cellId, "Mutated LLH");
                            cellId++;

                            row = sh.createRow(rowId++);
                            cellId = 0;

                            printCell(row, cellId, mxcount);
                            cellId++;
                            printCell(row, cellId, rec.run);
                            cellId++;
                            printCell(row, cellId, mcrec.ogCh.getHeuristicSequence().toString());
                            cellId++;
                            printCell(row, cellId, mxrec.ogLLH);
                            cellId++;
                            printCell(row, cellId, mxrec.stateLLH);
                            cellId++;
                            printCell(row, cellId, mxrec.mutatedLLH);
                            cellId++;

                            FileOutputStream out = new FileOutputStream(sumFile);
                            wb.write(out);
                            wb.close();
                            out.close();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private static void printMutationRewards(GenRecord rec) {
    	List<MutateChRecord> mcrecs = new ArrayList<>();
    	if (!rec.pop.isEmpty()) {
    		mcrecs.addAll(rec.offspring.mutation);
    	}
    	if (rec.singlePoint != null) {
    		mcrecs.addAll(rec.singlePoint.offspringRecord.mutation);
    	}
        for (MutateChRecord mcrec : mcrecs) {
            List<MutationRecord> mxrecs = mcrec.mutation;
            for (MutationRecord mxrec : mxrecs) {
                if (mxrec.isMutated) {
                    mxrewcount++;
                    try {
                        String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (mxrewards)" + ".xlsx";
                        File sumFile = new File(sumRunFilepath);

                        if (sumFile.exists() && !sumFile.isDirectory()) {
                            FileInputStream inputStream = new FileInputStream(sumFile);
                            Workbook workbook = WorkbookFactory.create(inputStream);
                            Sheet sheet = workbook.getSheetAt(0);
                            int rowCount = sheet.getLastRowNum();
                            Row row = sheet.createRow(++rowCount);

                            int cellId = 0;

                            printCell(row, cellId, mxrewcount);
                            cellId++;
                            printCell(row, cellId, mxrec.stateLLH);
                            cellId++;
                            for (int llh : LowLevelHeuristics.getLlhPool()) {
                                printCell(row, cellId, mxrec.llhRewards.get(llh));
                                cellId++;
                            }

                            inputStream.close();

                            FileOutputStream os = new FileOutputStream(sumFile);
                            workbook.write(os);
                            workbook.close();
                            os.close();
                        } else {
                            XSSFWorkbook wb = new XSSFWorkbook();
                            XSSFSheet sh = wb.createSheet(testName);
                            XSSFRow row;

                            int rowId = 0;
                            int cellId = 0;
                            row = sh.createRow(rowId++);

                            printCell(row, cellId, "Record");
                            cellId++;
                            printCell(row, cellId, "State LLH");
                            cellId++;
                            for (int llh : LowLevelHeuristics.getLlhPool()) {
                                printCell(row, cellId, "LLH " + llh);
                                cellId++;
                            }

                            row = sh.createRow(rowId++);
                            cellId = 0;

                            printCell(row, cellId, mxrewcount);
                            cellId++;
                            printCell(row, cellId, mxrec.stateLLH);
                            cellId++;
                            for (int llh : LowLevelHeuristics.getLlhPool()) {
                                printCell(row, cellId, mxrec.llhRewards.get(llh));
                                cellId++;
                            }

                            FileOutputStream out = new FileOutputStream(sumFile);
                            wb.write(out);
                            wb.close();
                            out.close();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }
    }

    private static void printApplication(GenRecord rec) {
        if (!rec.appliedPop.isEmpty()) {
            for (ApplicationRecord apprec : rec.appliedPop) {
                for (HeuAppRecord heuapprec : apprec.seqRecord) {
                    printHeuApp(rec, apprec, heuapprec);
                    printParamValRewards(rec, apprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : apprec.lsRecord) {
                    printHeuApp(rec, apprec, heuapprec);
                    printParamValRewards(rec, apprec, heuapprec);
                }
            }
        }
        if (rec.offspring != null) {
        	for (ApplicationRecord apprec : rec.offspring.offspring) {
                for (HeuAppRecord heuapprec : apprec.seqRecord) {
                    printHeuApp(rec, apprec, heuapprec);
                    printParamValRewards(rec, apprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : apprec.lsRecord) {
                    printHeuApp(rec, apprec, heuapprec);
                    printParamValRewards(rec, apprec, heuapprec);
                }
            }
        }
        if (rec.singlePoint != null) {
        	ApplicationRecord ogchapprec = rec.singlePoint.appRecord;
        	for (HeuAppRecord heuapprec : ogchapprec.seqRecord) {
                printHeuApp(rec, ogchapprec, heuapprec);
                printParamValRewards(rec, ogchapprec, heuapprec);
            }
            for (HeuAppRecord heuapprec : ogchapprec.lsRecord) {
                printHeuApp(rec, ogchapprec, heuapprec);
                printParamValRewards(rec, ogchapprec, heuapprec);
            }
            for (ApplicationRecord mxchapprec : rec.singlePoint.offspringRecord.offspring) {
            	for (HeuAppRecord heuapprec : mxchapprec.seqRecord) {
                    printHeuApp(rec, mxchapprec, heuapprec);
                    printParamValRewards(rec, mxchapprec, heuapprec);
                }
                for (HeuAppRecord heuapprec : mxchapprec.lsRecord) {
                    printHeuApp(rec, mxchapprec, heuapprec);
                    printParamValRewards(rec, mxchapprec, heuapprec);
                }
            }
        }
        if (!rec.tnmtEvalRec.isEmpty()) {
            for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                for (ApplicationRecord apprec : tnmtrec.participants) {
                    for (HeuAppRecord heuapprec : apprec.seqRecord) {
                        printHeuApp(rec, apprec, heuapprec);
                        printParamValRewards(rec, apprec, heuapprec);
                    }
                    for (HeuAppRecord heuapprec : apprec.lsRecord) {
                        printHeuApp(rec, apprec, heuapprec);
                        printParamValRewards(rec, apprec, heuapprec);
                    }
                }
            }
        }
    }

    private static void printHeuApp(GenRecord rec, ApplicationRecord apprec, HeuAppRecord heuapprec) {
        appcount++;
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (application)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, appcount);
                cellId++;
                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, apprec.ch.getHeuristicSequence().toString());
                cellId++;
                printCell(row, cellId, heuapprec.llh);
                cellId++;
                printCell(row, cellId, heuapprec.stateLLH);
                cellId++;
                printCell(row, cellId, heuapprec.param);
                cellId++;
                printCell(row, cellId, heuapprec.objFnValBefore);
                cellId++;
                printCell(row, cellId, heuapprec.objFnValAfter);
                cellId++;

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Record");
                cellId++;
                printCell(row, cellId, "At run");
                cellId++;
                printCell(row, cellId, "Chromosome");
                cellId++;
                printCell(row, cellId, "LLH");
                cellId++;
                printCell(row, cellId, "State LLH");
                cellId++;
                printCell(row, cellId, "Param val");
                cellId++;
                printCell(row, cellId, "Obj fn val before");
                cellId++;
                printCell(row, cellId, "Obj fn val after");
                cellId++;

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, appcount);
                cellId++;
                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, apprec.ch.getHeuristicSequence().toString());
                cellId++;
                printCell(row, cellId, heuapprec.llh);
                cellId++;
                printCell(row, cellId, heuapprec.stateLLH);
                cellId++;
                printCell(row, cellId, heuapprec.param);
                cellId++;
                printCell(row, cellId, heuapprec.objFnValBefore);
                cellId++;
                printCell(row, cellId, heuapprec.objFnValAfter);
                cellId++;

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printParamValRewards(GenRecord rec, ApplicationRecord apprec, HeuAppRecord heuapprec) {
        paramvalcount++;
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (paramvalrewards)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, paramvalcount);
                cellId++;
                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, heuapprec.llh);
                cellId++;
                for (Map.Entry<Double, Double> entry : heuapprec.paramRewards.entrySet()) {
                    printCell(row, cellId, entry.getKey());
                    cellId++;
                    printCell(row, cellId, entry.getValue());
                    cellId++;
                }

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Record");
                cellId++;
                printCell(row, cellId, "At run");
                cellId++;
                printCell(row, cellId, "LLH");
                cellId++;
                for (int i = 0; i < heuapprec.paramRewards.size(); i++) {
                    printCell(row, cellId, "Param val");
                    cellId++;
                    printCell(row, cellId, "Reward");
                    cellId++;

                }

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, paramvalcount);
                cellId++;
                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, heuapprec.llh);
                cellId++;
                for (Map.Entry<Double, Double> entry : heuapprec.paramRewards.entrySet()) {
                    printCell(row, cellId, entry.getKey());
                    cellId++;
                    printCell(row, cellId, entry.getValue());
                    cellId++;
                }

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printTnmtPopEval(GenRecord rec) {
        if (!rec.tnmtEvalRec.isEmpty()) {
            for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                printTnmt(rec, tnmtrec);
            }
        }
    }

    private static void printTnmt(GenRecord rec, TnmtEvalRecord tnmtrec) {
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (tnmtpopeval)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, tnmtrec.no);
                cellId++;
                for (ApplicationRecord participant : tnmtrec.participants) {
                    printCell(row, cellId, participant.ch.getHeuristicSequence().toString());
                    cellId++;
                    printCell(row, cellId, participant.ch.getFitness());
                    cellId++;
                }
                printCell(row, cellId, tnmtrec.curObjFnVal);
                cellId++;
                printCell(row, cellId, tnmtrec.winner.getHeuristicSequence().toString());
                cellId++;
                printCell(row, cellId, tnmtrec.winner.getFitness());
                cellId++;
                printCell(row, cellId, tnmtrec.accRecord.decision);
                cellId++;

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Run");
                cellId++;
                printCell(row, cellId, "Tournament no.");
                cellId++;
                for (int i = 0; i < tnmtrec.participants.size(); i++) {
                    printCell(row, cellId, "Chromosome " + (i + 1));
                    cellId++;
                    printCell(row, cellId, "CH" + (i + 1) + " fitness");
                    cellId++;
                }
                printCell(row, cellId, "Cur obj fn val");
                cellId++;
                printCell(row, cellId, "Tournament winner");
                cellId++;
                printCell(row, cellId, "Cand obj fn val");
                cellId++;
                printCell(row, cellId, "Acceptance");
                cellId++;

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                printCell(row, cellId, tnmtrec.no);
                cellId++;
                for (ApplicationRecord participant : tnmtrec.participants) {
                    printCell(row, cellId, participant.ch.getHeuristicSequence().toString());
                    cellId++;
                    printCell(row, cellId, participant.ch.getFitness());
                    cellId++;
                }
                printCell(row, cellId, tnmtrec.curObjFnVal);
                cellId++;
                printCell(row, cellId, tnmtrec.winner.getHeuristicSequence().toString());
                cellId++;
                printCell(row, cellId, tnmtrec.winner.getFitness());
                cellId++;
                printCell(row, cellId, tnmtrec.accRecord.decision);
                cellId++;

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printTabu(GenRecord rec) {
        if (!rec.tnmtEvalRec.isEmpty()) {
            for (TnmtEvalRecord tnmtrec : rec.tnmtEvalRec) {
                if (tnmtrec.accRecord.tabuHeu != null)
                    printTabuHeu(rec, tnmtrec.accRecord);
                if (tnmtrec.accRecord.tabuSoln != null)
                    printTabuSoln(rec, tnmtrec.accRecord);
            }
            
        } else if (rec.accRecord != null) {
            if (rec.accRecord.tabuHeu != null)
                printTabuHeu(rec, rec.accRecord);
            if (rec.accRecord.tabuSoln != null)
                printTabuSoln(rec, rec.accRecord);
        }
    }
    
    private static void printTabuHeu(GenRecord rec, AcceptanceRecord accrec) {
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (tabuheu)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (int llh : accrec.tabuHeu.tabuHeuList) {
                    printCell(row, cellId, llh);
                    cellId++;
                }

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Run");
                cellId++;
                for (int i = 0; i < accrec.tabuHeu.tabuHeuList.size(); i++) {
                    printCell(row, cellId, "Item " + (i + 1));
                    cellId++;
                }

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (int llh : accrec.tabuHeu.tabuHeuList) {
                    printCell(row, cellId, llh);
                    cellId++;
                }

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    private static void printTabuSoln(GenRecord rec, AcceptanceRecord accrec) {
        try {
            String sumRunFilepath = filePath + testName + " - " + runIdentifier + " (tabusoln)" + ".xlsx";
            File sumFile = new File(sumRunFilepath);

            if (sumFile.exists() && !sumFile.isDirectory()) {
                FileInputStream inputStream = new FileInputStream(sumFile);
                Workbook workbook = WorkbookFactory.create(inputStream);
                Sheet sheet = workbook.getSheetAt(0);
                int rowCount = sheet.getLastRowNum();
                Row row = sheet.createRow(++rowCount);

                int cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (double fitness : accrec.tabuSoln.tabuSolnList) {
                    printCell(row, cellId, fitness);
                    cellId++;
                }

                inputStream.close();

                FileOutputStream os = new FileOutputStream(sumFile);
                workbook.write(os);
                workbook.close();
                os.close();
            } else {
                XSSFWorkbook wb = new XSSFWorkbook();
                XSSFSheet sh = wb.createSheet(testName);
                XSSFRow row;

                int rowId = 0;
                int cellId = 0;
                row = sh.createRow(rowId++);

                printCell(row, cellId, "Run");
                cellId++;
                for (int i = 0; i < accrec.tabuSoln.tabuSolnList.size(); i++) {
                    printCell(row, cellId, "Solution " + (i + 1));
                    cellId++;
                }

                row = sh.createRow(rowId++);
                cellId = 0;

                printCell(row, cellId, rec.run);
                cellId++;
                for (double fitness : accrec.tabuSoln.tabuSolnList) {
                    printCell(row, cellId, fitness);
                    cellId++;
                }

                FileOutputStream out = new FileOutputStream(sumFile);
                wb.write(out);
                wb.close();
                out.close();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void printCell(Row row, int cellId, Object content) {
        Cell identifierCell = row.createCell(cellId++);
        if (content instanceof String)
            identifierCell.setCellValue(content.toString());
        else if (content instanceof Integer)
            identifierCell.setCellValue((int) content);
        else if (content instanceof Double)
            identifierCell.setCellValue((double) content);
        else if (content instanceof Boolean)
            identifierCell.setCellValue((boolean) content);
    }
}
