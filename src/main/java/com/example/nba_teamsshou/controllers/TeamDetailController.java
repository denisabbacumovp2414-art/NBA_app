package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.CompetitionDB;
import com.example.nba_teamsshou.db.TeamDB;
import com.example.nba_teamsshou.models.Competition;
import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.models.TeamGameRow;
import com.example.nba_teamsshou.models.TeamRosterRow;
import com.example.nba_teamsshou.models.TeamSeasonStats;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.PlayerPhotoSupport;
import com.example.nba_teamsshou.ui.TeamLogoSupport;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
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
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Контроллер карточки команды: состав, история, ближайшие игры и формы управления игроками/матчами.
 */
public class TeamDetailController {
    // Константы формы матча: домашняя/гостевая сторона, статусы и допустимый горизонт дат.
    private static final String SIDE_HOME = "Дома";
    private static final String SIDE_AWAY = "В гостях";
    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_FINISHED = "FINISHED";
    private static final String STATUS_CANCELLED = "CANCELLED";
    private static final int MAX_GAME_MONTHS_AHEAD = 3;

    // Визуальные элементы карточки команды, состава и таблиц матчей.
    @FXML
    private ImageView teamLogoImageView;
    @FXML
    private StackPane teamLogoFallbackPane;
    @FXML
    private Label teamLogoInitialsLabel;
    @FXML
    private Label teamLogoNameLabel;
    @FXML
    private Label teamTitleLabel;
    @FXML
    private Label teamArenaLabel;
    @FXML
    private Label teamRecordLabel;
    @FXML
    private Label teamAverageLabel;
    @FXML
    private TableView<TeamRosterRow> rosterTable;
    @FXML
    private TableColumn<TeamRosterRow, String> rosterNameColumn;
    @FXML
    private TableColumn<TeamRosterRow, Integer> rosterAgeColumn;
    @FXML
    private TableColumn<TeamRosterRow, String> rosterPositionColumn;
    @FXML
    private TableView<TeamGameRow> historyTable;
    @FXML
    private TableColumn<TeamGameRow, String> historyDateColumn;
    @FXML
    private TableColumn<TeamGameRow, String> historyOpponentColumn;
    @FXML
    private TableColumn<TeamGameRow, String> historyHomeAwayColumn;
    @FXML
    private TableColumn<TeamGameRow, String> historyScoreColumn;
    @FXML
    private TableColumn<TeamGameRow, String> historyResultColumn;
    @FXML
    private TableView<TeamGameRow> upcomingTable;
    @FXML
    private TableColumn<TeamGameRow, String> upcomingDateColumn;
    @FXML
    private TableColumn<TeamGameRow, String> upcomingOpponentColumn;
    @FXML
    private TableColumn<TeamGameRow, String> upcomingCourtColumn;
    @FXML
    private TableColumn<TeamGameRow, String> upcomingCompetitionColumn;

    // TeamDB управляет составом/матчами, CompetitionDB дает список соревнований для формы.
    private final TeamDB teamDB = new TeamDB();
    private final CompetitionDB competitionDB = new CompetitionDB();
    private Team team;

    @FXML
    private void initialize() {
        configureTables();
    }

    /**
     * Получает выбранную команду из каталога и загружает ее детальную карточку.
     */
    public void setTeam(Team team) {
        this.team = team;
        refreshTeam();
    }

