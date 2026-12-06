package tn.isim.autocare.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Locale;


public final class Money {
    private static final BigDecimal MAX = new BigDecimal("1000000");

    private Money() { }


    public static long parse(String text) {
        if (text == null) return -1;
        String s = text.trim().replace(',', '.');
        if (!s.matches("\\d{1,7}(\\.\\d{0,3})?")) return -1;
        BigDecimal value = new BigDecimal(s);
        if (value.compareTo(MAX) > 0) return -1;
        return value.movePointRight(3).setScale(0, RoundingMode.HALF_UP).longValue();
    }


    public static String toInput(long millimes) {
        return BigDecimal.valueOf(millimes, 3).toPlainString();
    }


    public static String format(long millimes) {
        return String.format(Locale.getDefault(), "%,.3f", millimes / 1000.0);
    }
}
