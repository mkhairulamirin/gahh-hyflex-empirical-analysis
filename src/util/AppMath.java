package util;

import java.util.List;

public class AppMath {
	public static int getRandomNumber(int min, int max) {
	    return (int) ((Math.random() * (max - min)) + min);
	}
	
	public static int getMaxInt(List<Integer> list) {
	    int max = Integer.MIN_VALUE;
	    for (Integer i : list) {
	        if (i > max)
	            max = i;
	    }
	    return max;
	}
    
    public static double getMaxDouble(List<Double> list) {
        double max = Double.MIN_VALUE;
        for (Double d : list) {
            if (d > max)
                max = d;
        }
        return max;
    }
    
    public static double getAverage(List list) {
        double sum = 0;
        
        for (int i = 0; i < list.size(); i++) {
            sum += (double) list.get(i);
        }
        
        return sum / (double) list.size();
    }
}
