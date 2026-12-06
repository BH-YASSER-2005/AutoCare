package tn.isim.autocare;

import android.app.Application;

import tn.isim.autocare.util.Prefs;


public class AutoCareApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        Prefs.applyTheme(new Prefs(this).isDarkTheme());
    }
}
