package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.TeamDB;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.AppUiSupport;
import com.example.nba_teamsshou.ui.KobePhotoSupport;
import com.example.nba_teamsshou.ui.TeamLogoSupport;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;

/**
 * Контроллер каталога команд: отображает логотипы, фильтрует список и открывает карточку команды.
 */
public class TeamController {
    // Таблица команд, строка поиска и декоративное фото из Team-view.fxml.
    @FXML
    private TextField teamSearchField;
    @FXML
    private TableView<Team> teamTable;
    @FXML
    private TableColumn<Team, Team> teamLogoColumn;
    @FXML
    private TableColumn<Team, Integer> teamIdColumn;
    @FXML
    private TableColumn<Team, String> teamNameColumn;
    @FXML
    private TableColumn<Team, String> cityColumn;
    @FXML
    private TableColumn<Team, String> arenaColumn;
    @FXML
    private StackPane kobePhotoPane;
    @FXML
    private ImageView kobePhotoImageView;

    // DAO для загрузки справочника команд.
    private final TeamDB teamDB = new TeamDB();

    @FXML
    private void initialize() {
        configureTable();
        KobePhotoSupport.applyPhoto(kobePhotoImageView, kobePhotoPane);
        loadTeams();
    }

    // Настраивает колонки, логотипы и двойной клик по команде.
    private void configureTable() {
        teamLogoColumn.setCellValueFactory(cell -> new ReadOnlyObjectWrapper<>(cell.getValue()));
        teamLogoColumn.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(Team team, boolean empty) {
                super.updateItem(team, empty);
                if (empty || team == null) {
                    setGraphic(null);
                    return;
                }

                setGraphic(TeamLogoSupport.createCompactLogo(team, null));
            }
        });

        teamIdColumn.setCellValueFactory(new PropertyValueFactory<>("team_id"));
        teamNameColumn.setCellValueFactory(new PropertyValueFactory<>("team_name"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));
        arenaColumn.setCellValueFactory(new PropertyValueFactory<>("arena"));
        teamTable.setFixedCellSize(88);
        teamTable.setRowFactory(table -> {
            TableRow<Team> row = new TableRow<>();
            row.getStyleClass().add("clickableTeamRow");
            row.setOnMouseClicked(event -> {
                Team selectedTeam = row.getItem();
                if (event.getClickCount() == 2 && !row.isEmpty() && selectedTeam != null) {
                    openTeamDetails(selectedTeam);
                }
            });
            return row;
        });
    }

    // Загружает команды и подключает фильтрацию по названию, городу и арене.
    private void loadTeams() {
        ObservableList<Team> teams = teamDB.getTeams();
        FilteredList<Team> filteredTeams = new FilteredList<>(teams, team -> true);
        teamSearchField.textProperty().addListener((observable, oldValue, newValue) -> {
            String filter = newValue == null ? "" : newValue.toLowerCase();
            filteredTeams.setPredicate(team ->
                    contains(team.getTeam_name(), filter)
                            || contains(team.getCity(), filter)
                            || contains(team.getArena(), filter)
            );
        });

        teamTable.setItems(filteredTeams);
    }

    // Загружает TeamDetail-view.fxml в отдельное окно для выбранной команды.
    private void openTeamDetails(Team team) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/nba_teamsshou/views/TeamDetail-view.fxml"
            ));
            Parent root = loader.load();
            TeamDetailController controller = loader.getController();
            controller.setTeam(team);

            Scene scene = new Scene(root, 1120, 820);
            scene.getStylesheets().add(String.valueOf(getClass().getResource(
                    "/com/example/nba_teamsshou/css/style.css"
            )));

            Stage stage = new Stage();
            stage.setTitle(team.getCity() + " " + team.getTeam_name());
            stage.setMinWidth(980);
            stage.setMinHeight(720);
            stage.setScene(scene);
            AppUiSupport.applyAppIcon(stage);
            Window owner = teamTable.getScene() == null ? null : teamTable.getScene().getWindow();
            if (owner != null) {
                stage.initOwner(owner);
            }
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Не удалось открыть окно команды.");
        }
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
