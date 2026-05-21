package com.example.nba_teamsshou.reports;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Сервис записи готового отчета в папку экспорта.
 */
public class ReportExportService {
    private final Path exportDirectory;

    public ReportExportService(Path exportDirectory) {
        this.exportDirectory = exportDirectory;
    }

    // Создает папку при необходимости и записывает отчет в UTF-8.
    public Path export(ExportableReport report) throws IOException {
        Files.createDirectories(exportDirectory);
        Path outputPath = exportDirectory.resolve(report.getFileName());
        Files.writeString(outputPath, report.buildContent(), StandardCharsets.UTF_8);
        return outputPath.toAbsolutePath();
    }
}
