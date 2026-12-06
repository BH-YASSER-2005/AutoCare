package tn.isim.autocare.util;

import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.Toast;

import tn.isim.autocare.R;


public final class IntentHelper {
    private IntentHelper() { }


    public static void dial(Context context, String phone) {
        if (!InputValidator.isPhone(phone)) {
            Toast.makeText(context, R.string.error_no_phone, Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone.trim(), null));
        start(context, intent);
    }

    public static void share(Context context, String subject, String text) {
        Intent send = new Intent(Intent.ACTION_SEND)
                .setType("text/plain")
                .putExtra(Intent.EXTRA_SUBJECT, subject)
                .putExtra(Intent.EXTRA_TEXT, text);
        start(context, Intent.createChooser(send, context.getString(R.string.share)));
    }

    private static void start(Context context, Intent intent) {
        try {
            context.startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(context, R.string.error_no_app, Toast.LENGTH_LONG).show();
        }
    }
}
