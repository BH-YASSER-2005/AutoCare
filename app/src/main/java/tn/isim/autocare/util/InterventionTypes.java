package tn.isim.autocare.util;


public final class InterventionTypes {
    public static final int OIL = 0;
    public static final int BRAKES = 1;
    public static final int TIRES = 2;
    public static final int BATTERY = 3;
    public static final int SERVICE = 4;
    public static final int REPAIR = 5;
    public static final int DIAGNOSTIC = 6;
    public static final int OTHER = 7;

    public static final int ALL = -1;
    public static final int CAT_OIL = 0;
    public static final int CAT_REPAIR = 1;
    public static final int CAT_MAINTENANCE = 2;
    public static final int CAT_DIAGNOSTIC = 3;
    public static final int CAT_OTHER = 4;
    public static final int CATEGORY_COUNT = 5;

    public static final int RESULT_NONE = 0;
    public static final int RESULT_OK = 1;
    public static final int RESULT_WATCH = 2;
    public static final int RESULT_CRITICAL = 3;

    private InterventionTypes() { }


    public static int category(int type) {
        switch (type) {
            case OIL: return CAT_OIL;
            case BRAKES:
            case TIRES:
            case BATTERY:
            case REPAIR: return CAT_REPAIR;
            case SERVICE: return CAT_MAINTENANCE;
            case DIAGNOSTIC: return CAT_DIAGNOSTIC;
            default: return CAT_OTHER;
        }
    }


    public static boolean matches(int type, int filterCategory) {
        return filterCategory == ALL || category(type) == filterCategory;
    }
}
