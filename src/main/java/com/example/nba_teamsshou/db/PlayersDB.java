package com.example.nba_teamsshou.db;

import com.example.nba_teamsshou.models.PlayerCareerStats;
import com.example.nba_teamsshou.models.PlayerGameHistory;
import com.example.nba_teamsshou.models.Players;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DAO игроков: справочник, карьерная статистика, история матчей и игровые показатели.
 */
public class PlayersDB {
    // Загружает базовый справочник игроков.
    public ObservableList<Players> getPlayers() {
        ObservableList<Players> players = FXCollections.observableArrayList();
        String sql = "SELECT player_id, name_players, age, position, team_id FROM Players ORDER BY name_players";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Players player = new Players();
                player.setPlayer_id(resultSet.getInt("player_id"));
                player.setName_players(resultSet.getString("name_players"));
                player.setAge(resultSet.getInt("age"));
                player.setPosition(resultSet.getString("position"));
                player.setTeam_id(resultSet.getInt("team_id"));
                players.add(player);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return players;
    }

    // Возвращает агрегированную карьерную статистику для каталога и отчетов.
    public ObservableList<PlayerCareerStats> getPlayerCareerStats() {
        ObservableList<PlayerCareerStats> players = FXCollections.observableArrayList();
        String sql = """
                SELECT player_id, name_players, age, position, team_id, team_name,
                       games_played, total_points, total_rebounds, total_assists, total_minutes,
                       avg_points, avg_rebounds, avg_assists, avg_minutes
                FROM PlayerCareerStats
                ORDER BY name_players
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                players.add(mapCareerStats(resultSet));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return players;
    }

    // Возвращает лидеров по средним очкам.
    public ObservableList<PlayerCareerStats> getTopPlayersByPoints() {
        ObservableList<PlayerCareerStats> players = FXCollections.observableArrayList();
        String sql = """
                SELECT TOP 15 player_id, name_players, age, position, team_id, team_name,
                              games_played, total_points, total_rebounds, total_assists, total_minutes,
                              avg_points, avg_rebounds, avg_assists, avg_minutes
                FROM PlayerCareerStats
                ORDER BY avg_points DESC, total_points DESC
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                players.add(mapCareerStats(resultSet));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return players;
    }

