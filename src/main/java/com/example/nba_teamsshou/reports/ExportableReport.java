package com.example.nba_teamsshou.reports;

/**
 * Общий контракт любого отчета, который можно построить и записать в файл.
 */
public interface ExportableReport {
    String getFileName();

    ReportFormat getFormat();

    String buildContent();
}
