package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.GameDB;
import com.example.nba_teamsshou.db.PlayersDB;
import com.example.nba_teamsshou.db.TeamDB;
import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.PlayerCareerStats;
import com.example.nba_teamsshou.models.PlayerGameHistory;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.PlayerPhotoSupport;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Контроллер карточки игрока: показывает профиль, средние показатели и историю игр.
 */
public class PlayerDetailController {
    // Элементы подробного профиля игрока и таблицы истории из PlayerDetail-view.fxml.
    @FXML
    private ImageView playerPhotoImageView;
    @FXML
    private StackPane playerPhotoFallbackPane;
    @FXML
    private Label playerPhotoInitialsLabel;
    @FXML
    private Label playerPhotoMetaLabel;
    @FXML
    private Label playerNameLabel;
    @FXML
    private Label playerTeamLabel;
    @FXML
    private Label playerAgeLabel;
    @FXML
    private Label playerPositionLabel;
    @FXML
    private Label playerGamesLabel;
    @FXML
    private Label playerAveragesLabel;
    @FXML
    private Label playerTotalsLabel;
    @FXML
    private TableView<PlayerGameHistory> playerHistoryTable;
    @FXML
    private TableColumn<PlayerGameHistory, String> historyDateColumn;
    @FXML
    private TableColumn<PlayerGameHistory, String> historyMatchColumn;
    @FXML
    private TableColumn<PlayerGameHistory, Integer> historyPointsColumn;
    @FXML
    private TableColumn<PlayerGameHistory, Integer> historyReboundsColumn;
    @FXML
    private TableColumn<PlayerGameHistory, Integer> historyAssistsColumn;
    @FXML
    private TableColumn<PlayerGameHistory, Integer> historyMinutesColumn;

    // Несколько DAO нужны для обновления игрока, команд и статистики по матчам.
    private final PlayersDB playersDB = new PlayersDB();
    private final TeamDB teamDB = new TeamDB();
    private final GameDB gameDB = new GameDB();
    private PlayerCareerStats player;

    @FXML
    private void initialize() {
        configureHistoryTable();
    }

    /**
     * Получает выбранного игрока из каталога/отчета и заполняет карточку.
     */
    public void setPlayer(PlayerCareerStats player) {
        this.player = player;
        refreshPlayer();
    }

    private void configureHistoryTable() {
        historyDateColumn.setCellValueFactory(new PropertyValueFactory<>("gameDate"));
        historyMatchColumn.setCellValueFactory(new PropertyValueFactory<>("matchup"));
        historyPointsColumn.setCellValueFactory(new PropertyValueFactory<>("points"));
        historyReboundsColumn.setCellValueFactory(new PropertyValueFactory<>("rebounds"));
        historyAssistsColumn.setCellValueFactory(new PropertyValueFactory<>("assists"));
        historyMinutesColumn.setCellValueFactory(new PropertyValueFactory<>("minutesPlayed"));
    }

    // Обновляет профиль из БД и перерисовывает все значения на экране.
    private void refreshPlayer() {
        if (player == null) {
            return;
        }

        PlayerCareerStats freshPlayer = playersDB.getPlayerCareerStats(player.getPlayerId());
        if (freshPlayer != null) {
            player = freshPlayer;
        }

        playerNameLabel.setText(player.getNamePlayers());
        playerTeamLabel.setText(valueOrDash(player.getTeamName()));
        playerAgeLabel.setText(String.valueOf(player.getAge()));
        playerPositionLabel.setText(valueOrDash(player.getPosition()));
        playerGamesLabel.setText(String.valueOf(player.getGamesPlayed()));
        playerAveragesLabel.setText(String.format("%.1f PPG / %.1f RPG / %.1f APG / %.1f MPG",
                player.getAvgPoints(),
                player.getAvgRebounds(),
                player.getAvgAssists(),
                player.getAvgMinutes()));
        playerTotalsLabel.setText(player.getTotalPoints() + " PTS / "
                + player.getTotalRebounds() + " REB / "
                + player.getTotalAssists() + " AST / "
                + player.getTotalMinutes() + " MIN");
        PlayerPhotoSupport.applyLargePhoto(
                player,
                playerPhotoImageView,
                playerPhotoFallbackPane,
                playerPhotoInitialsLabel,
                playerPhotoMetaLabel
        );
        playerHistoryTable.setItems(playersDB.getPlayerHistory(player.getPlayerId()));
    }

    @FXML
    private void handleEditPlayer() {
        if (player == null) {
            return;
        }

        Optional<PlayerFormValues> result = showPlayerDialog("Edit player", player);
        result.ifPresent(values -> {
            boolean saved = playersDB.updatePlayer(
                    player.getPlayerId(),
                    values.name(),
                    values.age(),
                    values.position(),
                    values.teamId()
            );
            boolean photoSaved = !saved || savePlayerPhoto(values.photoFile(), player.getPlayerId(), values.name());
            handleSaveResult(
                    saved,
                    photoSaved ? "Игрок изменен." : "Игрок изменен, но фото не удалось сохранить.",
                    "Не удалось изменить игрока."
            );
        });
    }

