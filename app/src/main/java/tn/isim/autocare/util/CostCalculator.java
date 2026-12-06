package tn.isim.autocare.util;

import java.util.List;


public final class CostCalculator {
    private CostCalculator() { }

    public static long total(List<Long> costs) {
        long sum = 0;
        for (long c : costs) sum += c;
        return sum;
    }


    public static long average(List<Long> costs) {
        if (costs.isEmpty()) return 0;
        return Math.round((double) total(costs) / costs.size());
    }


    public static long[] totalsByCategory(List<Integer> types, List<Long> costs) {
        long[] totals = new long[InterventionTypes.CATEGORY_COUNT];
        for (int i = 0; i < types.size() && i < costs.size(); i++) {
            totals[InterventionTypes.category(types.get(i))] += costs.get(i);
        }
        return totals;
    }
}
