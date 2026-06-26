package util;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Random;

public class AppUtil {
    public static String getDateIdentifier() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyyMMdd_HHmmss");
        Date date = new Date(System.currentTimeMillis());
        return formatter.format(date);
    }

    public static int getRandomNumber(int min, int max, long seed) {
        return (int) ((new Random(seed).nextDouble() * (max - min)) + min);
    }

    public static int getRandomNumber(int min, int max) {
        return (int) ((new Random().nextDouble() * (max - min)) + min);
    }

    public static double[] getSelectProb(double[] vals) {
        double sumVal = 0;
        for (int i = 0; i < vals.length; i++) {
            sumVal += vals[i];
        }

        double[] selectProb = new double[vals.length];
        for (int i = 0; i < vals.length; i++) {
            selectProb[i] = vals[i] / sumVal;
        }

        return selectProb;
    }
}