    @FXML
    private void handleDeletePlayer() {
        if (player == null) {
            return;
        }

        if (!confirm("Delete player", "Удалить игрока " + player.getNamePlayers() + "?")) {
            return;
        }

        boolean deleted = playersDB.deletePlayer(player.getPlayerId());
        if (!deleted) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось удалить игрока.");
            return;
        }

        showAlert(Alert.AlertType.INFORMATION, "Готово", "Игрок удален.");
        Stage stage = (Stage) playerHistoryTable.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void handleAddGameStat() {
        if (player == null) {
            return;
        }

        Optional<GameStatFormValues> result = showGameStatDialog("Add game stat", null);
        result.ifPresent(values -> {
            boolean saved = playersDB.addPlayerGameStat(
                    player.getPlayerId(),
                    values.gameId(),
                    values.points(),
                    values.rebounds(),
                    values.assists(),
                    values.minutesPlayed()
            );
            handleSaveResult(saved, "Игровая запись добавлена.", "Не удалось добавить игровую запись.");
        });
    }

    @FXML
    private void handleEditGameStat() {
        PlayerGameHistory history = playerHistoryTable.getSelectionModel().getSelectedItem();
        if (history == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите запись", "Сначала выберите матч в истории игрока.");
            return;
        }

        Optional<GameStatFormValues> result = showGameStatDialog("Edit game stat", history);
        result.ifPresent(values -> {
            boolean saved = playersDB.updatePlayerGameStat(
                    player.getPlayerId(),
                    history.getIdGame(),
                    values.points(),
                    values.rebounds(),
                    values.assists(),
                    values.minutesPlayed()
            );
            handleSaveResult(saved, "Игровая запись изменена.", "Не удалось изменить игровую запись.");
        });
    }

    @FXML
    private void handleDeleteGameStat() {
        PlayerGameHistory history = playerHistoryTable.getSelectionModel().getSelectedItem();
        if (history == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите запись", "Сначала выберите матч в истории игрока.");
            return;
        }

        if (!confirm("Delete game stat", "Удалить игровую запись за матч " + history.getMatchup() + "?")) {
            return;
        }

        boolean deleted = playersDB.deletePlayerGameStat(player.getPlayerId(), history.getIdGame());
        handleSaveResult(deleted, "Игровая запись удалена.", "Не удалось удалить игровую запись.");
    }

