package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.GameDB;
import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.GamePlayerStatsRow;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.GamePeriodScoreSupport;
import com.example.nba_teamsshou.ui.TeamLogoSupport;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Контроллер каталога матчей: фильтрует расписание, показывает превью и открывает подробности матча.
 */
public class GameController {
    // Константы отвечают за формат даты и значения фильтра/статуса матча.
    private static final DateTimeFormatter PREVIEW_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.forLanguageTag("ru"));
    private static final String FILTER_ALL = "Все";
    private static final String FILTER_UPCOMING = "Будущие";
    private static final String FILTER_FINISHED = "Прошедшие";
    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_FINISHED = "FINISHED";

    // Поля из Game-view.fxml: таблица, фильтры и правая панель предпросмотра.
    @FXML
    private TextField gameSearchField;
    @FXML
    private ComboBox<String> gameStatusFilter;
    @FXML
    private TableView<Game> gameTable;
    @FXML
    private TableColumn<Game, Integer> gameIdColumn;
    @FXML
    private TableColumn<Game, String> matchupColumn;
    @FXML
    private TableColumn<Game, String> competitionColumn;
    @FXML
    private TableColumn<Game, String> gameDateColumn;
    @FXML
    private TableColumn<Game, String> gameTimeColumn;
    @FXML
    private TableColumn<Game, String> courtColumn;
    @FXML
    private TableColumn<Game, String> scoreColumn;
    @FXML
    private TableColumn<Game, String> statusColumn;
    @FXML
    private StackPane homeLogoPreviewBox;
    @FXML
    private StackPane awayLogoPreviewBox;
    @FXML
    private Label previewHomeTeamLabel;
    @FXML
    private Label previewAwayTeamLabel;
    @FXML
    private Label previewHomeCityLabel;
    @FXML
    private Label previewAwayCityLabel;
    @FXML
    private Label previewScoreLabel;
    @FXML
    private VBox previewPeriodScoresBox;
    @FXML
    private Label previewMetaLabel;
    @FXML
    private Label previewBestPlayerLabel;

    // Слой БД для списка матчей и статистики лучшего игрока матча.
    private final GameDB gameDB = new GameDB();
    private FilteredList<Game> filteredGames;

    @FXML
    private void initialize() {
        configureTable();
        configureFilters();
        loadGames();
    }

    // Настраивает столбцы таблицы, выбор строки и двойной клик для открытия деталей.
    private void configureTable() {
        gameIdColumn.setCellValueFactory(new PropertyValueFactory<>("id_game"));
        matchupColumn.setCellValueFactory(new PropertyValueFactory<>("matchup"));
        competitionColumn.setCellValueFactory(new PropertyValueFactory<>("competitionName"));
        gameDateColumn.setCellValueFactory(new PropertyValueFactory<>("game_date"));
        gameTimeColumn.setCellValueFactory(new PropertyValueFactory<>("game_time"));
        courtColumn.setCellValueFactory(new PropertyValueFactory<>("court"));
        scoreColumn.setCellValueFactory(new PropertyValueFactory<>("scoreText"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        gameTable.setFixedCellSize(36);
        gameTable.getSelectionModel().selectedItemProperty().addListener((observable, oldGame, selectedGame) ->
                showPreview(selectedGame));
        gameTable.setRowFactory(table -> {
            TableRow<Game> row = new TableRow<>();
            row.getStyleClass().add("clickableGameRow");
            row.setOnMouseClicked(event -> {
                Game selectedGame = row.getItem();
                if (event.getClickCount() == 2 && !row.isEmpty() && selectedGame != null) {
                    openGameDetails(selectedGame);
                }
            });
            return row;
        });
    }

    // Подключает поиск и фильтр статуса к пересчету видимого списка.
    private void configureFilters() {
        gameStatusFilter.setItems(FXCollections.observableArrayList(FILTER_ALL, FILTER_UPCOMING, FILTER_FINISHED));
        gameStatusFilter.getSelectionModel().selectFirst();
        gameSearchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        gameStatusFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
    }

    // Загружает матчи из БД и создает FilteredList для клиентской фильтрации.
    private void loadGames() {
        ObservableList<Game> games = gameDB.getGames();
        filteredGames = new FilteredList<>(games, game -> true);
        gameTable.setItems(filteredGames);
        applyFilters();
        selectFirstVisibleGame();
    }

    private void applyFilters() {
        if (filteredGames == null) {
            return;
        }

        String filter = gameSearchField.getText() == null ? "" : gameSearchField.getText().toLowerCase();
        String statusFilter = gameStatusFilter.getValue();
        filteredGames.setPredicate(game -> {
            boolean matchesSearch = contains(game.getHomeTeamName(), filter)
                        || contains(game.getAwayTeamName(), filter)
                        || contains(game.getMatchup(), filter);
            boolean matchesStatus = FILTER_ALL.equals(statusFilter)
                    || (FILTER_UPCOMING.equals(statusFilter) && STATUS_SCHEDULED.equals(game.getStatus()))
                    || (FILTER_FINISHED.equals(statusFilter) && STATUS_FINISHED.equals(game.getStatus()));
            return matchesSearch && matchesStatus;
        });
        selectFirstVisibleGame();
    }

    private void selectFirstVisibleGame() {
        if (gameTable.getItems().isEmpty()) {
            gameTable.getSelectionModel().clearSelection();
            showPreview(null);
            return;
        }

        gameTable.getSelectionModel().selectFirst();
    }

    // Обновляет карточку предпросмотра выбранного матча.
    private void showPreview(Game game) {
        if (game == null) {
            homeLogoPreviewBox.getChildren().clear();
            awayLogoPreviewBox.getChildren().clear();
            previewHomeTeamLabel.setText("-");
            previewAwayTeamLabel.setText("-");
            previewHomeCityLabel.setText("-");
            previewAwayCityLabel.setText("-");
            previewScoreLabel.setText("-");
            GamePeriodScoreSupport.render(previewPeriodScoresBox, null);
            previewMetaLabel.setText("-");
            previewBestPlayerLabel.setText("-");
            return;
        }

        Team homeTeam = buildTeam(game.getTeam1_id(), game.getHomeTeamName(), game.getHomeTeamCity());
        Team awayTeam = buildTeam(game.getTeam2_id(), game.getAwayTeamName(), game.getAwayTeamCity());
        homeLogoPreviewBox.getChildren().setAll(TeamLogoSupport.createCompactLogo(homeTeam, null));
        awayLogoPreviewBox.getChildren().setAll(TeamLogoSupport.createCompactLogo(awayTeam, null));
        previewHomeTeamLabel.setText(game.getHomeTeamName());
        previewAwayTeamLabel.setText(game.getAwayTeamName());
        previewHomeCityLabel.setText(valueOrDash(game.getHomeTeamCity()));
        previewAwayCityLabel.setText(valueOrDash(game.getAwayTeamCity()));
        previewScoreLabel.setText(game.getScoreText());
        GamePeriodScoreSupport.render(previewPeriodScoresBox, game);
        previewMetaLabel.setText(formatDateTime(game.getGame_date(), game.getGame_time())
                + "\n" + valueOrDash(game.getCompetitionName())
                + "\n" + formatStatus(game.getStatus()));

        GamePlayerStatsRow bestPlayer = gameDB.getBestPlayer(game.getId_game());
        previewBestPlayerLabel.setText(bestPlayer == null
                ? "Пока нет статистики"
                : bestPlayer.getPlayerName() + "\n" + bestPlayer.getLineText());
    }

    // Загружает GameDetail-view.fxml в отдельное окно.
    private void openGameDetails(Game game) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/nba_teamsshou/views/GameDetail-view.fxml"
            ));
            Parent root = loader.load();
            GameDetailController controller = loader.getController();
            controller.setGame(game);

            Scene scene = new Scene(root, 1120, 820);
            scene.getStylesheets().add(String.valueOf(getClass().getResource(
                    "/com/example/nba_teamsshou/css/style.css"
            )));

            Stage stage = new Stage();
            stage.setTitle(game.getMatchup());
            stage.setMinWidth(980);
            stage.setMinHeight(720);
            stage.setScene(scene);
            AppUiSupport.applyAppIcon(stage);
            Window owner = gameTable.getScene() == null ? null : gameTable.getScene().getWindow();
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Не удалось открыть окно матча.");
        }
    }

    private Team buildTeam(int teamId, String teamName, String city) {
        Team team = new Team();
        team.setTeam_id(teamId);
        team.setTeam_name(teamName);
        team.setCity(city);
        team.setArena("");
        return team;
    }

    private String formatDateTime(String date, String time) {
        return formatDate(date) + ", " + formatTime(time);
    }

    private String formatDate(String value) {
        try {
            return LocalDate.parse(value).format(PREVIEW_DATE_FORMAT);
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
            case STATUS_FINISHED -> "Окончен";
            case STATUS_SCHEDULED -> "Запланирован";
            default -> valueOrDash(status);
        };
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() || "null".equals(value) ? "-" : value;
    }

    private boolean contains(String value, String filter) {
        return value != null && value.toLowerCase().contains(filter);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }
}
