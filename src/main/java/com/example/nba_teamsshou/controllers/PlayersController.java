package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.PlayersDB;
import com.example.nba_teamsshou.db.TeamDB;
import com.example.nba_teamsshou.models.PlayerCareerStats;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.KobePhotoSupport;
import com.example.nba_teamsshou.ui.PlayerPhotoSupport;
import javafx.beans.property.ReadOnlyObjectWrapper;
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
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;
import javafx.util.StringConverter;

import java.io.File;
import java.io.IOException;
import java.util.Optional;

/**
 * Контроллер каталога игроков: список, поиск, добавление игрока и переход в подробную карточку.
 */
public class PlayersController {
    // Поля каталога игроков и декоративный блок с фото из Players-view.fxml.
    @FXML
    private TextField playerSearchField;
    @FXML
    private TableView<PlayerCareerStats> playersTable;
    @FXML
    private TableColumn<PlayerCareerStats, PlayerCareerStats> playerPhotoColumn;
    @FXML
    private TableColumn<PlayerCareerStats, String> playerNameColumn;
    @FXML
    private TableColumn<PlayerCareerStats, String> playerTeamColumn;
    @FXML
    private TableColumn<PlayerCareerStats, String> playerPositionColumn;
    @FXML
    private TableColumn<PlayerCareerStats, Double> playerAvgPointsColumn;
    @FXML
    private StackPane kobePhotoPane;
    @FXML
    private ImageView kobePhotoImageView;

    // DAO используются для операций с игроками и выбора команды в диалоге.
    private final PlayersDB playersDB = new PlayersDB();
    private final TeamDB teamDB = new TeamDB();
    private FilteredList<PlayerCareerStats> filteredPlayers;

    // Инициализирует таблицу, декоративное фото, поиск и первичную загрузку данных.
    @FXML
    private void initialize() {
        configureTable();
        KobePhotoSupport.applyPhoto(kobePhotoImageView, kobePhotoPane);
        configureSearch();
        loadPlayers();
    }

    // Обработчик кнопки добавления игрока.
    @FXML
    private void handleAddPlayer() {
        Optional<PlayerFormValues> result = showPlayerDialog();
        result.ifPresent(values -> {
            int newPlayerId = playersDB.addPlayerAndReturnId(
                    values.name(),
                    values.age(),
                    values.position(),
                    values.teamId()
            );
            if (newPlayerId <= 0) {
                showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось добавить игрока.");
                return;
            }

            boolean photoSaved = savePlayerPhoto(values.photoFile(), newPlayerId, values.name());
            loadPlayers();
            showAlert(
                    photoSaved ? Alert.AlertType.INFORMATION : Alert.AlertType.WARNING,
                    "Готово",
                    photoSaved ? "Игрок добавлен." : "Игрок добавлен, но фото не удалось сохранить."
            );
        });
    }

    // Настраивает таблицу игроков, мини-фото и двойной клик по строке.
    private void configureTable() {
        playerPhotoColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        playerPhotoColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(PlayerCareerStats player, boolean empty) {
                super.updateItem(player, empty);
                setGraphic(empty || player == null ? null : PlayerPhotoSupport.createCompactPhoto(player));
            }
        });

        playerNameColumn.setCellValueFactory(new PropertyValueFactory<>("namePlayers"));
        playerTeamColumn.setCellValueFactory(new PropertyValueFactory<>("teamName"));
        playerPositionColumn.setCellValueFactory(new PropertyValueFactory<>("position"));
        playerAvgPointsColumn.setCellValueFactory(new PropertyValueFactory<>("avgPoints"));
        playersTable.setFixedCellSize(88);
        playersTable.setRowFactory(table -> {
            TableRow<PlayerCareerStats> row = new TableRow<>();
            row.getStyleClass().add("clickablePlayerRow");
            row.setOnMouseClicked(event -> {
                PlayerCareerStats selectedPlayer = row.getItem();
                if (event.getClickCount() == 2 && !row.isEmpty() && selectedPlayer != null) {
                    openPlayerDetails(selectedPlayer);
                }
            });
            return row;
        });
    }

    private void configureSearch() {
        playerSearchField.textProperty().addListener((observable, oldValue, newValue) -> applyPlayerFilter());
    }

    // Загружает рейтинг игроков из БД и подготавливает его к фильтрации.
    private void loadPlayers() {
        ObservableList<PlayerCareerStats> players = playersDB.getPlayerCareerStats();
        filteredPlayers = new FilteredList<>(players, player -> true);
        playersTable.setItems(filteredPlayers);
        applyPlayerFilter();
    }

    private void applyPlayerFilter() {
        if (filteredPlayers == null) {
            return;
        }

        String filter = playerSearchField.getText() == null ? "" : playerSearchField.getText().toLowerCase();
        filteredPlayers.setPredicate(player ->
                contains(player.getNamePlayers(), filter)
                        || contains(player.getTeamName(), filter)
                        || contains(player.getPosition(), filter)
        );
    }

    // Строит диалог ввода игрока и возвращает валидированные значения.
    private Optional<PlayerFormValues> showPlayerDialog() {
        Dialog<PlayerFormValues> dialog = new Dialog<>();
        dialog.setTitle("Add player");
        dialog.setHeaderText("Добавить игрока");
        AppUiSupport.styleDialog(dialog);

        ButtonType saveButtonType = new ButtonType("Сохранить", ButtonType.OK.getButtonData());
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);

        TextField nameField = new TextField();
        nameField.setPromptText("Имя игрока");

        Spinner<Integer> ageSpinner = new Spinner<>();
        ageSpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(16, 60, 25));

        ComboBox<String> positionBox = new ComboBox<>();
        positionBox.getItems().addAll("PG", "SG", "SF", "PF", "C", "G", "F");
        positionBox.setValue("PG");

        ComboBox<Team> teamBox = new ComboBox<>(teamDB.getTeams());
        configureTeamComboBox(teamBox);
        if (!teamBox.getItems().isEmpty()) {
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

    // Открывает PlayerDetail-view.fxml в новом окне.
    private void openPlayerDetails(PlayerCareerStats player) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/nba_teamsshou/views/PlayerDetail-view.fxml"
            ));
            Parent root = loader.load();
            PlayerDetailController controller = loader.getController();
            controller.setPlayer(player);

            Scene scene = new Scene(root, 1120, 820);
            scene.getStylesheets().add(String.valueOf(getClass().getResource(
                    "/com/example/nba_teamsshou/css/style.css"
            )));

            Stage stage = new Stage();
            stage.setTitle(player.getNamePlayers());
            stage.setMinWidth(980);
            stage.setMinHeight(720);
            stage.setScene(scene);
            AppUiSupport.applyAppIcon(stage);
            Window owner = playersTable.getScene() == null ? null : playersTable.getScene().getWindow();
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Ошибка", "Не удалось открыть окно игрока.");
        }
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

    private boolean contains(String value, String filter) {
        return value != null && value.toLowerCase().contains(filter);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }

    private record PlayerFormValues(String name, int age, String position, int teamId, File photoFile) {
    }
}
