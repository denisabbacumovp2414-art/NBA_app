package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.GameDB;
import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.GamePlayerStatsRow;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.GamePeriodScoreSupport;
import com.example.nba_teamsshou.ui.TeamLogoSupport;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Контроллер карточки матча: показывает счет, команды, четверти и статистику игроков.
 */
public class GameDetailController {
    private static final DateTimeFormatter MATCH_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("ru"));

    // Элементы подробного экрана матча из GameDetail-view.fxml.
    @FXML
    private ImageView homeLogoImageView;
    @FXML
    private StackPane homeLogoFallbackPane;
    @FXML
    private Label homeLogoInitialsLabel;
    @FXML
    private Label homeLogoNameLabel;
    @FXML
    private ImageView awayLogoImageView;
    @FXML
    private StackPane awayLogoFallbackPane;
    @FXML
    private Label awayLogoInitialsLabel;
    @FXML
    private Label awayLogoNameLabel;
    @FXML
    private Label homeTeamLabel;
    @FXML
    private Label awayTeamLabel;
    @FXML
    private Label homeCityLabel;
    @FXML
    private Label awayCityLabel;
    @FXML
    private Label scoreLabel;
    @FXML
    private Label homeTotalLabel;
    @FXML
    private Label awayTotalLabel;
    @FXML
    private VBox periodScoresBox;
    @FXML
    private Label statusLabel;
    @FXML
    private Label dateTimeLabel;
    @FXML
    private Label competitionLabel;
    @FXML
    private Label courtLabel;
    @FXML
    private Label seasonLabel;
    @FXML
    private Label bestPlayerLabel;
    @FXML
    private Label factsLabel;
    @FXML
    private TableView<GamePlayerStatsRow> gameStatsTable;
    @FXML
    private TableColumn<GamePlayerStatsRow, String> statPlayerColumn;
    @FXML
    private TableColumn<GamePlayerStatsRow, String> statTeamColumn;
    @FXML
    private TableColumn<GamePlayerStatsRow, String> statPositionColumn;
    @FXML
    private TableColumn<GamePlayerStatsRow, Integer> statPointsColumn;
    @FXML
    private TableColumn<GamePlayerStatsRow, Integer> statReboundsColumn;
    @FXML
    private TableColumn<GamePlayerStatsRow, Integer> statAssistsColumn;
    @FXML
    private TableColumn<GamePlayerStatsRow, Integer> statMinutesColumn;

    // Используется для обновления матча и подгрузки строк статистики игроков.
    private final GameDB gameDB = new GameDB();
    private Game game;

    @FXML
    private void initialize() {
        statPlayerColumn.setCellValueFactory(new PropertyValueFactory<>("playerName"));
        statTeamColumn.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        statPositionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        statPointsColumn.setCellValueFactory(new PropertyValueFactory<>("points"));
        statReboundsColumn.setCellValueFactory(new PropertyValueFactory<>("rebounds"));
        statAssistsColumn.setCellValueFactory(new PropertyValueFactory<>("assists"));
        statMinutesColumn.setCellValueFactory(new PropertyValueFactory<>("minutesPlayed"));
    }

    /**
     * Принимает матч из списка, перечитывает актуальные данные и заполняет экран.
     */
    public void setGame(Game game) {
        Game freshGame = gameDB.getGame(game.getId_game());
        this.game = freshGame == null ? game : freshGame;
        refreshGame();
    }

    // Переносит данные матча в заголовок, метрики, таблицу и блок фактов.
    private void refreshGame() {
        Team homeTeam = buildTeam(game.getTeam1_id(), game.getHomeTeamName(), game.getHomeTeamCity());
        Team awayTeam = buildTeam(game.getTeam2_id(), game.getAwayTeamName(), game.getAwayTeamCity());

        TeamLogoSupport.applyLargeLogo(homeTeam, homeLogoImageView, homeLogoFallbackPane, homeLogoInitialsLabel, homeLogoNameLabel);
        TeamLogoSupport.applyLargeLogo(awayTeam, awayLogoImageView, awayLogoFallbackPane, awayLogoInitialsLabel, awayLogoNameLabel);

        homeTeamLabel.setText(game.getHomeTeamName());
        awayTeamLabel.setText(game.getAwayTeamName());
        homeCityLabel.setText(valueOrDash(game.getHomeTeamCity()));
        awayCityLabel.setText(valueOrDash(game.getAwayTeamCity()));
        scoreLabel.setText(game.getScoreText());
        homeTotalLabel.setText(scorePart(game.getHome_score()));
        awayTotalLabel.setText(scorePart(game.getAway_score()));
        GamePeriodScoreSupport.render(periodScoresBox, game);
        statusLabel.setText(formatStatus(game.getStatus()));
        dateTimeLabel.setText(formatDateTime(game.getGame_date(), game.getGame_time()));
        competitionLabel.setText(game.getCompetitionName());
        courtLabel.setText("Стадион: " + valueOrDash(game.getCourt()));
        seasonLabel.setText(valueOrDash(game.getSeason()) + " · матч");

        GamePlayerStatsRow bestPlayer = gameDB.getBestPlayer(game.getId_game());
        bestPlayerLabel.setText(buildBestPlayerText(bestPlayer));
        factsLabel.setText(buildFacts());
        gameStatsTable.setItems(gameDB.getGamePlayerStats(game.getId_game()));
    }

    private String buildBestPlayerText(GamePlayerStatsRow bestPlayer) {
        if (bestPlayer == null) {
            return "Пока нет статистики игроков.\nДля этого матча в базе еще нет записей PlayerStats.";
        }

        return bestPlayer.getPlayerName() + " (" + bestPlayer.getTeamName() + ")"
                + "\n" + bestPlayer.getLineText()
                + "\nПочему: лучший показатель среди игроков матча по очкам, затем подборам, передачам и минутам.";
    }

    private String buildFacts() {
        if (!"FINISHED".equals(game.getStatus()) || game.getHome_score() == null || game.getAway_score() == null) {
            return "Матч еще не завершен.\nСчет появится после завершения игры.";
        }

        int totalPoints = game.getHome_score() + game.getAway_score();
        int margin = Math.abs(game.getHome_score() - game.getAway_score());
        String winner = game.getHome_score() > game.getAway_score() ? game.getHomeTeamName() : game.getAwayTeamName();

        return "Победитель: " + winner
                + "\nРазница: " + margin
                + "\nВсего очков: " + totalPoints;
    }

    private String formatDateTime(String date, String time) {
        return formatDate(date) + ", " + formatTime(time);
    }

    private String formatDate(String value) {
        try {
            return LocalDate.parse(value).format(MATCH_DATE_FORMAT);
        } catch (Exception e) {
            return valueOrDash(value);
        }
    }

    private String formatTime(String value) {
        try {
            LocalTime time = LocalTime.parse(value);
            return String.format("%02d:%02d", time.getHour(), time.getMinute());
        } catch (Exception e) {
            if (value == null || value.isBlank()) {
                return "-";
            }
            return value.length() >= 5 ? value.substring(0, 5) : value;
        }
    }

    private String formatStatus(String status) {
        return switch (valueOrDash(status)) {
            case "FINISHED" -> "Окончен";
            case "SCHEDULED" -> "Запланирован";
            case "CANCELLED" -> "Отменен";
            default -> valueOrDash(status);
        };
    }

    private String scorePart(Integer score) {
        return score == null ? "-" : String.valueOf(score);
    }

    private Team buildTeam(int teamId, String teamName, String city) {
        Team team = new Team();
        team.setTeam_id(teamId);
        team.setTeam_name(teamName);
        team.setCity(city);
        team.setArena("");
        return team;
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() || "null".equals(value) ? "-" : value;
    }
}
