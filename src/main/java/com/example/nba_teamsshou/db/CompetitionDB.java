package com.example.nba_teamsshou.db;

import com.example.nba_teamsshou.models.Competition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DAO справочника соревнований, который используется при создании и редактировании матчей.
 */
public class CompetitionDB {
    // Загружает все соревнования для таблиц и ComboBox.
    public ObservableList<Competition> getCompetitions() {
        ObservableList<Competition> competitions = FXCollections.observableArrayList();
        String sql = "SELECT id_competition, namec FROM Competition ORDER BY namec";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Competition competition = new Competition();
                competition.setId_competition(resultSet.getInt("id_competition"));
                competition.setNamec(resultSet.getString("namec"));
                competitions.add(competition);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return competitions;
    }
}
