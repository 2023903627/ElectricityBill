package com.example.electricitybill;

import java.util.Locale;

public class Bill {
    long id;
    int monthNo;      // 1 = January
    String month;
    int units;
    int rebate;
    double total;
    double finalCost;

    @Override
    public String toString() {
        return String.format(Locale.US, "%s  -  RM %.2f", month, finalCost);
    }
}