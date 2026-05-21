package com.example.nba_teamsshou.reports;

/**
 * Поддерживаемые расширения файлов отчетов.
 */
public enum ReportFormat {
    CSV("csv"),
    TXT("txt");

    private final String extension;

    ReportFormat(String extension) {
        this.extension = extension;
    }

    public String getExtension() {
        return extension;
    }
}