    private Optional<PlayerFormValues> showPlayerDialog(String title, PlayerCareerStats source) {
        Dialog<PlayerFormValues> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(source == null ? "Добавить игрока" : "Изменить игрока");
        AppUiSupport.styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Save", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField(source == null ? "" : source.getNamePlayers());
        nameField.setPromptText("Имя игрока");
        Spinner<Integer> ageSpinner = new Spinner<>();
        ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                16,
                60,
                source == null ? 25 : Math.max(16, Math.min(60, source.getAge()))
        ));
        ComboBox<String> positionBox = new ComboBox<>();
        positionBox.getItems().addAll("PG", "SG", "SF", "PF", "C", "G", "F");
        if (source != null && !positionBox.getItems().contains(source.getPosition())) {
            positionBox.getItems().add(source.getPosition());
        }
        positionBox.setValue(source == null ? "PG" : source.getPosition());

        ComboBox<Team> teamBox = new ComboBox<>(teamDB.getTeams());
        configureTeamComboBox(teamBox);
        if (source != null) {
            selectTeam(teamBox, source.getTeamId());
        } else if (!teamBox.getItems().isEmpty()) {
            teamBox.getSelectionModel().selectFirst();
        }

        File[] selectedPhotoFile = new File[1];
        Button choosePhotoButton = new Button("Выбрать фото");
        Label selectedPhotoLabel = new Label("Фото не выбрано");
        selectedPhotoLabel.setWrapText(true);
        HBox photoBox = new HBox(10, choosePhotoButton, selectedPhotoLabel);
        choosePhotoButton.setOnAction(event -> {
            File file = PlayerPhotoSupport.createPhotoFileChooser()
                    .showOpenDialog(dialog.getDialogPane().getScene().getWindow());
            if (file != null) {
                selectedPhotoFile[0] = file;
                selectedPhotoLabel.setText(file.getName());
            }
        });

        GridPane grid = createDialogGrid();
        grid.add(new Label("Игрок"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Возраст"), 0, 1);
        grid.add(ageSpinner, 1, 1);
        grid.add(new Label("Позиция"), 0, 2);
        grid.add(positionBox, 1, 2);
        grid.add(new Label("Команда"), 0, 3);
        grid.add(teamBox, 1, 3);
        grid.add(new Label("Фото"), 0, 4);
        grid.add(photoBox, 1, 4);
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(teamBox, Priority.ALWAYS);
        GridPane.setHgrow(photoBox, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String error = validatePlayerForm(nameField, positionBox, teamBox);
            if (error != null) {
                showAlert(Alert.AlertType.WARNING, "Проверьте данные", error);
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                return new PlayerFormValues(
                        nameField.getText().trim(),
                        ageSpinner.getValue(),
                        positionBox.getValue(),
                        teamBox.getValue().getTeam_id(),
                        selectedPhotoFile[0]
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private Optional<GameStatFormValues> showGameStatDialog(String title, PlayerGameHistory source) {
        Dialog<GameStatFormValues> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(source == null ? "Добавить игровую запись" : "Изменить игровую запись");
        AppUiSupport.styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Save", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<Game> gameBox = new ComboBox<>(gameDB.getGames());
        configureGameComboBox(gameBox);
        if (source != null) {
            selectGame(gameBox, source.getIdGame());
            gameBox.setDisable(true);
        } else if (!gameBox.getItems().isEmpty()) {
            gameBox.getSelectionModel().selectFirst();
        }

        Spinner<Integer> pointsSpinner = statSpinner(source == null ? 0 : source.getPoints());
        Spinner<Integer> reboundsSpinner = statSpinner(source == null ? 0 : source.getRebounds());
        Spinner<Integer> assistsSpinner = statSpinner(source == null ? 0 : source.getAssists());
        Spinner<Integer> minutesSpinner = new Spinner<>();
        minutesSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                0,
                60,
                source == null ? 0 : Math.max(0, Math.min(60, source.getMinutesPlayed()))
        ));

        GridPane grid = createDialogGrid();
        grid.add(new Label("Матч"), 0, 0);
        grid.add(gameBox, 1, 0);
        grid.add(new Label("PTS"), 0, 1);
        grid.add(pointsSpinner, 1, 1);
        grid.add(new Label("REB"), 0, 2);
        grid.add(reboundsSpinner, 1, 2);
        grid.add(new Label("AST"), 0, 3);
        grid.add(assistsSpinner, 1, 3);
        grid.add(new Label("MIN"), 0, 4);
        grid.add(minutesSpinner, 1, 4);
        GridPane.setHgrow(gameBox, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (gameBox.getValue() == null) {
                showAlert(Alert.AlertType.WARNING, "Проверьте данные", "Выберите матч.");
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                return new GameStatFormValues(
                        gameBox.getValue().getId_game(),
                        pointsSpinner.getValue(),
                        reboundsSpinner.getValue(),
                        assistsSpinner.getValue(),
                        minutesSpinner.getValue()
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private Spinner<Integer> statSpinner(int initialValue) {
        Spinner<Integer> spinner = new Spinner<>();
        spinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 200, Math.max(0, initialValue)));
        return spinner;
    }

    private GridPane createDialogGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        return grid;
    }

    private String validatePlayerForm(TextField nameField, ComboBox<String> positionBox, ComboBox<Team> teamBox) {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            return "Введите имя игрока.";
        }
        if (name.length() > 50) {
            return "Имя игрока должно быть не длиннее 50 символов.";
        }
        if (positionBox.getValue() == null || positionBox.getValue().trim().isEmpty()) {
            return "Выберите позицию.";
        }
        if (teamBox.getValue() == null) {
            return "Выберите команду.";
        }
        return null;
    }

    private void configureTeamComboBox(ComboBox<Team> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Team value) {
                return value == null ? "" : value.getCity() + " " + value.getTeam_name();
            }

            @Override
            public Team fromString(String string) {
                return null;
            }
        });
        comboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Team value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : value.getCity() + " " + value.getTeam_name());
            }
        });
    }

    private void configureGameComboBox(ComboBox<Game> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Game value) {
                return value == null ? "" : value.getGame_date() + " | " + value.getMatchup();
            }

            @Override
            public Game fromString(String string) {
                return null;
            }
        });
        comboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Game value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : value.getGame_date() + " | " + value.getMatchup());
            }
        });
    }

    private void selectTeam(ComboBox<Team> comboBox, int teamId) {
        for (Team availableTeam : comboBox.getItems()) {
            if (availableTeam.getTeam_id() == teamId) {
                comboBox.setValue(availableTeam);
                return;
            }
        }
    }

    private void selectGame(ComboBox<Game> comboBox, int gameId) {
        for (Game game : comboBox.getItems()) {
            if (game.getId_game() == gameId) {
                comboBox.setValue(game);
                return;
            }
        }
    }

    private void handleSaveResult(boolean success, String successMessage, String errorMessage) {
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", errorMessage);
            return;
        }

        refreshPlayer();
        showAlert(Alert.AlertType.INFORMATION, "Готово", successMessage);
    }

    private boolean savePlayerPhoto(File photoFile, int playerId, String playerName) {
        if (photoFile == null) {
            return true;
        }

        try {
            PlayerPhotoSupport.savePhoto(photoFile, playerId, playerName);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private record PlayerFormValues(String name, int age, String position, int teamId, File photoFile) {
    }

    private record GameStatFormValues(int gameId, int points, int rebounds, int assists, int minutesPlayed) {
    }
}
