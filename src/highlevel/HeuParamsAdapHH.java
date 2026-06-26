package highlevel;

public class HeuParamsAdapHH {
    private static final double minVal = 0.2;
    private static final double maxVal = 1.0;
    public static double depthOfSearch = 0.2;
    public static double mutationIntensity = 0.2;
    
    public static void init() {
        depthOfSearch = 0.2;
        mutationIntensity = 0.2;
    }
    
    public static void updateVals(double candObjFnVal, double curObjFnVal, double bestObjFnVal) {
        boolean isNewBest = candObjFnVal < bestObjFnVal;
        boolean isImprove = candObjFnVal < curObjFnVal;
        boolean isWorse = candObjFnVal > curObjFnVal;
        boolean isEqual = candObjFnVal == curObjFnVal;
        
        if (isNewBest) {
            depthOfSearch += 0.01;
            mutationIntensity += 0.01;
        } else if (isImprove) {
            depthOfSearch += 0.001;
            mutationIntensity += 0.001;
        } else if (isWorse) {
            depthOfSearch -= 0.0005;
            mutationIntensity -= 0.0005;
        } else if (isEqual) {
            depthOfSearch -= 0.0001;
            mutationIntensity -= 0.0001;
        }
        
        if (depthOfSearch < minVal) {
            depthOfSearch = minVal;
        } else if (depthOfSearch > maxVal) {
            depthOfSearch = maxVal;
        }
        if (mutationIntensity < minVal) {
            mutationIntensity = minVal;
        } else if (mutationIntensity > maxVal) {
            mutationIntensity = maxVal;
        }
    }
}
