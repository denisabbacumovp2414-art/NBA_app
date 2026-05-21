package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.PlayersDB;
import com.example.nba_teamsshou.db.TeamDB;
import com.example.nba_teamsshou.models.PlayerCareerStats;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.models.TeamSeasonStats;
import com.example.nba_teamsshou.reports.ExportableReport;
import com.example.nba_teamsshou.reports.LeagueSummaryTxtReport;
import com.example.nba_teamsshou.reports.PlayerStatsCsvReport;
import com.example.nba_teamsshou.reports.ReportExportService;
import com.example.nba_teamsshou.reports.TeamStatsCsvReport;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.PlayerPhotoSupport;
import com.example.nba_teamsshou.ui.TeamLogoSupport;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/**
 * Контроллер отчетов: переключает таблицы команд/игроков, считает сводки и экспортирует файлы.
 */
public class PlayerStatsController {
    // Кнопки режимов, сводные показатели и таблицы из PlayerStats-view.fxml.
    @FXML
    private Button teamStatsButton;
    @FXML
    private Button playerStatsButton;
    @FXML
    private TextField statsSearchField;
    @FXML
    private VBox teamStatsPanel;
    @FXML
    private VBox playerStatsPanel;
    @FXML
    private Label teamCountLabel;
    @FXML
    private Label leagueAvgForLabel;
    @FXML
    private Label leagueAvgAgainstLabel;
    @FXML
    private Label bestTeamLabel;
    @FXML
    private Label bestOffenseLabel;
    @FXML
    private Label bestDefenseLabel;
    @FXML
    private Label bestDiffTeamLabel;
    @FXML
    private Label playerCountLabel;
    @FXML
    private Label leagueAvgPointsLabel;
    @FXML
    private Label leagueAvgReboundsLabel;
    @FXML
    private Label leagueAvgAssistsLabel;
    @FXML
    private Label bestPlayerLabel;
    @FXML
    private Label bestRebounderLabel;
    @FXML
    private Label bestAssisterLabel;
    @FXML
    private TableView<PlayerCareerStats> topPlayersTable;
    @FXML
    private TableColumn<PlayerCareerStats, PlayerCareerStats> topPlayerPhotoColumn;
    @FXML
    private TableColumn<PlayerCareerStats, String> topPlayerNameColumn;
    @FXML
    private TableColumn<PlayerCareerStats, String> topPlayerTeamColumn;
    @FXML
    private TableColumn<PlayerCareerStats, String> topPlayerPositionColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Integer> topPlayerGamesColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Double> topPlayerPointsColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Double> topPlayerReboundsColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Double> topPlayerAssistsColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Double> topPlayerMinutesColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Integer> topPlayerTotalPointsColumn;
    @FXML
    private TableView<TeamSeasonStats> teamStatsTable;
    @FXML
    private TableColumn<TeamSeasonStats, TeamSeasonStats> teamStatsLogoColumn;
    @FXML
    private TableColumn<TeamSeasonStats, String> teamStatsNameColumn;
    @FXML
    private TableColumn<TeamSeasonStats, Integer> teamStatsGamesColumn;
    @FXML
    private TableColumn<TeamSeasonStats, String> teamStatsRecordColumn;
    @FXML
    private TableColumn<TeamSeasonStats, Double> teamStatsWinPctColumn;
    @FXML
    private TableColumn<TeamSeasonStats, Double> teamStatsForColumn;
    @FXML
    private TableColumn<TeamSeasonStats, Double> teamStatsAgainstColumn;
    @FXML
    private TableColumn<TeamSeasonStats, Double> teamStatsDiffColumn;
    @FXML
    private TableColumn<TeamSeasonStats, String> teamStatsSeasonColumn;

    // Источники статистики и сервис записи отчетов в папку exports.
    private final PlayersDB playersDB = new PlayersDB();
    private final TeamDB teamDB = new TeamDB();
    private final ReportExportService reportExportService = new ReportExportService(Path.of("exports"));
    private FilteredList<TeamSeasonStats> filteredTeams;
    private FilteredList<PlayerCareerStats> filteredPlayers;