    // Настраивает таблицы состава, сыгранных матчей и будущих матчей.
    private void configureTables() {
        rosterNameColumn.setCellValueFactory(new PropertyValueFactory<>("namePlayers"));
        rosterAgeColumn.setCellValueFactory(new PropertyValueFactory<>("age"));
        rosterPositionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));

        historyDateColumn.setCellValueFactory(new PropertyValueFactory<>("gameDate"));
        historyOpponentColumn.setCellValueFactory(new PropertyValueFactory<>("opponentName"));
        historyHomeAwayColumn.setCellValueFactory(new PropertyValueFactory<>("homeAway"));
        historyScoreColumn.setCellValueFactory(new PropertyValueFactory<>("scoreText"));
        historyResultColumn.setCellValueFactory(new PropertyValueFactory<>("result"));

        upcomingDateColumn.setCellValueFactory(new PropertyValueFactory<>("gameDate"));
        upcomingOpponentColumn.setCellValueFactory(new PropertyValueFactory<>("opponentName"));
        upcomingCourtColumn.setCellValueFactory(new PropertyValueFactory<>("court"));
        upcomingCompetitionColumn.setCellValueFactory(new PropertyValueFactory<>("competitionName"));

        historyTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedGame) -> {
            if (selectedGame != null) {
                upcomingTable.getSelectionModel().clearSelection();
            }
        });
        upcomingTable.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, selectedGame) -> {
            if (selectedGame != null) {
                historyTable.getSelectionModel().clearSelection();
            }
        });
    }

    // Перезагружает данные команды, статистику сезона, состав и матчи.
    private void refreshTeam() {
        if (team == null) {
            return;
        }

        teamTitleLabel.setText(formatTeam(team));
        teamArenaLabel.setText(valueOrDash(team.getArena()));
        TeamLogoSupport.applyLargeLogo(team, teamLogoImageView, teamLogoFallbackPane, teamLogoInitialsLabel, teamLogoNameLabel);
        rosterTable.setItems(teamDB.getRoster(team.getTeam_id()));
        historyTable.setItems(teamDB.getTeamGames(team.getTeam_id(), STATUS_FINISHED));
        upcomingTable.setItems(teamDB.getTeamGames(team.getTeam_id(), STATUS_SCHEDULED));

        TeamSeasonStats stats = teamDB.getSeasonStats(team.getTeam_id());
        if (stats == null) {
            teamRecordLabel.setText("0 W - 0 L");
            teamAverageLabel.setText("0.0 PF / 0.0 PA");
            return;
        }

        teamRecordLabel.setText(stats.getWins() + " W - " + stats.getLosses() + " L");
        teamAverageLabel.setText(String.format("%.1f PF / %.1f PA",
                stats.getAvgPointsFor(),
                stats.getAvgPointsAgainst()));
    }

    @FXML
    private void handleAddPlayer() {
        if (team == null) {
            return;
        }

        Optional<PlayerFormValues> result = showPlayerDialog("Add player", null);
        result.ifPresent(values -> {
            int newPlayerId = teamDB.addPlayerAndReturnId(team.getTeam_id(), values.name(), values.age(), values.position());
            boolean saved = newPlayerId > 0;
            boolean photoSaved = !saved || savePlayerPhoto(values.photoFile(), newPlayerId, values.name());
            handleSaveResult(
                    saved,
                    photoSaved ? "Игрок добавлен" : "Игрок добавлен, но фото не удалось сохранить",
                    "Не удалось добавить игрока"
            );
        });
    }

    @FXML
    private void handleEditPlayer() {
        TeamRosterRow player = rosterTable.getSelectionModel().getSelectedItem();
        if (player == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите игрока", "Сначала выберите игрока в таблице состава.");
            return;
        }

        Optional<PlayerFormValues> result = showPlayerDialog("Edit player", player);
        result.ifPresent(values -> {
            boolean saved = teamDB.updatePlayer(player.getPlayerId(), values.name(), values.age(), values.position());
            boolean photoSaved = !saved || savePlayerPhoto(values.photoFile(), player.getPlayerId(), values.name());
            handleSaveResult(
                    saved,
                    photoSaved ? "Игрок изменен" : "Игрок изменен, но фото не удалось сохранить",
                    "Не удалось изменить игрока"
            );
        });
    }

    @FXML
    private void handleDeletePlayer() {
        TeamRosterRow player = rosterTable.getSelectionModel().getSelectedItem();
        if (player == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите игрока", "Сначала выберите игрока в таблице состава.");
            return;
        }

        if (!confirm("Delete player", "Удалить игрока " + player.getNamePlayers() + "?")) {
            return;
        }

        boolean deleted = teamDB.deletePlayer(player.getPlayerId());
        handleSaveResult(deleted, "Игрок удален", "Не удалось удалить игрока");
    }

    @FXML
    private void handleAddMatch() {
        if (team == null) {
            return;
        }

        Optional<GameFormValues> result = showGameDialog("Add match", null);
        result.ifPresent(values -> {
            boolean saved = teamDB.addGame(
                    team.getTeam_id(),
                    values.opponentTeamId(),
                    values.selectedTeamHome(),
                    values.competitionId(),
                    values.gameDate(),
                    values.gameTime(),
                    values.court(),
                    values.status(),
                    values.season(),
                    values.homeScore(),
                    values.awayScore()
            );
            handleSaveResult(saved, "Матч добавлен", "Не удалось добавить матч");
        });
    }

    @FXML
    private void handleEditMatch() {
        TeamGameRow selectedGameRow = getSelectedGameRow();
        if (selectedGameRow == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите матч", "Сначала выберите матч в истории или будущих матчах.");
            return;
        }

        Game game = teamDB.getGame(selectedGameRow.getIdGame());
        if (game == null) {
            showAlert(Alert.AlertType.ERROR, "Матч не найден", "Не удалось загрузить данные выбранного матча.");
            return;
        }

        Optional<GameFormValues> result = showGameDialog("Edit match", game);
        result.ifPresent(values -> {
            boolean saved = teamDB.updateGame(
                    game.getId_game(),
                    team.getTeam_id(),
                    values.opponentTeamId(),
                    values.selectedTeamHome(),
                    values.competitionId(),
                    values.gameDate(),
                    values.gameTime(),
                    values.court(),
                    values.status(),
                    values.season(),
                    values.homeScore(),
                    values.awayScore()
            );
            handleSaveResult(saved, "Матч изменен", "Не удалось изменить матч");
        });
    }

    @FXML
    private void handleDeleteMatch() {
        TeamGameRow selectedGameRow = getSelectedGameRow();
        if (selectedGameRow == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите матч", "Сначала выберите матч в истории или будущих матчах.");
            return;
        }

        if (!confirm("Delete match", "Удалить матч против " + selectedGameRow.getOpponentName() + "?")) {
            return;
        }

        boolean deleted = teamDB.deleteGame(selectedGameRow.getIdGame());
        handleSaveResult(deleted, "Матч удален", "Не удалось удалить матч");
    }

    // Диалог добавления/редактирования игрока внутри выбранной команды.
    private Optional<PlayerFormValues> showPlayerDialog(String title, TeamRosterRow player) {
        Dialog<PlayerFormValues> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(player == null ? "Добавить игрока" : "Изменить игрока");
        AppUiSupport.styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Save", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Имя игрока");
        Spinner<Integer> ageSpinner = new Spinner<>();
        ComboBox<String> positionBox = new ComboBox<>();
        positionBox.getItems().addAll("PG", "SG", "SF", "PF", "C", "G", "F");

        if (player == null) {
            ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(16, 60, 25));
            positionBox.setValue("PG");
        } else {
            nameField.setText(player.getNamePlayers());
            int age = Math.max(16, Math.min(60, player.getAge()));
            ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(16, 60, age));
            if (!positionBox.getItems().contains(player.getPosition())) {
                positionBox.getItems().add(player.getPosition());
            }
            positionBox.setValue(player.getPosition());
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
        grid.add(new Label("Фото"), 0, 3);
        grid.add(photoBox, 1, 3);
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(photoBox, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String error = validatePlayerForm(nameField, positionBox);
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
                        selectedPhotoFile[0]
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }

    // Диалог создания/редактирования матча с проверкой статуса, даты, соперника и счета.
    private Optional<GameFormValues> showGameDialog(String title, Game game) {
        Dialog<GameFormValues> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(game == null ? "Добавить матч" : "Изменить матч");
        AppUiSupport.styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Save", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        ComboBox<Team> opponentBox = new ComboBox<>(getOpponentTeams(team.getTeam_id()));
        configureTeamComboBox(opponentBox);
        ComboBox<String> sideBox = new ComboBox<>();
        sideBox.getItems().addAll(SIDE_HOME, SIDE_AWAY);
        ComboBox<Competition> competitionBox = new ComboBox<>(competitionDB.getCompetitions());
        configureCompetitionComboBox(competitionBox);
        DatePicker datePicker = new DatePicker(LocalDate.now());
        restrictGameDatePicker(datePicker);
        TextField timeField = new TextField("20:00");
        TextField courtField = new TextField(team.getArena() == null ? "" : team.getArena());
        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll(STATUS_SCHEDULED, STATUS_FINISHED, STATUS_CANCELLED);
        TextField homeScoreField = new TextField();
        TextField awayScoreField = new TextField();
        TextField seasonField = new TextField("2025-2026");

        if (!opponentBox.getItems().isEmpty()) {
            opponentBox.getSelectionModel().selectFirst();
        }
        if (!competitionBox.getItems().isEmpty()) {
            competitionBox.getSelectionModel().selectFirst();
        }
        sideBox.setValue(SIDE_HOME);
        statusBox.setValue(STATUS_SCHEDULED);

        if (game != null) {
            boolean selectedTeamHome = game.getTeam1_id() == team.getTeam_id();
            sideBox.setValue(selectedTeamHome ? SIDE_HOME : SIDE_AWAY);
            selectTeam(opponentBox, selectedTeamHome ? game.getTeam2_id() : game.getTeam1_id());
            selectCompetition(competitionBox, game.getId_competition());
            datePicker.setValue(parseDateOrToday(game.getGame_date()));
            timeField.setText(formatTime(game.getGame_time()));
            courtField.setText(game.getCourt() == null ? "" : game.getCourt());
            statusBox.setValue(game.getStatus());
            seasonField.setText(game.getSeason());
            homeScoreField.setText(game.getHome_score() == null ? "" : String.valueOf(game.getHome_score()));
            awayScoreField.setText(game.getAway_score() == null ? "" : String.valueOf(game.getAway_score()));
        }

        updateScoreFields(statusBox.getValue(), homeScoreField, awayScoreField);
        statusBox.valueProperty().addListener((observable, oldValue, newValue) ->
                updateScoreFields(newValue, homeScoreField, awayScoreField));

        GridPane grid = createDialogGrid();
        grid.add(new Label("Соперник"), 0, 0);
        grid.add(opponentBox, 1, 0);
        grid.add(new Label("Команда играет"), 0, 1);
        grid.add(sideBox, 1, 1);
        grid.add(new Label("Турнир"), 0, 2);
        grid.add(competitionBox, 1, 2);
        grid.add(new Label("Дата"), 0, 3);
        grid.add(datePicker, 1, 3);
        grid.add(new Label("Время"), 0, 4);
        grid.add(timeField, 1, 4);
        grid.add(new Label("Площадка"), 0, 5);
        grid.add(courtField, 1, 5);
        grid.add(new Label("Статус"), 0, 6);
        grid.add(statusBox, 1, 6);
        grid.add(new Label("Очки хозяев"), 0, 7);
        grid.add(homeScoreField, 1, 7);
        grid.add(new Label("Очки гостей"), 0, 8);
        grid.add(awayScoreField, 1, 8);
        grid.add(new Label("Сезон"), 0, 9);
        grid.add(seasonField, 1, 9);
        GridPane.setHgrow(opponentBox, Priority.ALWAYS);
        GridPane.setHgrow(competitionBox, Priority.ALWAYS);
        GridPane.setHgrow(courtField, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String error = validateGameForm(opponentBox, competitionBox, datePicker, timeField, courtField,
                    statusBox, homeScoreField, awayScoreField, seasonField);
            if (error != null) {
                showAlert(Alert.AlertType.WARNING, "Проверьте данные", error);
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                boolean selectedTeamHome = SIDE_HOME.equals(sideBox.getValue());
                String status = statusBox.getValue();
                return new GameFormValues(
                        opponentBox.getValue().getTeam_id(),
                        selectedTeamHome,
                        competitionBox.getValue().getId_competition(),
                        datePicker.getValue(),
                        parseTime(timeField.getText()),
                        courtField.getText().trim(),
                        status,
                        seasonField.getText().trim(),
                        parseScoreForStatus(homeScoreField, status),
                        parseScoreForStatus(awayScoreField, status)
                );
            }
            return null;
        });

        return dialog.showAndWait();
    }

    private GridPane createDialogGrid() {
        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setPadding(new Insets(12));
        return grid;
    }

    private void restrictGameDatePicker(DatePicker datePicker) {
        LocalDate maxDate = getMaxAllowedGameDate();
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(maxDate));
            }
        });
    }

    private String validatePlayerForm(TextField nameField, ComboBox<String> positionBox) {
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
        if (positionBox.getValue().length() > 20) {
            return "Позиция должна быть не длиннее 20 символов.";
        }
        return null;
    }

    private String validateGameForm(
            ComboBox<Team> opponentBox,
            ComboBox<Competition> competitionBox,
            DatePicker datePicker,
            TextField timeField,
            TextField courtField,
            ComboBox<String> statusBox,
            TextField homeScoreField,
            TextField awayScoreField,
            TextField seasonField
    ) {
        if (opponentBox.getValue() == null) {
            return "Выберите соперника.";
        }
        if (competitionBox.getValue() == null) {
            return "Выберите турнир.";
        }
        if (datePicker.getValue() == null) {
            return "Выберите дату матча.";
        }
        LocalDate maxGameDate = getMaxAllowedGameDate();
        if (datePicker.getValue().isAfter(maxGameDate)) {
            return "Дата матча не может быть позже " + maxGameDate + ". Максимум на 3 месяца вперед.";
        }
        try {
            parseTime(timeField.getText());
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
        String court = courtField.getText() == null ? "" : courtField.getText().trim();
        if (court.isEmpty()) {
            return "Введите площадку.";
        }
        if (court.length() > 100) {
            return "Площадка должна быть не длиннее 100 символов.";
        }
        if (statusBox.getValue() == null) {
            return "Выберите статус матча.";
        }
        String season = seasonField.getText() == null ? "" : seasonField.getText().trim();
        if (season.isEmpty()) {
            return "Введите сезон.";
        }
        if (season.length() > 20) {
            return "Сезон должен быть не длиннее 20 символов.";
        }
        if (STATUS_FINISHED.equals(statusBox.getValue())) {
            try {
                parseScoreForStatus(homeScoreField, statusBox.getValue());
                parseScoreForStatus(awayScoreField, statusBox.getValue());
            } catch (IllegalArgumentException e) {
                return e.getMessage();
            }
        }
        return null;
    }

    private void updateScoreFields(String status, TextField homeScoreField, TextField awayScoreField) {
        boolean finished = STATUS_FINISHED.equals(status);
        homeScoreField.setDisable(!finished);
        awayScoreField.setDisable(!finished);
        if (!finished) {
            homeScoreField.clear();
            awayScoreField.clear();
        }
    }

    private ObservableList<Team> getOpponentTeams(int selectedTeamId) {
        ObservableList<Team> opponents = FXCollections.observableArrayList();
        for (Team availableTeam : teamDB.getTeams()) {
            if (availableTeam.getTeam_id() != selectedTeamId) {
                opponents.add(availableTeam);
            }
        }
        return opponents;
    }

    private void configureTeamComboBox(ComboBox<Team> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Team value) {
                return value == null ? "" : formatTeam(value);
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
                setText(empty || value == null ? null : formatTeam(value));
            }
        });
    }

    private void configureCompetitionComboBox(ComboBox<Competition> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(Competition value) {
                return value == null ? "" : value.getNamec();
            }

            @Override
            public Competition fromString(String string) {
                return null;
            }
        });
        comboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Competition value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : value.getNamec());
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

    private void selectCompetition(ComboBox<Competition> comboBox, int competitionId) {
        for (Competition competition : comboBox.getItems()) {
            if (competition.getId_competition() == competitionId) {
                comboBox.setValue(competition);
                return;
            }
        }
    }

    private LocalDate parseDateOrToday(String value) {
        try {
            return LocalDate.parse(value);
        } catch (Exception e) {
            return LocalDate.now();
        }
    }

    private LocalDate getMaxAllowedGameDate() {
        return LocalDate.now().plusMonths(MAX_GAME_MONTHS_AHEAD);
    }

    private LocalTime parseTime(String value) {
        String text = value == null ? "" : value.trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Введите время матча.");
        }
        try {
            return LocalTime.parse(text);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Введите время в формате HH:mm, например 20:30.");
        }
    }

    private String formatTime(String value) {
        try {
            LocalTime time = LocalTime.parse(value);
            return String.format("%02d:%02d", time.getHour(), time.getMinute());
        } catch (Exception e) {
            return "20:00";
        }
    }

    private Integer parseScoreForStatus(TextField scoreField, String status) {
        if (!STATUS_FINISHED.equals(status)) {
            return null;
        }

        String text = scoreField.getText() == null ? "" : scoreField.getText().trim();
        if (text.isEmpty()) {
            throw new IllegalArgumentException("Для завершенного матча нужно заполнить оба счета.");
        }

        try {
            int score = Integer.parseInt(text);
            if (score < 0) {
                throw new NumberFormatException("Score cannot be negative");
            }
            return score;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Счет должен быть целым числом 0 или больше.");
        }
    }

    private TeamGameRow getSelectedGameRow() {
        TeamGameRow historyGame = historyTable.getSelectionModel().getSelectedItem();
        TeamGameRow upcomingGame = upcomingTable.getSelectionModel().getSelectedItem();
        return upcomingGame != null ? upcomingGame : historyGame;
    }

    private void handleSaveResult(boolean success, String successMessage, String errorMessage) {
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", errorMessage);
            return;
        }

        refreshTeam();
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

    private String formatTeam(Team value) {
        String city = valueOrDash(value.getCity());
        String name = valueOrDash(value.getTeam_name());
        if ("-".equals(city)) {
            return name;
        }
        if ("-".equals(name)) {
            return city;
        }
        return city + " " + name;
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private record PlayerFormValues(String name, int age, String position, File photoFile) {
    }

    private record GameFormValues(
            int opponentTeamId,
            boolean selectedTeamHome,
            int competitionId,
            LocalDate gameDate,
            LocalTime gameTime,
            String court,
            String status,
            String season,
            Integer homeScore,
            Integer awayScore
    ) {
    }
}
