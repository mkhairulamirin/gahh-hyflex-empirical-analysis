package entities;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;

import util.Constants;

public class LoopOutput {
    private static String bIdentifier;
    private static String rIdentifier;
    private static String testName;

    private static final String printDirectory = "./loop_output/";
    private static String extraPrintDir = "";
    
    public static void setupBatch(String batchIdentifier) {
        bIdentifier = batchIdentifier;
        extraPrintDir = "";
    }
    
    public static void setupRun(String runIdentifier, String name) {
        testName = name;
        rIdentifier = runIdentifier;
        extraPrintDir = "";
    }
    
    public static void setupExtraDir(String dir) {
    	extraPrintDir = dir;
    }
    
    public static String getBatchIdentifier() {
        return bIdentifier;
    }

    public static void print(Object x) {
    	if (!Constants.IS_PRINT_LOOP_OUTPUT)
    		return;
    	
        try {
            String fname = getFName();
            File file = new File(fname);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
            FileWriter fwriter = new FileWriter(file, true);
            PrintWriter pwriter = new PrintWriter(fwriter);
            pwriter.print(x);
            System.out.print(x);
            pwriter.close();
        } catch (Exception e) {
            System.err.println(e);
        }
    }

    public static void println(Object x) {
    	if (!Constants.IS_PRINT_LOOP_OUTPUT)
    		return;
    	
        try {
            String fname = getFName();
            File file = new File(fname);
            if (!file.exists()) {
                file.getParentFile().mkdirs();
                file.createNewFile();
            }
            FileWriter fwriter = new FileWriter(file, true);
            PrintWriter pwriter = new PrintWriter(fwriter);
            pwriter.println(x);
            System.out.println(x);
            pwriter.close();
        } catch (Exception e) {
            System.err.println(e);
        }
    }
    
    private static String getFName() {
        return printDirectory + "/" + bIdentifier + "/"  + extraPrintDir + "/" + testName + " - " + rIdentifier + ".txt";
    }
}