    // Инициализирует таблицы, статистику, поиск и стартовый режим экрана.
    @FXML
    private void initialize() {
        configurePlayerTable();
        configureTeamTable();
        configureTableSizing();
        loadStats();
        configureSearch();
        showTeamStats();
    }

    // Переключение видимых панелей отчета.
    @FXML
    private void showTeamStats() {
        setPanelVisible(teamStatsPanel, true);
        setPanelVisible(playerStatsPanel, false);
        setActiveButton(teamStatsButton, true);
        setActiveButton(playerStatsButton, false);
    }

    @FXML
    private void showPlayerStats() {
        setPanelVisible(teamStatsPanel, false);
        setPanelVisible(playerStatsPanel, true);
        setActiveButton(teamStatsButton, false);
        setActiveButton(playerStatsButton, true);
    }

    // Кнопки экспорта формируют нужный тип отчета и передают его сервису записи.
    @FXML
    private void exportTeamStatsReport() {
        exportReport(new TeamStatsCsvReport(List.copyOf(filteredTeams)));
    }

    @FXML
    private void exportPlayerStatsReport() {
        exportReport(new PlayerStatsCsvReport(List.copyOf(filteredPlayers)));
    }

    @FXML
    private void exportLeagueSummaryReport() {
        exportReport(new LeagueSummaryTxtReport(List.copyOf(filteredTeams), List.copyOf(filteredPlayers)));
    }

