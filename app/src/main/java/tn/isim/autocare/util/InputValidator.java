package tn.isim.autocare.util;


public final class InputValidator {
    public static final int MAX_MILEAGE = 2_000_000;
    public static final int MIN_YEAR = 1950;

    private InputValidator() { }


    public static int parseInRange(String text, int min, int max) {
        if (text == null) return -1;
        try {
            int value = Integer.parseInt(text.trim());
            return value >= min && value <= max ? value : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static boolean isPhone(String text) {
        return text != null && text.trim().matches("\\+?[0-9 ]{3,20}");
    }
}