    // Возвращает рейтинг игроков по расширенной статистике.
    public ObservableList<PlayerCareerStats> getPlayersStatsRanking() {
        ObservableList<PlayerCareerStats> players = FXCollections.observableArrayList();
        String sql = """
                SELECT player_id, name_players, age, position, team_id, team_name,
                       games_played, total_points, total_rebounds, total_assists, total_minutes,
                       avg_points, avg_rebounds, avg_assists, avg_minutes
                FROM PlayerCareerStats
                ORDER BY avg_points DESC, avg_rebounds DESC, avg_assists DESC
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                players.add(mapCareerStats(resultSet));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return players;
    }

    // Перечитывает агрегированную карточку одного игрока.
    public PlayerCareerStats getPlayerCareerStats(int playerId) {
        String sql = """
                SELECT player_id, name_players, age, position, team_id, team_name,
                       games_played, total_points, total_rebounds, total_assists, total_minutes,
                       avg_points, avg_rebounds, avg_assists, avg_minutes
                FROM PlayerCareerStats
                WHERE player_id = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, playerId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapCareerStats(resultSet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Загружает историю матчей и показатели выбранного игрока.
    public ObservableList<PlayerGameHistory> getPlayerHistory(int playerId) {
        ObservableList<PlayerGameHistory> history = FXCollections.observableArrayList();
        String sql = """
                SELECT player_id, name_players, team_name, id_game, game_date, game_time, status,
                       home_team, away_team, points, rebounds, assists, minutes_played
                FROM PlayerGameHistory
                WHERE player_id = ?
                ORDER BY game_date DESC, game_time DESC
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, playerId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    PlayerGameHistory row = new PlayerGameHistory();
                    row.setPlayerId(resultSet.getInt("player_id"));
                    row.setNamePlayers(resultSet.getString("name_players"));
                    row.setTeamName(resultSet.getString("team_name"));
                    row.setIdGame(resultSet.getInt("id_game"));
                    row.setGameDate(String.valueOf(resultSet.getDate("game_date")));
                    row.setGameTime(String.valueOf(resultSet.getTime("game_time")));
                    row.setStatus(resultSet.getString("status"));
                    row.setHomeTeam(resultSet.getString("home_team"));
                    row.setAwayTeam(resultSet.getString("away_team"));
                    row.setPoints(resultSet.getInt("points"));
                    row.setRebounds(resultSet.getInt("rebounds"));
                    row.setAssists(resultSet.getInt("assists"));
                    row.setMinutesPlayed(resultSet.getInt("minutes_played"));
                    history.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return history;
    }

    // Добавляет игрока без возврата созданного id.
    public boolean addPlayer(String name, int age, String position, int teamId) {
        return addPlayerAndReturnId(name, age, position, teamId) > 0;
    }

    // Добавляет игрока и возвращает id для сохранения фотографии.
    public int addPlayerAndReturnId(String name, int age, String position, int teamId) {
        String sql = """
                INSERT INTO Players (player_id, name_players, age, position, team_id)
                OUTPUT INSERTED.player_id
                SELECT ISNULL(MAX(player_id), 0) + 1, ?, ?, ?, ?
                FROM Players
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, age);
            preparedStatement.setString(3, position);
            preparedStatement.setInt(4, teamId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return 0;
    }

    // Обновляет анкету игрока и его команду.
    public boolean updatePlayer(int playerId, String name, int age, String position, int teamId) {
        String sql = """
                UPDATE Players
                SET name_players = ?, age = ?, position = ?, team_id = ?
                WHERE player_id = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, age);
            preparedStatement.setString(3, position);
            preparedStatement.setInt(4, teamId);
            preparedStatement.setInt(5, playerId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Удаляет игрока и связанные статистические строки.
    public boolean deletePlayer(int playerId) {
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                executeUpdate(connection, "DELETE FROM PlayerStats WHERE player_id = ?", playerId);
                executeUpdate(connection, "DELETE FROM Awards WHERE player_id = ?", playerId);
                boolean deleted = executeUpdate(connection, "DELETE FROM Players WHERE player_id = ?", playerId) > 0;
                connection.commit();
                return deleted;
            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Добавляет статистику игрока в конкретном матче.
    public boolean addPlayerGameStat(int playerId, int gameId, int points, int rebounds, int assists, int minutesPlayed) {
        String sql = """
                INSERT INTO PlayerStats (id_game, player_id, points, rebounds, assists, minutes_played)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, gameId);
            preparedStatement.setInt(2, playerId);
            preparedStatement.setInt(3, points);
            preparedStatement.setInt(4, rebounds);
            preparedStatement.setInt(5, assists);
            preparedStatement.setInt(6, minutesPlayed);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Обновляет уже существующую статистику игрока в матче.
    public boolean updatePlayerGameStat(int playerId, int gameId, int points, int rebounds, int assists, int minutesPlayed) {
        String sql = """
                UPDATE PlayerStats
                SET points = ?, rebounds = ?, assists = ?, minutes_played = ?
                WHERE player_id = ? AND id_game = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, points);
            preparedStatement.setInt(2, rebounds);
            preparedStatement.setInt(3, assists);
            preparedStatement.setInt(4, minutesPlayed);
            preparedStatement.setInt(5, playerId);
            preparedStatement.setInt(6, gameId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Удаляет статистику игрока за выбранный матч.
    public boolean deletePlayerGameStat(int playerId, int gameId) {
        String sql = "DELETE FROM PlayerStats WHERE player_id = ? AND id_game = ?";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, playerId);
            preparedStatement.setInt(2, gameId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    private int executeUpdate(Connection connection, String sql, int id) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate();
        }
    }

    // Переводит агрегированную SQL-строку в модель PlayerCareerStats.
    private PlayerCareerStats mapCareerStats(ResultSet resultSet) throws Exception {
        PlayerCareerStats player = new PlayerCareerStats();
        player.setPlayerId(resultSet.getInt("player_id"));
        player.setNamePlayers(resultSet.getString("name_players"));
        player.setAge(resultSet.getInt("age"));
        player.setPosition(resultSet.getString("position"));
        player.setTeamId(resultSet.getInt("team_id"));
        player.setTeamName(resultSet.getString("team_name"));
        player.setGamesPlayed(resultSet.getInt("games_played"));
        player.setTotalPoints(resultSet.getInt("total_points"));
        player.setTotalRebounds(resultSet.getInt("total_rebounds"));
        player.setTotalAssists(resultSet.getInt("total_assists"));
        player.setTotalMinutes(resultSet.getInt("total_minutes"));
        player.setAvgPoints(resultSet.getDouble("avg_points"));
        player.setAvgRebounds(resultSet.getDouble("avg_rebounds"));
        player.setAvgAssists(resultSet.getDouble("avg_assists"));
        player.setAvgMinutes(resultSet.getDouble("avg_minutes"));
        return player;
    }
}
