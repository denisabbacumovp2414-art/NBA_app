package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.DashboardDB;
import com.example.nba_teamsshou.models.DashboardChartPoint;
import com.example.nba_teamsshou.models.DashboardStats;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;

import java.util.List;
import java.util.Locale;

/**
 * Контроллер аналитической панели: выводит ключевые метрики и строит диаграммы по данным лиги.
 */
public class DashboardController {
    // Виджеты верхних метрик и диаграмм из Dashboard-view.fxml.
    @FXML
    private Label teamsMetricLabel;
    @FXML
    private Label playersMetricLabel;
    @FXML
    private Label gamesMetricLabel;
    @FXML
    private Label pointsMetricLabel;
    @FXML
    private Label finishedMetricLabel;
    @FXML
    private Label averagePointsMetricLabel;
    @FXML
    private Label topTeamLabel;
    @FXML
    private Label topPlayerLabel;
    @FXML
    private Label nextGameLabel;
    @FXML
    private PieChart gameStatusChart;
    @FXML
    private PieChart playerPositionChart;
    @FXML
    private BarChart<String, Number> teamRecordChart;
    @FXML
    private BarChart<String, Number> topScorersChart;
    @FXML
    private BarChart<String, Number> teamPointBalanceChart;
    @FXML
    private LineChart<String, Number> gameTotalsChart;

    // Единственный источник агрегированных данных для этого экрана.
    private final DashboardDB dashboardDB = new DashboardDB();

    @FXML
    private void initialize() {
        configureCharts();
        loadDashboard();
    }

    // Общая настройка осей, легенд и поведения диаграмм перед загрузкой данных.
    private void configureCharts() {
        configureCategoryChart(teamRecordChart, "Команды", "Игры");
        configureCategoryChart(topScorersChart, "Игроки", "Очки");
        configureCategoryChart(teamPointBalanceChart, "Команды", "Очки за матч");
        configureCategoryChart(gameTotalsChart, "Матчи", "Очки");
        topScorersChart.setLegendVisible(false);
        gameStatusChart.setLegendVisible(false);
        playerPositionChart.setLegendVisible(false);
    }

    // Загружает все числовые показатели и наборы точек для графиков.
    private void loadDashboard() {
        DashboardStats stats = dashboardDB.getDashboardStats();
        teamsMetricLabel.setText(String.valueOf(stats.getTeamsCount()));
        playersMetricLabel.setText(String.valueOf(stats.getPlayersCount()));
        gamesMetricLabel.setText(String.valueOf(stats.getGamesCount()));
        pointsMetricLabel.setText(String.valueOf(stats.getTotalPoints()));
        finishedMetricLabel.setText(stats.getFinishedGamesCount() + " / " + stats.getScheduledGamesCount());
        averagePointsMetricLabel.setText(formatDecimal(stats.getAverageGamePoints()));
        topTeamLabel.setText(valueOrDash(stats.getTopTeam()));
        topPlayerLabel.setText(valueOrDash(stats.getTopPlayer()));
        nextGameLabel.setText(valueOrDash(stats.getNextGame()));

        loadPieChart(gameStatusChart, dashboardDB.getGameStatusDistribution(), true);
        loadPieChart(playerPositionChart, dashboardDB.getPlayerPositionDistribution(), false);
        loadTeamRecordChart(dashboardDB.getTeamRecords());
        loadTopScorersChart(dashboardDB.getTopScorers());
        loadTeamPointBalanceChart(dashboardDB.getTeamPointBalance());
        loadGameTotalsChart(dashboardDB.getFinishedGameScores());
    }

    // Универсально заполняет круговые диаграммы, включая заглушку при отсутствии данных.
    private void loadPieChart(PieChart chart, List<DashboardChartPoint> points, boolean statusLabels) {
        if (points.isEmpty()) {
            chart.setData(FXCollections.observableArrayList(new PieChart.Data("Нет данных", 1)));
            return;
        }

        chart.setData(FXCollections.observableArrayList(points.stream()
                .map(point -> new PieChart.Data(formatPieLabel(point, statusLabels), point.getValue()))
                .toList()));
    }

