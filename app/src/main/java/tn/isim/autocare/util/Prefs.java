package tn.isim.autocare.util;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

import tn.isim.autocare.data.repository.AuthRepository;


public class Prefs {
    private static final String FILE = "autocare_prefs";
    private static final String DARK = "dark_theme";
    private static final String SORT = "sort_order";
    private static final String NAME = "user_name";

    private final SharedPreferences prefs;

    private final String user;
    private final String accountName;

    public Prefs(Context context) {
        prefs = context.getSharedPreferences(FILE, Context.MODE_PRIVATE);
        AuthRepository auth = new AuthRepository(context);
        user = auth.currentEmail();
        accountName = auth.currentName();
    }

    public boolean isDarkTheme() { return prefs.getBoolean(DARK, false); }
    public void setDarkTheme(boolean dark) { prefs.edit().putBoolean(DARK, dark).apply(); }

    public int getSort() { return prefs.getInt(SORT + ":" + user, 0); }
    public void setSort(int sort) { prefs.edit().putInt(SORT + ":" + user, sort).apply(); }

    public String getUserName() { return prefs.getString(NAME + ":" + user, accountName); }
    public void setUserName(String name) { prefs.edit().putString(NAME + ":" + user, name).apply(); }

    public static void applyTheme(boolean dark) {
        AppCompatDelegate.setDefaultNightMode(dark
                ? AppCompatDelegate.MODE_NIGHT_YES
                : AppCompatDelegate.MODE_NIGHT_NO);
    }
}
