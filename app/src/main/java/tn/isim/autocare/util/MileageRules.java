package tn.isim.autocare.util;

import java.util.List;

import tn.isim.autocare.data.entity.Intervention;


public final class MileageRules {
    public static final int OK = 0;
    public static final int TOO_LOW = 1;
    public static final int TOO_HIGH = 2;

    private MileageRules() { }


    public static final class Check {
        public final int status;
        public final int bound;

        Check(int status, int bound) {
            this.status = status;
            this.bound = bound;
        }
    }

    /** {@code excludeId} is the intervention being edited (0 for a new one). */
    public static Check checkIntervention(List<Intervention> all, long excludeId,
                                          long dateMillis, int mileage) {
        int min = 0;
        int max = Integer.MAX_VALUE;
        if (all != null) {
            for (Intervention o : all) {
                if (o.id == excludeId) continue;
                if (o.dateMillis <= dateMillis) min = Math.max(min, o.mileage);
                else max = Math.min(max, o.mileage);
            }
        }
        if (mileage < min) return new Check(TOO_LOW, min);
        if (mileage > max) return new Check(TOO_HIGH, max);
        return new Check(OK, 0);
    }

    /** Highest mileage recorded by the interventions (a vehicle cannot show less). */
    public static int highest(List<Intervention> all) {
        int max = 0;
        if (all != null) for (Intervention o : all) max = Math.max(max, o.mileage);
        return max;
    }
}
