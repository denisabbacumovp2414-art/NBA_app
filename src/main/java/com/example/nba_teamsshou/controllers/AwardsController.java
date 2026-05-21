package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.AwardsDB;
import com.example.nba_teamsshou.db.PlayersDB;
import com.example.nba_teamsshou.db.TeamDB;
import com.example.nba_teamsshou.models.Award;
import com.example.nba_teamsshou.models.PlayerCareerStats;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.AwardTrophySupport;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

/**
 * Контроллер каталога наград: показывает таблицу, фильтрует записи и обрабатывает CRUD-операции.
 */
public class AwardsController {
    // Тексты фильтров и ограничения, используемые формой добавления/редактирования награды.
    private static final String FILTER_ALL = "Все";
    private static final String FILTER_PLAYERS = "Игроки";
    private static final String FILTER_TEAMS = "Команды";
    private static final String AWARD_TYPE_PLAYER_TEXT = "Игрок";
    private static final String AWARD_TYPE_TEAM_TEXT = "Команда";
    private static final int MAX_AWARD_MONTHS_AHEAD = 3;

    // Связанные с Awards-view.fxml элементы таблицы, поиска и фильтра.
    @FXML
    private TextField awardSearchField;
    @FXML
    private ComboBox<String> awardTypeFilter;
    @FXML
    private TableView<Award> awardsTable;
    @FXML
    private TableColumn<Award, Award> awardTrophyColumn;
    @FXML
    private TableColumn<Award, String> awardNameColumn;
    @FXML
    private TableColumn<Award, String> awardTypeColumn;
    @FXML
    private TableColumn<Award, String> recipientColumn;
    @FXML
    private TableColumn<Award, String> recipientMetaColumn;
    @FXML
    private TableColumn<Award, String> seasonColumn;
    @FXML
    private TableColumn<Award, String> awardDateColumn;
    @FXML
    private TableColumn<Award, String> awardDescriptionColumn;

    private static final double ROW_HEIGHT = 72;
    private static final double TABLE_HEADER_HEIGHT = 36;
    private static final double MAX_TABLE_HEIGHT = 820;

    // Сервисы БД нужны для наград и выбора получателей из игроков/команд.
    private final AwardsDB awardsDB = new AwardsDB();
    private final PlayersDB playersDB = new PlayersDB();
    private final TeamDB teamDB = new TeamDB();
    private FilteredList<Award> filteredAwards;

    @FXML
    private void initialize() {
        configureTable();
        configureFilters();
        loadAwards();
    }

    // Настраивает реакцию поиска и выпадающего фильтра на изменение значений.
    private void configureFilters() {
        awardTypeFilter.setItems(FXCollections.observableArrayList(FILTER_ALL, FILTER_PLAYERS, FILTER_TEAMS));
        awardTypeFilter.getSelectionModel().selectFirst();
        awardSearchField.textProperty().addListener((observable, oldValue, newValue) -> applyFilter());
        awardTypeFilter.valueProperty().addListener((observable, oldValue, newValue) -> applyFilter());
    }

