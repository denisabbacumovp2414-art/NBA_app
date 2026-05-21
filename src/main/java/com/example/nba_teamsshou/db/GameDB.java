package com.example.nba_teamsshou.db;

import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.GamePlayerStatsRow;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

/**
 * DAO матчей: загружает расписание, детали матча и статистику игроков за игру.
 */
public class GameDB {
    // Загружает список матчей с названиями команд и соревнований.
    public ObservableList<Game> getGames() {
        ObservableList<Game> games = FXCollections.observableArrayList();
        String sql = """
                SELECT G.id_game, G.team1_id, G.team2_id, G.id_competition,
                       G.game_date, G.game_time, G.court, G.home_score, G.away_score,
                       G.status, G.season,
                       T1.team_name AS home_team_name,
                       T1.city AS home_team_city,
                       T2.team_name AS away_team_name,
                       T2.city AS away_team_city,
                       C.namec AS competition_name
                FROM Game G
                JOIN Teams T1 ON G.team1_id = T1.team_id
                JOIN Teams T2 ON G.team2_id = T2.team_id
                JOIN Competition C ON G.id_competition = C.id_competition
                ORDER BY G.game_date, G.game_time
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Game game = new Game();
                game.setId_game(resultSet.getInt("id_game"));
                game.setTeam1_id(resultSet.getInt("team1_id"));
                game.setTeam2_id(resultSet.getInt("team2_id"));
                game.setId_competition(resultSet.getInt("id_competition"));
                game.setGame_date(String.valueOf(resultSet.getDate("game_date")));
                game.setGame_time(String.valueOf(resultSet.getTime("game_time")));
                game.setCourt(resultSet.getString("court"));
                game.setHome_score(getNullableInt(resultSet, "home_score"));
                game.setAway_score(getNullableInt(resultSet, "away_score"));
                game.setStatus(resultSet.getString("status"));
                game.setSeason(resultSet.getString("season"));
                game.setHomeTeamName(resultSet.getString("home_team_name"));
                game.setAwayTeamName(resultSet.getString("away_team_name"));
                game.setHomeTeamCity(resultSet.getString("home_team_city"));
                game.setAwayTeamCity(resultSet.getString("away_team_city"));
                game.setCompetitionName(resultSet.getString("competition_name"));
                games.add(game);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return games;
    }

    // Перечитывает один матч по идентификатору.
    public Game getGame(int gameId) {
        String sql = """
                SELECT G.id_game, G.team1_id, G.team2_id, G.id_competition,
                       G.game_date, G.game_time, G.court, G.home_score, G.away_score,
                       G.status, G.season,
                       T1.team_name AS home_team_name,
                       T1.city AS home_team_city,
                       T2.team_name AS away_team_name,
                       T2.city AS away_team_city,
                       C.namec AS competition_name
                FROM Game G
                JOIN Teams T1 ON G.team1_id = T1.team_id
                JOIN Teams T2 ON G.team2_id = T2.team_id
                JOIN Competition C ON G.id_competition = C.id_competition
                WHERE G.id_game = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, gameId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    return mapGame(resultSet);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Возвращает строки статистики игроков для карточки матча.
    public ObservableList<GamePlayerStatsRow> getGamePlayerStats(int gameId) {
        ensureStatsForFinishedGame(gameId);

        ObservableList<GamePlayerStatsRow> stats = FXCollections.observableArrayList();
        String sql = """
                SELECT S.stat_id, S.id_game, S.player_id, P.name_players,
                       P.team_id, T.team_name, P.position,
                       S.points, S.rebounds, S.assists, S.minutes_played
                FROM PlayerStats S
                JOIN Players P ON S.player_id = P.player_id
                JOIN Teams T ON P.team_id = T.team_id
                WHERE S.id_game = ?
                ORDER BY S.points DESC, S.rebounds DESC, S.assists DESC, S.minutes_played DESC
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, gameId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    stats.add(mapGamePlayerStats(resultSet));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stats;
    }

    // Находит лучшую строку статистики матча для превью/карточки.
    public GamePlayerStatsRow getBestPlayer(int gameId) {
        ObservableList<GamePlayerStatsRow> stats = getGamePlayerStats(gameId);
        return stats.isEmpty() ? null : stats.getFirst();
    }

    // Для завершенных матчей без статистики генерирует стартовые строки по игрокам команд.
    private void ensureStatsForFinishedGame(int gameId) {
        Game game = getGame(gameId);
        if (game == null
                || !"FINISHED".equals(game.getStatus())
                || game.getHome_score() == null
                || game.getAway_score() == null) {
            return;
        }

        try (Connection connection = DataBaseConnection.getConnection()) {
            if (hasPlayerStats(connection, gameId)) {
                return;
            }

            connection.setAutoCommit(false);
            try {
                insertGeneratedTeamStats(connection, gameId, game.getTeam1_id(), game.getHome_score(), true);
                insertGeneratedTeamStats(connection, gameId, game.getTeam2_id(), game.getAway_score(), false);
                connection.commit();
            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private boolean hasPlayerStats(Connection connection, int gameId) throws Exception {
        String sql = "SELECT COUNT(*) AS stats_count FROM PlayerStats WHERE id_game = ?";

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, gameId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return resultSet.next() && resultSet.getInt("stats_count") > 0;
            }
        }
    }

    private void insertGeneratedTeamStats(
            Connection connection,
            int gameId,
            int teamId,
            int teamScore,
            boolean homeTeam
    ) throws Exception {
        int[] playerIds = getTeamPlayerIds(connection, teamId);
        if (playerIds.length == 0) {
            return;
        }

        int[] points = distributePoints(teamScore, playerIds.length);
        for (int i = 0; i < playerIds.length; i++) {
            int rebounds = Math.max(2, 12 - i * 2 + (homeTeam ? 1 : 0));
            int assists = Math.max(1, 8 - i + (homeTeam ? 0 : 1));
            int minutes = Math.max(18, 36 - i * 3);
            insertPlayerStat(connection, gameId, playerIds[i], points[i], rebounds, assists, minutes);
        }
    }

    private int[] getTeamPlayerIds(Connection connection, int teamId) throws Exception {
        String sql = """
                SELECT TOP 5 player_id
                FROM Players
                WHERE team_id = ?
                ORDER BY player_id
                """;

        int[] playerIds = new int[5];
        int count = 0;
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, teamId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next() && count < playerIds.length) {
                    playerIds[count] = resultSet.getInt("player_id");
                    count++;
                }
            }
        }

        int[] result = new int[count];
        System.arraycopy(playerIds, 0, result, 0, count);
        return result;
    }

    // Распределяет командные очки между игроками при автогенерации статистики.
    private int[] distributePoints(int totalPoints, int playerCount) {
        double[] weights = {0.33, 0.25, 0.18, 0.14, 0.10};
        int[] points = new int[playerCount];
        int assigned = 0;

        for (int i = 0; i < playerCount; i++) {
            if (i == playerCount - 1) {
                points[i] = totalPoints - assigned;
            } else {
                points[i] = (int) Math.round(totalPoints * weights[i]);
                assigned += points[i];
            }
        }

        return points;
    }

    private void insertPlayerStat(
            Connection connection,
            int gameId,
            int playerId,
            int points,
            int rebounds,
            int assists,
            int minutesPlayed
    ) throws Exception {
        String sql = """
                INSERT INTO PlayerStats (id_game, player_id, points, rebounds, assists, minutes_played)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, gameId);
            preparedStatement.setInt(2, playerId);
            preparedStatement.setInt(3, points);
            preparedStatement.setInt(4, rebounds);
            preparedStatement.setInt(5, assists);
            preparedStatement.setInt(6, minutesPlayed);
            preparedStatement.executeUpdate();
        }
    }

    // Переводит ResultSet в модель Game.
    private Game mapGame(ResultSet resultSet) throws Exception {
        Game game = new Game();
        game.setId_game(resultSet.getInt("id_game"));
        game.setTeam1_id(resultSet.getInt("team1_id"));
        game.setTeam2_id(resultSet.getInt("team2_id"));
        game.setId_competition(resultSet.getInt("id_competition"));
        game.setGame_date(String.valueOf(resultSet.getDate("game_date")));
        game.setGame_time(String.valueOf(resultSet.getTime("game_time")));
        game.setCourt(resultSet.getString("court"));
        game.setHome_score(getNullableInt(resultSet, "home_score"));
        game.setAway_score(getNullableInt(resultSet, "away_score"));
        game.setStatus(resultSet.getString("status"));
        game.setSeason(resultSet.getString("season"));
        game.setHomeTeamName(resultSet.getString("home_team_name"));
        game.setAwayTeamName(resultSet.getString("away_team_name"));
        game.setHomeTeamCity(resultSet.getString("home_team_city"));
        game.setAwayTeamCity(resultSet.getString("away_team_city"));
        game.setCompetitionName(resultSet.getString("competition_name"));
        return game;
    }

    // Переводит ResultSet в строку таблицы статистики игрока за матч.
    private GamePlayerStatsRow mapGamePlayerStats(ResultSet resultSet) throws Exception {
        GamePlayerStatsRow row = new GamePlayerStatsRow();
        row.setStatId(resultSet.getInt("stat_id"));
        row.setGameId(resultSet.getInt("id_game"));
        row.setPlayerId(resultSet.getInt("player_id"));
        row.setPlayerName(resultSet.getString("name_players"));
        row.setTeamId(resultSet.getInt("team_id"));
        row.setTeamName(resultSet.getString("team_name"));
        row.setPosition(resultSet.getString("position"));
        row.setPoints(resultSet.getInt("points"));
        row.setRebounds(resultSet.getInt("rebounds"));
        row.setAssists(resultSet.getInt("assists"));
        row.setMinutesPlayed(resultSet.getInt("minutes_played"));
        return row;
    }

    private Integer getNullableInt(ResultSet resultSet, String column) throws Exception {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }
}
