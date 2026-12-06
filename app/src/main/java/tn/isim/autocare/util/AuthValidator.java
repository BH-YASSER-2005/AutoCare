package tn.isim.autocare.util;

import java.util.Locale;


public final class AuthValidator {
    public static final int MIN_PASSWORD = 8;

    private AuthValidator() { }

    public static String normalizeEmail(String email) {
        return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
    }

    public static boolean isName(String name) {
        return name != null && name.trim().length() >= 2;
    }

    public static boolean isEmail(String email) {
        return normalizeEmail(email).matches("[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}");
    }


    public static boolean isStrongPassword(String password) {
        return password != null && password.length() >= MIN_PASSWORD
                && password.matches(".*\\p{L}.*") && password.matches(".*\\d.*");
    }
}
