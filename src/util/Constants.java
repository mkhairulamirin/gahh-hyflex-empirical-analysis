package util;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import entities.Day;
import entities.EquipmentRequirementStatus;
import entities.Equipment;
import entities.OT;
import entities.OtType;
import entities.Status;
import entities.Subspecialty;
import entities.SurgeryGroup;
import entities.UnitResourceRequirementType;
import entities.Week;

public class Constants {
    public final static int EXPLORATION_STAGE = 1;
    public final static int EXPLOITATION_STAGE = 2;
    private static Integer SEARCH_STAGE;
    
    public static final int IMP_COUNT_EX_REW = 1;
    public static final int FITNESS_CHANGE_EX_REW = 2;
    public static final int DELTA_EX_REW = 3;
    public static final int FOUND_BEST_EX_REW = 4;
    public static int EX_REW = IMP_COUNT_EX_REW;
    
    public static final int DELTA_EI_REW = 1;
    public static final int IMP_COUNT_EI_REW = 2;
    public static final int DELTA_TO_BEST_EI_REW = 3;
    public static final int FOUND_BEST_EI_REW = 4;
    public static int EI_REW = DELTA_EI_REW;

    public static int TNMT_SIZE = 2;
    
    public static final int PROFILE_EASY_INSTANCE = 1;
    public static final int PROFILE_HARD_INSTANCE = 2;
    public static int PROFILE_INSTANCE = PROFILE_EASY_INSTANCE;
    
    public static boolean IS_USE_ONLINE_LEARNING = true;
    public static boolean IS_CH_EXPLORE_LLH_ONLY = false;
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-M-d");


    public static double CONFIDENCE_LEVEL = 0.05;

    public static final boolean IS_FAST_DEBUG_ON = false;
    public static boolean IS_PRINT_GEN_RECORD = true;
    public static boolean IS_PRINT_LOOP_OUTPUT = true;

    public static Integer getSearchStage() {
        return SEARCH_STAGE;
    }

    public static void setSearchStage(int stageId) {
        SEARCH_STAGE = stageId;
    }
    
    public static void resetSearchStage() {
        SEARCH_STAGE = null;
    }
    
    public static boolean isUseSearchStage() {
        return SEARCH_STAGE != null;
    }
    
    public static void setTnmtSize(int tnmtSize) {
        TNMT_SIZE = tnmtSize;
    }
    
    public static void setInstanceDiff(int diff) {
        PROFILE_INSTANCE = diff;
    }
    
    public static void setUseOnlineLearning(boolean isLearn) {
       IS_USE_ONLINE_LEARNING = isLearn; 
    }
}
