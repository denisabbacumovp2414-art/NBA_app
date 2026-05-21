package com.example.nba_teamsshou.models;

/**
 * Универсальная точка для диаграмм dashboard: подпись, основное значение и необязательное второе значение.
 */
public class DashboardChartPoint {
    private final String label;
    private final double value;
    private final double secondaryValue;

    public DashboardChartPoint(String label, double value) {
        this(label, value, 0);
    }

    public DashboardChartPoint(String label, double value, double secondaryValue) {
        this.label = label;
        this.value = value;
        this.secondaryValue = secondaryValue;
    }

    public String getLabel() {
        return label;
    }

    public double getValue() {
        return value;
    }

    public double getSecondaryValue() {
        return secondaryValue;
    }
}
