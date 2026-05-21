package com.example.nba_teamsshou.db;

    import com.example.nba_teamsshou.models.PlayerStats;
    import javafx.collections.FXCollections;
    import javafx.collections.ObservableList;

    import java.sql.Connection;
    import java.sql.PreparedStatement;
    import java.sql.ResultSet;
/**
 * DAO низкоуровневой таблицы PlayerStats.
 */
public class PlayerStatsDB {

    ObservableList<PlayerStats> playerStatsList = FXCollections.observableArrayList();

    // Загружает все строки статистики игроков за матчи.
    public ObservableList<PlayerStats> getPlayerStats() {
        playerStatsList.clear();

        String sql = "SELECT * FROM PlayerStats";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                PlayerStats stat = new PlayerStats();
                stat.setStat_id(resultSet.getInt("stat_id"));
                stat.setId_game(resultSet.getInt("id_game"));
                stat.setPlayer_id(resultSet.getInt("player_id"));
                stat.setPoints(resultSet.getInt("points"));
                stat.setRebounds(resultSet.getInt("rebounds"));
                stat.setAssists(resultSet.getInt("assists"));
                stat.setMinutes_played(resultSet.getDouble("minutes_played"));
                playerStatsList.add(stat);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return playerStatsList;
    }

}
