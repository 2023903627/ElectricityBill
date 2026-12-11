package com.example.electricitybill;
public class BillCalculator {
    public static double totalCharges(int units) {
        double total = Math.min(units, 200) * 0.218;
        if (units > 200) total += Math.min(units - 200, 100) * 0.334;
        if (units > 300) total += Math.min(units - 300, 300) * 0.516;
        if (units > 600) total += (units - 600) * 0.546;
        return total;
    }
    public static double finalCost(double total, int rebatePercent) {
        return total - (total * rebatePercent / 100.0);
    }
}