    private void loadTeamRecordChart(List<DashboardChartPoint> points) {
        XYChart.Series<String, Number> wins = new XYChart.Series<>();
        wins.setName("Победы");
        XYChart.Series<String, Number> losses = new XYChart.Series<>();
        losses.setName("Поражения");

        for (DashboardChartPoint point : points) {
            wins.getData().add(new XYChart.Data<>(point.getLabel(), point.getValue()));
            losses.getData().add(new XYChart.Data<>(point.getLabel(), point.getSecondaryValue()));
        }

        teamRecordChart.getData().setAll(wins, losses);
    }

    private void loadTopScorersChart(List<DashboardChartPoint> points) {
        XYChart.Series<String, Number> pointsSeries = new XYChart.Series<>();
        pointsSeries.setName("Очки");
        for (DashboardChartPoint point : points) {
            pointsSeries.getData().add(new XYChart.Data<>(shortName(point.getLabel()), point.getValue()));
        }
        topScorersChart.getData().setAll(pointsSeries);
    }

    private void loadTeamPointBalanceChart(List<DashboardChartPoint> points) {
        XYChart.Series<String, Number> offense = new XYChart.Series<>();
        offense.setName("Забивают");
        XYChart.Series<String, Number> defense = new XYChart.Series<>();
        defense.setName("Пропускают");

        for (DashboardChartPoint point : points) {
            offense.getData().add(new XYChart.Data<>(point.getLabel(), point.getValue()));
            defense.getData().add(new XYChart.Data<>(point.getLabel(), point.getSecondaryValue()));
        }

        teamPointBalanceChart.getData().setAll(offense, defense);
    }

    private void loadGameTotalsChart(List<DashboardChartPoint> points) {
        XYChart.Series<String, Number> home = new XYChart.Series<>();
        home.setName("Хозяева");
        XYChart.Series<String, Number> away = new XYChart.Series<>();
        away.setName("Гости");
        XYChart.Series<String, Number> total = new XYChart.Series<>();
        total.setName("Всего");

        for (DashboardChartPoint point : points) {
            home.getData().add(new XYChart.Data<>(point.getLabel(), point.getValue()));
            away.getData().add(new XYChart.Data<>(point.getLabel(), point.getSecondaryValue()));
            total.getData().add(new XYChart.Data<>(point.getLabel(), point.getValue() + point.getSecondaryValue()));
        }

        gameTotalsChart.getData().setAll(home, away, total);
    }

    private void configureCategoryChart(XYChart<String, Number> chart, String categoryLabel, String valueLabel) {
        chart.setAnimated(false);
        chart.setLegendVisible(true);

        if (chart.getXAxis() instanceof CategoryAxis categoryAxis) {
            categoryAxis.setLabel(categoryLabel);
            categoryAxis.setTickLabelRotation(-28);
        }
        if (chart.getYAxis() instanceof NumberAxis numberAxis) {
            numberAxis.setLabel(valueLabel);
            numberAxis.setForceZeroInRange(true);
        }
    }

    private String formatPieLabel(DashboardChartPoint point, boolean statusLabels) {
        String label = statusLabels ? formatStatus(point.getLabel()) : point.getLabel();
        return label + " (" + formatWholeNumber(point.getValue()) + ")";
    }

    private String formatStatus(String status) {
        return switch (valueOrDash(status)) {
            case "FINISHED" -> "Окончены";
            case "SCHEDULED" -> "Запланированы";
            case "CANCELLED" -> "Отменены";
            default -> valueOrDash(status);
        };
    }

    private String shortName(String name) {
        String value = valueOrDash(name);
        String[] parts = value.split(" ");
        if (parts.length < 2) {
            return value;
        }
        return parts[0].charAt(0) + ". " + parts[parts.length - 1];
    }

    private String formatWholeNumber(double value) {
        return String.valueOf((int) Math.round(value));
    }

    private String formatDecimal(double value) {
        return String.format(Locale.US, "%.1f", value);
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() || "null".equals(value) ? "-" : value;
    }
}
