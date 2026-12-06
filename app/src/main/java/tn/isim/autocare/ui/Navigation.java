package tn.isim.autocare.ui;

import android.app.Activity;
import android.content.Intent;


final class Navigation {
    private Navigation() { }

    static void startFresh(Activity from, Class<? extends Activity> target) {
        from.startActivity(new Intent(from, target)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        from.finish();
    }
}
