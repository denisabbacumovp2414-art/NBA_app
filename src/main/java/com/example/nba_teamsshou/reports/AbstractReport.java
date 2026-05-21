package com.example.nba_teamsshou.reports;

import java.util.Arrays;
import java.util.Locale;

/**
 * Базовый класс отчетов: хранит имя/формат файла и общие методы форматирования.
 */
public abstract class AbstractReport implements ExportableReport {
    private final String baseFileName;
    private final ReportFormat format;

    protected AbstractReport(String baseFileName, ReportFormat format) {
        this.baseFileName = baseFileName;
        this.format = format;
    }

    @Override
    public String getFileName() {
        return baseFileName + "." + format.getExtension();
    }

    @Override
    public ReportFormat getFormat() {
        return format;
    }

    // Собирает CSV-строку и экранирует значения с запятыми, кавычками и переносами.
    protected String csvRow(Object... values) {
        return String.join(",", Arrays.stream(values)
                .map(value -> escapeCsv(value == null ? "" : String.valueOf(value)))
                .toList());
    }

    // Единый формат чисел нужен, чтобы CSV не зависел от локали ОС.
    protected String decimal(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    protected String percent(double value) {
        return String.format(Locale.US, "%.1f%%", value * 100);
    }

    private String escapeCsv(String value) {
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
