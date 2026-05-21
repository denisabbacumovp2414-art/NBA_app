package com.example.nba_teamsshou.db;

import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.TeamGameRow;
import com.example.nba_teamsshou.models.TeamRosterRow;
import com.example.nba_teamsshou.models.TeamSeasonStats;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DAO команд: справочник, составы, матчи команды и сезонная статистика.
 */
public class TeamDB {
    // Загружает справочник команд.
    public ObservableList<Team> getTeams() {
        ObservableList<Team> teams = FXCollections.observableArrayList();
        String sql = "SELECT team_id, team_name, city, arena FROM Teams ORDER BY team_name";

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                Team team = new Team();
                team.setTeam_id(resultSet.getInt("team_id"));
                team.setTeam_name(resultSet.getString("team_name"));
                team.setCity(resultSet.getString("city"));
                team.setArena(resultSet.getString("arena"));
                teams.add(team);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return teams;
    }

    // Возвращает состав выбранной команды.
    public ObservableList<TeamRosterRow> getRoster(int teamId) {
        ObservableList<TeamRosterRow> roster = FXCollections.observableArrayList();
        String sql = """
                SELECT team_id, team_name, city, arena, player_id, name_players, age, position
                FROM TeamRoster
                WHERE team_id = ? AND player_id IS NOT NULL
                ORDER BY name_players
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, teamId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    TeamRosterRow row = new TeamRosterRow();
                    row.setTeamId(resultSet.getInt("team_id"));
                    row.setTeamName(resultSet.getString("team_name"));
                    row.setCity(resultSet.getString("city"));
                    row.setArena(resultSet.getString("arena"));
                    row.setPlayerId(resultSet.getInt("player_id"));
                    row.setNamePlayers(resultSet.getString("name_players"));
                    row.setAge(resultSet.getInt("age"));
                    row.setPosition(resultSet.getString("position"));
                    roster.add(row);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return roster;
    }

    // Загружает матчи команды с фильтром по статусу.
    public ObservableList<TeamGameRow> getTeamGames(int teamId, String status) {
        ObservableList<TeamGameRow> games = FXCollections.observableArrayList();
        String orderBy = "FINISHED".equals(status)
                ? "ORDER BY game_date DESC, game_time DESC"
                : "ORDER BY game_date, game_time";
        String sql = """
                SELECT id_game, season, game_date, game_time, status, competition_name,
                       team_id, team_name, opponent_name, home_away, court, team_score, opponent_score
                FROM TeamGames
                WHERE team_id = ? AND status = ?
                """ + orderBy;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, teamId);
            preparedStatement.setString(2, status);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                while (resultSet.next()) {
                    games.add(mapTeamGame(resultSet));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return games;
    }

    // Считает сезонную статистику одной команды.
    public TeamSeasonStats getSeasonStats(int teamId) {
        String sql = """
                SELECT TOP 1 team_id, team_name, season, games_played, wins, losses,
                             avg_points_for, avg_points_against
                FROM TeamSeasonStats
                WHERE team_id = ?
                ORDER BY season DESC
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setInt(1, teamId);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (resultSet.next()) {
                    TeamSeasonStats stats = new TeamSeasonStats();
                    stats.setTeamId(resultSet.getInt("team_id"));
                    stats.setTeamName(resultSet.getString("team_name"));
                    stats.setSeason(resultSet.getString("season"));
                    stats.setGamesPlayed(resultSet.getInt("games_played"));
                    stats.setWins(resultSet.getInt("wins"));
                    stats.setLosses(resultSet.getInt("losses"));
                    stats.setAvgPointsFor(resultSet.getDouble("avg_points_for"));
                    stats.setAvgPointsAgainst(resultSet.getDouble("avg_points_against"));
                    return stats;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }

    // Считает сезонную статистику всех команд для отчета.
    public ObservableList<TeamSeasonStats> getAllSeasonStats() {
        ObservableList<TeamSeasonStats> statsList = FXCollections.observableArrayList();
        String sql = """
                SELECT team_id, team_name, season, games_played, wins, losses,
                       avg_points_for, avg_points_against
                FROM TeamSeasonStats
                ORDER BY wins DESC, avg_points_for DESC
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                TeamSeasonStats stats = new TeamSeasonStats();
                stats.setTeamId(resultSet.getInt("team_id"));
                stats.setTeamName(resultSet.getString("team_name"));
                stats.setSeason(resultSet.getString("season"));
                stats.setGamesPlayed(resultSet.getInt("games_played"));
                stats.setWins(resultSet.getInt("wins"));
                stats.setLosses(resultSet.getInt("losses"));
                stats.setAvgPointsFor(resultSet.getDouble("avg_points_for"));
                stats.setAvgPointsAgainst(resultSet.getDouble("avg_points_against"));
                statsList.add(stats);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return statsList;
    }

    // Добавляет игрока в выбранную команду.
    public boolean addPlayer(int teamId, String name, int age, String position) {
        return addPlayerAndReturnId(teamId, name, age, position) > 0;
    }

    // Добавляет игрока и возвращает id для сохранения фото.
    public int addPlayerAndReturnId(int teamId, String name, int age, String position) {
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

    // Редактирует данные игрока внутри текущей команды.
    public boolean updatePlayer(int playerId, String name, int age, String position) {
        String sql = """
                UPDATE Players
                SET name_players = ?, age = ?, position = ?
                WHERE player_id = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            preparedStatement.setString(1, name);
            preparedStatement.setInt(2, age);
            preparedStatement.setString(3, position);
            preparedStatement.setInt(4, playerId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Удаляет игрока и его статистику.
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

    // Загружает один матч для формы редактирования.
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

    // Создает новый матч команды.
    public boolean addGame(
            int selectedTeamId,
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
        String sql = """
                INSERT INTO Game (
                    team1_id, team2_id, id_competition, game_date, game_time,
                    court, home_score, away_score, status, season
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            fillGameStatement(preparedStatement, selectedTeamId, opponentTeamId, selectedTeamHome,
                    competitionId, gameDate, gameTime, court, status, season, homeScore, awayScore);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Обновляет матч и его счет/статус.
    public boolean updateGame(
            int gameId,
            int selectedTeamId,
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
        String sql = """
                UPDATE Game
                SET team1_id = ?, team2_id = ?, id_competition = ?, game_date = ?, game_time = ?,
                    court = ?, home_score = ?, away_score = ?, status = ?, season = ?
                WHERE id_game = ?
                """;

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {

            fillGameStatement(preparedStatement, selectedTeamId, opponentTeamId, selectedTeamHome,
                    competitionId, gameDate, gameTime, court, status, season, homeScore, awayScore);
            preparedStatement.setInt(11, gameId);
            return preparedStatement.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    // Удаляет матч и связанную статистику игроков.
    public boolean deleteGame(int gameId) {
        try (Connection connection = DataBaseConnection.getConnection()) {
            connection.setAutoCommit(false);

            try {
                executeUpdate(connection, "DELETE FROM PlayerStats WHERE id_game = ?", gameId);
                boolean deleted = executeUpdate(connection, "DELETE FROM Game WHERE id_game = ?", gameId) > 0;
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

    // Заполняет PreparedStatement общими полями формы матча.
    private void fillGameStatement(
            PreparedStatement preparedStatement,
            int selectedTeamId,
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
    ) throws Exception {
        int homeTeamId = selectedTeamHome ? selectedTeamId : opponentTeamId;
        int awayTeamId = selectedTeamHome ? opponentTeamId : selectedTeamId;

        preparedStatement.setInt(1, homeTeamId);
        preparedStatement.setInt(2, awayTeamId);
        preparedStatement.setInt(3, competitionId);
        preparedStatement.setDate(4, Date.valueOf(gameDate));
        preparedStatement.setTime(5, Time.valueOf(gameTime));
        preparedStatement.setString(6, court);
        setNullableInt(preparedStatement, 7, homeScore);
        setNullableInt(preparedStatement, 8, awayScore);
        preparedStatement.setString(9, status);
        preparedStatement.setString(10, season);
    }

    private int executeUpdate(Connection connection, String sql, int id) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setInt(1, id);
            return preparedStatement.executeUpdate();
        }
    }

    private void setNullableInt(PreparedStatement preparedStatement, int index, Integer value) throws Exception {
        if (value == null) {
            preparedStatement.setNull(index, java.sql.Types.INTEGER);
            return;
        }

        preparedStatement.setInt(index, value);
    }

    // Переводит SQL-строку в модель Game.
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

    // Переводит SQL-строку в строку таблицы матчей команды.
    private TeamGameRow mapTeamGame(ResultSet resultSet) throws Exception {
        TeamGameRow row = new TeamGameRow();
        row.setIdGame(resultSet.getInt("id_game"));
        row.setSeason(resultSet.getString("season"));
        row.setGameDate(String.valueOf(resultSet.getDate("game_date")));
        row.setGameTime(String.valueOf(resultSet.getTime("game_time")));
        row.setStatus(resultSet.getString("status"));
        row.setCompetitionName(resultSet.getString("competition_name"));
        row.setTeamId(resultSet.getInt("team_id"));
        row.setTeamName(resultSet.getString("team_name"));
        row.setOpponentName(resultSet.getString("opponent_name"));
        row.setHomeAway(resultSet.getString("home_away"));
        row.setCourt(resultSet.getString("court"));
        row.setTeamScore(getNullableInt(resultSet, "team_score"));
        row.setOpponentScore(getNullableInt(resultSet, "opponent_score"));
        return row;
    }

    private Integer getNullableInt(ResultSet resultSet, String column) throws Exception {
        int value = resultSet.getInt(column);
        return resultSet.wasNull() ? null : value;
    }
}