    // Описывает столбцы таблицы и двойной клик по строке для открытия деталей.
    private void configureTable() {
        awardTrophyColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        awardTrophyColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Award award, boolean empty) {
                super.updateItem(award, empty);
                setGraphic(empty || award == null ? null : AwardTrophySupport.createCompactTrophy(award));
            }
        });

        awardNameColumn.setCellValueFactory(new PropertyValueFactory<>("awardName"));
        awardTypeColumn.setCellValueFactory(new PropertyValueFactory<>("awardTypeText"));
        recipientColumn.setCellValueFactory(new PropertyValueFactory<>("recipientName"));
        recipientMetaColumn.setCellValueFactory(new PropertyValueFactory<>("recipientMeta"));
        seasonColumn.setCellValueFactory(new PropertyValueFactory<>("season"));
        awardDateColumn.setCellValueFactory(new PropertyValueFactory<>("awardDateText"));
        awardDescriptionColumn.setCellValueFactory(new PropertyValueFactory<>("descriptionText"));

        awardsTable.setFixedCellSize(ROW_HEIGHT);
        awardsTable.setMinHeight(0);
        awardsTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        awardsTable.setRowFactory(table -> {
            TableRow<Award> row = new TableRow<>();
            row.getStyleClass().add("clickableAwardRow");
            row.setOnMouseClicked(event -> {
                Award selectedAward = row.getItem();
                if (event.getClickCount() == 2 && !row.isEmpty() && selectedAward != null) {
                    openAwardDetails(selectedAward);
                }
            });
            return row;
        });
    }

    // Загружает награды из БД и оборачивает список в FilteredList для поиска.
    private void loadAwards() {
        ObservableList<Award> awards = awardsDB.getAwards();
        filteredAwards = new FilteredList<>(awards, award -> true);
        filteredAwards.addListener((ListChangeListener<Award>) change -> updateTableHeight(filteredAwards.size()));

        awardsTable.setItems(filteredAwards);
        applyFilter();
        updateTableHeight(filteredAwards.size());
    }

    // Применяет одновременно текстовый поиск и фильтр по типу награды.
    private void applyFilter() {
        if (filteredAwards == null) {
            return;
        }

        String search = awardSearchField.getText() == null ? "" : awardSearchField.getText().toLowerCase();
        String typeFilter = awardTypeFilter.getValue();

        filteredAwards.setPredicate(award -> {
            boolean matchesSearch = contains(award.getAwardName(), search)
                    || contains(award.getRecipientName(), search)
                    || contains(award.getRecipientMeta(), search)
                    || contains(award.getSeason(), search)
                    || contains(award.getDescription(), search);
            boolean matchesType = FILTER_ALL.equals(typeFilter)
                    || (FILTER_PLAYERS.equals(typeFilter) && "PLAYER".equals(award.getAwardType()))
                    || (FILTER_TEAMS.equals(typeFilter) && "TEAM".equals(award.getAwardType()));
            return matchesSearch && matchesType;
        });
    }

    private void updateTableHeight(int rowCount) {
        double height = TABLE_HEADER_HEIGHT + Math.max(1, rowCount) * ROW_HEIGHT + 2;
        double cappedHeight = Math.min(height, MAX_TABLE_HEIGHT);
        awardsTable.setPrefHeight(cappedHeight);
        awardsTable.setMaxHeight(cappedHeight);
    }

    @FXML
    private void handleAddAward() {
        Optional<AwardFormValues> result = showAwardDialog("Add award", null);
        result.ifPresent(values -> {
            boolean saved = awardsDB.addAward(
                    values.awardName(),
                    values.awardType(),
                    values.season(),
                    values.recipientId(),
                    values.awardDate(),
                    values.description()
            );
            handleSaveResult(saved, "Награда добавлена.", "Не удалось добавить награду.");
        });
    }

    @FXML
    private void handleEditAward() {
        Award selectedAward = awardsTable.getSelectionModel().getSelectedItem();
        if (selectedAward == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите награду", "Сначала выберите награду в таблице.");
            return;
        }

        Optional<AwardFormValues> result = showAwardDialog("Edit award", selectedAward);
        result.ifPresent(values -> {
            boolean saved = awardsDB.updateAward(
                    selectedAward.getAwardId(),
                    values.awardName(),
                    values.awardType(),
                    values.season(),
                    values.recipientId(),
                    values.awardDate(),
                    values.description()
            );
            handleSaveResult(saved, "Награда изменена.", "Не удалось изменить награду.");
        });
    }

    @FXML
    private void handleDeleteAward() {
        Award selectedAward = awardsTable.getSelectionModel().getSelectedItem();
        if (selectedAward == null) {
            showAlert(Alert.AlertType.WARNING, "Выберите награду", "Сначала выберите награду в таблице.");
            return;
        }

        if (!confirm("Delete award", "Удалить награду " + selectedAward.getAwardName() + "?")) {
            return;
        }

        boolean deleted = awardsDB.deleteAward(selectedAward.getAwardId());
        handleSaveResult(deleted, "Награда удалена.", "Не удалось удалить награду.");
    }

    // Собирает диалог добавления/редактирования и возвращает введенные данные после валидации.
    private Optional<AwardFormValues> showAwardDialog(String title, Award source) {
        Dialog<AwardFormValues> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.setHeaderText(source == null ? "Добавить награду" : "Изменить награду");
        AppUiSupport.styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Save", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField(source == null ? "" : valueOrEmpty(source.getAwardName()));
        nameField.setPromptText("Название награды");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll(AWARD_TYPE_PLAYER_TEXT, AWARD_TYPE_TEAM_TEXT);
        typeBox.setValue(source != null && "TEAM".equals(source.getAwardType())
                ? AWARD_TYPE_TEAM_TEXT
                : AWARD_TYPE_PLAYER_TEXT);

        ComboBox<RecipientOption> recipientBox = new ComboBox<>();
        configureRecipientComboBox(recipientBox);
        updateRecipients(typeBox.getValue(), recipientBox, source);
        typeBox.valueProperty().addListener((observable, oldValue, newValue) ->
                updateRecipients(newValue, recipientBox, null));

        TextField seasonField = new TextField(source == null ? "2025-2026" : valueOrEmpty(source.getSeason()));
        seasonField.setPromptText("2025-2026");

        DatePicker datePicker = new DatePicker(source == null ? LocalDate.now() : parseDateOrNull(source.getAwardDate()));
        restrictAwardDatePicker(datePicker);

        TextArea descriptionArea = new TextArea(source == null ? "" : valueOrEmpty(source.getDescription()));
        descriptionArea.setPromptText("Описание");
        descriptionArea.setPrefRowCount(3);
        descriptionArea.setWrapText(true);

        GridPane grid = createDialogGrid();
        grid.add(new Label("Награда"), 0, 0);
        grid.add(nameField, 1, 0);
        grid.add(new Label("Тип"), 0, 1);
        grid.add(typeBox, 1, 1);
        grid.add(new Label("Получатель"), 0, 2);
        grid.add(recipientBox, 1, 2);
        grid.add(new Label("Сезон"), 0, 3);
        grid.add(seasonField, 1, 3);
        grid.add(new Label("Дата"), 0, 4);
        grid.add(datePicker, 1, 4);
        grid.add(new Label("Описание"), 0, 5);
        grid.add(descriptionArea, 1, 5);
        GridPane.setHgrow(nameField, Priority.ALWAYS);
        GridPane.setHgrow(typeBox, Priority.ALWAYS);
        GridPane.setHgrow(recipientBox, Priority.ALWAYS);
        GridPane.setHgrow(seasonField, Priority.ALWAYS);
        GridPane.setHgrow(datePicker, Priority.ALWAYS);
        GridPane.setHgrow(descriptionArea, Priority.ALWAYS);
        dialog.getDialogPane().setContent(grid);

        Button saveButton = (Button) dialog.getDialogPane().lookupButton(saveButtonType);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            String error = validateAwardForm(nameField, typeBox, recipientBox, seasonField, datePicker, descriptionArea);
            if (error != null) {
                showAlert(Alert.AlertType.WARNING, "Проверьте данные", error);
                event.consume();
            }
        });

        dialog.setResultConverter(button -> {
            if (button == saveButtonType) {
                return new AwardFormValues(
                        nameField.getText().trim(),
                        toAwardType(typeBox.getValue()),
                        seasonField.getText().trim(),
                        recipientBox.getValue().id(),
                        datePicker.getValue(),
                        nullIfBlank(descriptionArea.getText())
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

    private void restrictAwardDatePicker(DatePicker datePicker) {
        LocalDate maxDate = getMaxAllowedAwardDate();
        datePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);
                setDisable(empty || date.isAfter(maxDate));
            }
        });
    }

    // Настраивает отображение получателей так, чтобы в списке было видно имя и команда/город.
    private void configureRecipientComboBox(ComboBox<RecipientOption> comboBox) {
        comboBox.setConverter(new StringConverter<>() {
            @Override
            public String toString(RecipientOption value) {
                return value == null ? "" : value.name();
            }

            @Override
            public RecipientOption fromString(String string) {
                return null;
            }
        });
        comboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(RecipientOption value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null : value.name());
            }
        });
    }

    private void updateRecipients(String typeText, ComboBox<RecipientOption> recipientBox, Award source) {
        String awardType = toAwardType(typeText);
        ObservableList<RecipientOption> recipients = FXCollections.observableArrayList();

        if ("PLAYER".equals(awardType)) {
            for (PlayerCareerStats player : playersDB.getPlayerCareerStats()) {
                recipients.add(new RecipientOption("PLAYER", player.getPlayerId(), formatPlayer(player)));
            }
        } else {
            for (Team team : teamDB.getTeams()) {
                recipients.add(new RecipientOption("TEAM", team.getTeam_id(), formatTeam(team)));
            }
        }

        recipientBox.setItems(recipients);
        if (source != null && awardType.equals(source.getAwardType())) {
            selectRecipient(recipientBox, "PLAYER".equals(awardType) ? source.getPlayerId() : source.getTeamId());
        }
        if (recipientBox.getValue() == null && !recipientBox.getItems().isEmpty()) {
            recipientBox.getSelectionModel().selectFirst();
        }
    }

    private void selectRecipient(ComboBox<RecipientOption> recipientBox, Integer recipientId) {
        if (recipientId == null) {
            return;
        }

        for (RecipientOption recipient : recipientBox.getItems()) {
            if (recipient.id() == recipientId) {
                recipientBox.setValue(recipient);
                return;
            }
        }
    }

    // Проверяет обязательные поля и бизнес-ограничения перед сохранением в БД.
    private String validateAwardForm(
            TextField nameField,
            ComboBox<String> typeBox,
            ComboBox<RecipientOption> recipientBox,
            TextField seasonField,
            DatePicker datePicker,
            TextArea descriptionArea
    ) {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            return "Введите название награды.";
        }
        if (name.length() > 100) {
            return "Название награды должно быть не длиннее 100 символов.";
        }
        if (typeBox.getValue() == null) {
            return "Выберите тип награды.";
        }
        if (recipientBox.getValue() == null) {
            return "Выберите получателя награды.";
        }

        String season = seasonField.getText() == null ? "" : seasonField.getText().trim();
        if (season.isEmpty()) {
            return "Введите сезон.";
        }
        if (season.length() > 20) {
            return "Сезон должен быть не длиннее 20 символов.";
        }

        LocalDate awardDate = datePicker.getValue();
        LocalDate maxAwardDate = getMaxAllowedAwardDate();
        if (awardDate != null && awardDate.isAfter(maxAwardDate)) {
            return "Дата награды не может быть позже " + maxAwardDate + ". Максимум на 3 месяца вперед.";
        }

        String description = descriptionArea.getText() == null ? "" : descriptionArea.getText().trim();
        if (description.length() > 255) {
            return "Описание должно быть не длиннее 255 символов.";
        }
        return null;
    }

    private void handleSaveResult(boolean success, String successMessage, String errorMessage) {
        if (!success) {
            showAlert(Alert.AlertType.ERROR, "Ошибка", errorMessage);
            return;
        }

        loadAwards();
        showAlert(Alert.AlertType.INFORMATION, "Готово", successMessage);
    }

    // Открывает отдельное окно с подробной карточкой выбранной награды.
    private void openAwardDetails(Award award) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/nba_teamsshou/views/AwardDetail-view.fxml"
            ));
            Parent root = loader.load();
            AwardDetailController controller = loader.getController();
            controller.setAward(award);

            Scene scene = new Scene(root, 1040, 720);
            scene.getStylesheets().add(String.valueOf(getClass().getResource(
                    "/com/example/nba_teamsshou/css/style.css"
            )));

            Stage stage = new Stage();
            stage.setTitle(award.getAwardName());
            stage.setMinWidth(920);
            stage.setMinHeight(640);
            stage.setScene(scene);
            AppUiSupport.applyAppIcon(stage);
            Window owner = awardsTable.getScene() == null ? null : awardsTable.getScene().getWindow();
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Не удалось открыть окно награды.");
        }
    }

    private boolean contains(String value, String filter) {
        return value != null && value.toLowerCase().contains(filter);
    }

    private String toAwardType(String typeText) {
        return AWARD_TYPE_TEAM_TEXT.equals(typeText) ? "TEAM" : "PLAYER";
    }

    private String formatPlayer(PlayerCareerStats player) {
        String teamName = valueOrEmpty(player.getTeamName());
        if (teamName.isBlank()) {
            return valueOrEmpty(player.getNamePlayers());
        }
        return valueOrEmpty(player.getNamePlayers()) + " | " + teamName;
    }

    private String formatTeam(Team team) {
        String city = valueOrEmpty(team.getCity());
        String name = valueOrEmpty(team.getTeam_name());
        if (city.isBlank()) {
            return name;
        }
        if (name.isBlank()) {
            return city;
        }
        return city + " " + name;
    }

    private LocalDate parseDateOrNull(String value) {
        try {
            return value == null || value.isBlank() || "null".equals(value) ? null : LocalDate.parse(value);
        } catch (Exception e) {
            return null;
        }
    }

    private LocalDate getMaxAllowedAwardDate() {
        return LocalDate.now().plusMonths(MAX_AWARD_MONTHS_AHEAD);
    }

    private String valueOrEmpty(String value) {
        return value == null || "null".equals(value) ? "" : value;
    }

    private String nullIfBlank(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private boolean confirm(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        return alert.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private void showAlert(String message) {
        showAlert(Alert.AlertType.ERROR, "Ошибка", message);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }

    private record RecipientOption(String type, int id, String name) {
    }

    private record AwardFormValues(
            String awardName,
            String awardType,
            String season,
            int recipientId,
            LocalDate awardDate,
            String description
    ) {
    }
}