    // Настраивает таблицу игроков и визуальные мини-фото в первом столбце.
    private void configurePlayerTable() {
        topPlayerPhotoColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        topPlayerPhotoColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(PlayerCareerStats player, boolean empty) {
                super.updateItem(player, empty);
                setGraphic(empty || player == null ? null : PlayerPhotoSupport.createCompactPhoto(player));
            }
        });

        topPlayerNameColumn.setCellValueFactory(new PropertyValueFactory<>("namePlayers"));
        topPlayerTeamColumn.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        topPlayerPositionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        topPlayerGamesColumn.setCellValueFactory(new PropertyValueFactory<>("gamesPlayed"));
        topPlayerPointsColumn.setCellValueFactory(new PropertyValueFactory<>("avgPoints"));
        topPlayerReboundsColumn.setCellValueFactory(new PropertyValueFactory<>("avgRebounds"));
        topPlayerAssistsColumn.setCellValueFactory(new PropertyValueFactory<>("avgAssists"));
        topPlayerMinutesColumn.setCellValueFactory(new PropertyValueFactory<>("avgMinutes"));
        topPlayerTotalPointsColumn.setCellValueFactory(new PropertyValueFactory<>("totalPoints"));

        formatOneDecimal(topPlayerPointsColumn);
        formatOneDecimal(topPlayerReboundsColumn);
        formatOneDecimal(topPlayerAssistsColumn);
        formatOneDecimal(topPlayerMinutesColumn);
        topPlayersTable.setFixedCellSize(72);
    }

    // Настраивает таблицу команд и визуальные мини-логотипы.
    private void configureTeamTable() {
        teamStatsLogoColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        teamStatsLogoColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(TeamSeasonStats stats, boolean empty) {
                super.updateItem(stats, empty);
                setGraphic(empty || stats == null ? null : TeamLogoSupport.createCompactLogo(buildTeam(stats), null));
            }
        });

        teamStatsNameColumn.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        teamStatsGamesColumn.setCellValueFactory(new PropertyValueFactory<>("gamesPlayed"));
        teamStatsRecordColumn.setCellValueFactory(new PropertyValueFactory<>("recordText"));
        teamStatsWinPctColumn.setCellValueFactory(new PropertyValueFactory<>("winPercentage"));
        teamStatsForColumn.setCellValueFactory(new PropertyValueFactory<>("avgPointsFor"));
        teamStatsAgainstColumn.setCellValueFactory(new PropertyValueFactory<>("avgPointsAgainst"));
        teamStatsDiffColumn.setCellValueFactory(new PropertyValueFactory<>("avgPointDifferential"));
        teamStatsSeasonColumn.setCellValueFactory(new PropertyValueFactory<>("season"));

        formatPercent(teamStatsWinPctColumn);
        formatOneDecimal(teamStatsForColumn);
        formatOneDecimal(teamStatsAgainstColumn);
        formatSignedOneDecimal(teamStatsDiffColumn);
        teamStatsTable.setFixedCellSize(72);
    }

    private Team buildTeam(TeamSeasonStats stats) {
        Team team = new Team();
        team.setTeam_id(stats.getTeamId());
        team.setTeam_name(stats.getTeamName());
        team.setCity("");
        team.setArena("");
        return team;
    }

    private void configureTableSizing() {
        teamStatsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        topPlayersTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
    }

    // Загружает статистику команд/игроков, сортирует ее и обновляет сводные карточки.
    private void loadStats() {
        ObservableList<TeamSeasonStats> teams = teamDB.getAllSeasonStats();
        ObservableList<PlayerCareerStats> players = playersDB.getPlayersStatsRanking();

        filteredTeams = new FilteredList<>(teams, team -> true);
        filteredPlayers = new FilteredList<>(players, player -> true);
        teamStatsTable.setItems(filteredTeams);
        topPlayersTable.setItems(filteredPlayers);
        updateTeamSummary(filteredTeams);
        updatePlayerSummary(filteredPlayers);
    }

    private void configureSearch() {
        statsSearchField.textProperty().addListener((observable, oldValue, newValue) -> applySearch(newValue));
    }

    private void applySearch(String value) {
        String filter = value == null ? "" : value.toLowerCase();

        filteredTeams.setPredicate(team ->
                contains(team.getTeamName(), filter)
                        || contains(team.getSeason(), filter)
                        || contains(team.getRecordText(), filter)
        );
        filteredPlayers.setPredicate(player ->
                contains(player.getNamePlayers(), filter)
                        || contains(player.getTeamName(), filter)
                        || contains(player.getPosition(), filter)
        );

        updateTeamSummary(filteredTeams);
        updatePlayerSummary(filteredPlayers);
    }

    private void updateTeamSummary(ObservableList<TeamSeasonStats> teams) {
        teamCountLabel.setText(String.valueOf(teams.size()));
        if (teams.isEmpty()) {
            leagueAvgForLabel.setText("-");
            leagueAvgAgainstLabel.setText("-");
            bestTeamLabel.setText("-");
            bestOffenseLabel.setText("-");
            bestDefenseLabel.setText("-");
            bestDiffTeamLabel.setText("-");
            return;
        }

        double avgFor = teams.stream().mapToDouble(TeamSeasonStats::getAvgPointsFor).average().orElse(0);
        double avgAgainst = teams.stream().mapToDouble(TeamSeasonStats::getAvgPointsAgainst).average().orElse(0);
        TeamSeasonStats bestTeam = teams.stream()
                .max((left, right) -> {
                    int winsCompare = Integer.compare(left.getWins(), right.getWins());
                    if (winsCompare != 0) {
                        return winsCompare;
                    }
                    return Double.compare(left.getAvgPointDifferential(), right.getAvgPointDifferential());
                })
                .orElse(null);
        TeamSeasonStats bestOffense = teams.stream()
                .max(Comparator.comparingDouble(TeamSeasonStats::getAvgPointsFor))
                .orElse(null);
        TeamSeasonStats bestDefense = teams.stream()
                .min(Comparator.comparingDouble(TeamSeasonStats::getAvgPointsAgainst))
                .orElse(null);
        TeamSeasonStats bestDiff = teams.stream()
                .max(Comparator.comparingDouble(TeamSeasonStats::getAvgPointDifferential))
                .orElse(null);

        leagueAvgForLabel.setText(String.format("%.1f", avgFor));
        leagueAvgAgainstLabel.setText(String.format("%.1f", avgAgainst));
        bestTeamLabel.setText(bestTeam == null
                ? "-"
                : bestTeam.getTeamName() + "\n" + bestTeam.getRecordText());
        bestOffenseLabel.setText(bestOffense == null
                ? "-"
                : bestOffense.getTeamName() + "\n" + String.format("%.1f PF", bestOffense.getAvgPointsFor()));
        bestDefenseLabel.setText(bestDefense == null
                ? "-"
                : bestDefense.getTeamName() + "\n" + String.format("%.1f PA", bestDefense.getAvgPointsAgainst()));
        bestDiffTeamLabel.setText(bestDiff == null
                ? "-"
                : bestDiff.getTeamName() + "\n" + String.format("%+.1f", bestDiff.getAvgPointDifferential()));
    }

    private void updatePlayerSummary(ObservableList<PlayerCareerStats> players) {
        playerCountLabel.setText(String.valueOf(players.size()));
        if (players.isEmpty()) {
            leagueAvgPointsLabel.setText("-");
            leagueAvgReboundsLabel.setText("-");
            leagueAvgAssistsLabel.setText("-");
            bestPlayerLabel.setText("-");
            bestRebounderLabel.setText("-");
            bestAssisterLabel.setText("-");
            return;
        }

        double avgPoints = players.stream().mapToDouble(PlayerCareerStats::getAvgPoints).average().orElse(0);
        double avgRebounds = players.stream().mapToDouble(PlayerCareerStats::getAvgRebounds).average().orElse(0);
        double avgAssists = players.stream().mapToDouble(PlayerCareerStats::getAvgAssists).average().orElse(0);
        PlayerCareerStats bestPlayer = players.stream()
                .max(Comparator.comparingDouble(PlayerCareerStats::getAvgPoints)
                        .thenComparingInt(PlayerCareerStats::getTotalPoints))
                .orElse(null);
        PlayerCareerStats bestRebounder = players.stream()
                .max(Comparator.comparingDouble(PlayerCareerStats::getAvgRebounds)
                        .thenComparingInt(PlayerCareerStats::getTotalRebounds))
                .orElse(null);
        PlayerCareerStats bestAssister = players.stream()
                .max(Comparator.comparingDouble(PlayerCareerStats::getAvgAssists)
                        .thenComparingInt(PlayerCareerStats::getTotalAssists))
                .orElse(null);

        leagueAvgPointsLabel.setText(String.format("%.1f", avgPoints));
        leagueAvgReboundsLabel.setText(String.format("%.1f", avgRebounds));
        leagueAvgAssistsLabel.setText(String.format("%.1f", avgAssists));
        bestPlayerLabel.setText(formatPlayerLeader(bestPlayer, bestPlayer == null ? 0 : bestPlayer.getAvgPoints(), "PPG"));
        bestRebounderLabel.setText(formatPlayerLeader(bestRebounder, bestRebounder == null ? 0 : bestRebounder.getAvgRebounds(), "RPG"));
        bestAssisterLabel.setText(formatPlayerLeader(bestAssister, bestAssister == null ? 0 : bestAssister.getAvgAssists(), "APG"));
    }

    private String formatPlayerLeader(PlayerCareerStats player, double value, String statName) {
        if (player == null) {
            return "-";
        }

        return player.getNamePlayers() + "\n" + String.format("%.1f %s", value, statName);
    }

    private void setPanelVisible(VBox panel, boolean visible) {
        panel.setVisible(visible);
        panel.setManaged(visible);
    }

    private void setActiveButton(Button button, boolean active) {
        button.getStyleClass().remove("statsModeButtonActive");
        if (active) {
            button.getStyleClass().add("statsModeButtonActive");
        }
    }

    private boolean contains(String value, String filter) {
        return value != null && value.toLowerCase().contains(filter);
    }

    // Общая точка записи отчета на диск и показа результата пользователю.
    private void exportReport(ExportableReport report) {
        try {
            Path exportedPath = reportExportService.export(report);
            showInfo("Отчет экспортирован", "Файл сохранен:\n" + exportedPath);
        } catch (IOException e) {
            e.printStackTrace();
            showError("Не удалось экспортировать отчет.");
        }
    }

    private void showInfo(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }

    private <S> void formatOneDecimal(TableColumn<S, Double> column) {
        column.setCellFactory(tableColumn -> new TableCell<S, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("%.1f", value));
            }
        });
    }

    private <S> void formatSignedOneDecimal(TableColumn<S, Double> column) {
        column.setCellFactory(tableColumn -> new TableCell<S, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("%+.1f", value));
            }
        });
    }

    private <S> void formatPercent(TableColumn<S, Double> column) {
        column.setCellFactory(tableColumn -> new TableCell<S, Double>() {
            @Override
            protected void updateItem(Double value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : String.format("%.1f%%", value * 100));
            }
        });
    }
}
