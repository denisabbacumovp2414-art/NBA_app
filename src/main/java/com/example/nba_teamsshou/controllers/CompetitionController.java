package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.CompetitionDB;
import com.example.nba_teamsshou.models.Competition;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * Контроллер простого справочника соревнований, которые используются в матчах.
 */
public class CompetitionController {
    // Колонки связаны с Competition-view.fxml и заполняются данными из CompetitionDB.
    @FXML
    private TableView<Competition> competitionTable;
    @FXML
    private TableColumn<Competition, Integer> competitionIdColumn;
    @FXML
    private TableColumn<Competition, String> competitionNameColumn;

    @FXML
    private void initialize() {
        competitionIdColumn.setCellValueFactory(new PropertyValueFactory<>("id_competition"));
        competitionNameColumn.setCellValueFactory(new PropertyValueFactory<>("namec"));
        competitionTable.setItems(new CompetitionDB().getCompetitions());
    }
}
