package tn.isim.autocare.ui;

import android.content.Context;

import androidx.core.content.ContextCompat;

import java.text.DateFormat;
import java.util.Date;

import tn.isim.autocare.R;
import tn.isim.autocare.util.InterventionTypes;


final class Labels {

    static final int[] CATEGORY_NAMES = {
            R.string.cat_oil, R.string.cat_repair, R.string.cat_maintenance,
            R.string.cat_diagnostic, R.string.cat_other};
    static final int[] CATEGORY_ICONS = {
            R.drawable.ic_cat_oil, R.drawable.ic_cat_repair, R.drawable.ic_cat_maintenance,
            R.drawable.ic_cat_diagnostic, R.drawable.ic_cat_other};

    private Labels() { }

    static String type(Context context, int type) {
        String[] types = context.getResources().getStringArray(R.array.intervention_types);
        return types[type >= 0 && type < types.length ? type : types.length - 1];
    }

    static int icon(int type) {
        return CATEGORY_ICONS[InterventionTypes.category(type)];
    }

    static String date(long millis) {
        return DateFormat.getDateInstance(DateFormat.MEDIUM).format(new Date(millis));
    }

    static String result(Context context, int result) {
        switch (result) {
            case InterventionTypes.RESULT_WATCH: return context.getString(R.string.result_watch);
            case InterventionTypes.RESULT_CRITICAL: return context.getString(R.string.result_critical);
            default: return context.getString(R.string.result_ok);
        }
    }

    static int resultColor(Context context, int result) {
        switch (result) {
            case InterventionTypes.RESULT_WATCH:
                return ContextCompat.getColor(context, R.color.result_watch);
            case InterventionTypes.RESULT_CRITICAL:
                return ContextCompat.getColor(context, R.color.result_critical);
            default: return ContextCompat.getColor(context, R.color.result_ok);
        }
    }


    static String garage(Context context, String name, String phone) {
        String details = name.isEmpty() ? phone : (phone.isEmpty() ? name : name + " • " + phone);
        return details.isEmpty() ? "" : context.getString(R.string.garage_short, details);
    }

    static int resultIcon(int result) {
        switch (result) {
            case InterventionTypes.RESULT_WATCH: return R.drawable.ic_result_watch;
            case InterventionTypes.RESULT_CRITICAL: return R.drawable.ic_result_critical;
            default: return R.drawable.ic_result_ok;
        }
    }


    static android.graphics.drawable.Drawable resultBadge(Context context, int color) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor((color & 0x00FFFFFF) | 0x1F000000);
        d.setCornerRadius(context.getResources().getDimension(R.dimen.badge_radius));
        d.setStroke(context.getResources().getDimensionPixelSize(R.dimen.stroke), color);
        return d;
    }
}
