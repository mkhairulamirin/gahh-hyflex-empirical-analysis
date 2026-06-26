package algorithms_hyperheuristics;

public class EPH_HHParams {
    boolean hasOfflineLearning = true;
    final int METHOD_ONE = 1;
    final int METHOD_TWO = 2;
    final int METHOD_THREE = 3;
    final int METHOD_FOUR = 4;
    final int METHOD_FIVE = 5;
    int SEARCH_METHOD = METHOD_ONE;

    public EPH_HHParams(String id) {
        setTest(id);
    }
    
    public static final String[] testIDs = {
            "original",
            "noofflinelearning",
            "allmethodone",
            "allmethodtwo",
            "allmethodthree",
            "allmethodfour",
            "allmethodfive",
    };

    public void setTest(String id) {
        switch (id) {
            case "original":
                break;
            case "noofflinelearning":
                hasOfflineLearning = false;
                break;
            case "allmethodone":
                SEARCH_METHOD = METHOD_ONE;
                break;
            case "allmethodtwo":
                SEARCH_METHOD = METHOD_TWO;
                break;
            case "allmethodthree":
                SEARCH_METHOD = METHOD_THREE;
                break;
            case "allmethodfour":
                SEARCH_METHOD = METHOD_FOUR;
                break;
            case "allmethodfive":
                SEARCH_METHOD = METHOD_FIVE;
                break;
        }
    }
}
