package com.example.nba_teamsshou.db;

import com.example.nba_teamsshou.models.DashboardChartPoint;
import com.example.nba_teamsshou.models.DashboardStats;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO аналитической панели: собирает агрегированные показатели и наборы точек для графиков.
 */
public class DashboardDB {
    // Считает основные KPI главного dashboard-экрана.
    public DashboardStats getDashboardStats() {
        DashboardStats stats = new DashboardStats();

        try (Connection connection = DataBaseConnection.getConnection()) {
            stats.setTeamsCount(getCount(connection, "SELECT COUNT(*) FROM Teams"));
            stats.setPlayersCount(getCount(connection, "SELECT COUNT(*) FROM Players"));
            stats.setGamesCount(getCount(connection, "SELECT COUNT(*) FROM Game"));
            stats.setFinishedGamesCount(getCount(connection, "SELECT COUNT(*) FROM Game WHERE status = 'FINISHED'"));
            stats.setScheduledGamesCount(getCount(connection, "SELECT COUNT(*) FROM Game WHERE status = 'SCHEDULED'"));
            stats.setAwardsCount(getCount(connection, "SELECT COUNT(*) FROM Awards"));
            stats.setTotalPoints(getCount(connection, """
                    SELECT COALESCE(SUM(home_score + away_score), 0)
                    FROM Game
                    WHERE status = 'FINISHED'
                    """));
            stats.setAverageGamePoints(getDouble(connection, """
                    SELECT COALESCE(AVG(CAST(home_score + away_score AS DECIMAL(10,2))), 0)
                    FROM Game
                    WHERE status = 'FINISHED'
                    """));
            stats.setNextGame(getSingleText(connection, """
                    SELECT TOP 1 CONCAT(T1.team_name, ' vs ', T2.team_name, ' - ', CONVERT(varchar(10), G.game_date, 120))
                    FROM Game G
                    JOIN Teams T1 ON G.team1_id = T1.team_id
                    JOIN Teams T2 ON G.team2_id = T2.team_id
                    WHERE G.status = 'SCHEDULED'
                    ORDER BY G.game_date, G.game_time
                    """, "No scheduled games"));
            stats.setTopPlayer(getSingleText(connection, """
                    SELECT TOP 1 CONCAT(name_players, ' - ', avg_points, ' PPG')
                    FROM PlayerCareerStats
                    ORDER BY avg_points DESC, total_points DESC
                    """, "No player stats"));
            stats.setTopTeam(getSingleText(connection, """
                    SELECT TOP 1 CONCAT(team_name, ' - ', wins, ' wins')
                    FROM TeamSeasonStats
                    ORDER BY wins DESC, avg_points_for DESC
                    """, "No team stats"));
        } catch (Exception e) {
            e.printStackTrace();
        }

        return stats;
    }

    // Распределение матчей по статусам для круговой диаграммы.
    public List<DashboardChartPoint> getGameStatusDistribution() {
        return getSingleValuePoints("""
                SELECT status AS chart_label, COUNT(*) AS chart_value
                FROM Game
                GROUP BY status
                ORDER BY COUNT(*) DESC
                """);
    }

    // Распределение игроков по позициям.
    public List<DashboardChartPoint> getPlayerPositionDistribution() {
        return getSingleValuePoints("""
                SELECT position AS chart_label, COUNT(*) AS chart_value
                FROM Players
                GROUP BY position
                ORDER BY COUNT(*) DESC, position
                """);
    }

    // Лучшие игроки по средним очкам.
    public List<DashboardChartPoint> getTopScorers() {
        return getSingleValuePoints("""
                SELECT TOP 8 name_players AS chart_label, total_points AS chart_value
                FROM PlayerCareerStats
                WHERE total_points > 0
                ORDER BY total_points DESC, avg_points DESC
                """);
    }

    // Победы и поражения команд.
    public List<DashboardChartPoint> getTeamRecords() {
        return getDoubleValuePoints("""
                SELECT TOP 8 team_name AS chart_label, wins AS chart_value, losses AS chart_secondary_value
                FROM TeamSeasonStats
                ORDER BY wins DESC, avg_points_for DESC, team_name
                """);
    }

    // Средние набранные и пропущенные очки по командам.
    public List<DashboardChartPoint> getTeamPointBalance() {
        return getDoubleValuePoints("""
                SELECT TOP 8 team_name AS chart_label,
                       COALESCE(avg_points_for, 0) AS chart_value,
                       COALESCE(avg_points_against, 0) AS chart_secondary_value
                FROM TeamSeasonStats
                WHERE games_played > 0
                ORDER BY avg_points_for DESC, wins DESC, team_name
                """);
    }

    // Счета последних завершенных матчей для линейного графика.
    public List<DashboardChartPoint> getFinishedGameScores() {
        return getDoubleValuePoints("""
                SELECT CONCAT(CONVERT(varchar(5), RecentGames.game_date, 5), ' #', RecentGames.id_game) AS chart_label,
                       RecentGames.home_score AS chart_value,
                       RecentGames.away_score AS chart_secondary_value
                FROM (
                    SELECT TOP 20 id_game, game_date, game_time, home_score, away_score
                    FROM Game
                    WHERE status = 'FINISHED'
                    ORDER BY game_date DESC, game_time DESC
                ) RecentGames
                ORDER BY RecentGames.game_date, RecentGames.game_time
                """);
    }

    private int getCount(Connection connection, String sql) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getInt(1);
            }
        }
        return 0;
    }

    private double getDouble(Connection connection, String sql) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getDouble(1);
            }
        }
        return 0;
    }

    private String getSingleText(Connection connection, String sql, String fallback) throws Exception {
        try (PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {
            if (resultSet.next()) {
                return resultSet.getString(1);
            }
        }
        return fallback;
    }

    // Выполняет запросы, где каждая строка содержит подпись и одно числовое значение.
    private List<DashboardChartPoint> getSingleValuePoints(String sql) {
        List<DashboardChartPoint> points = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                points.add(new DashboardChartPoint(
                        resultSet.getString("chart_label"),
                        resultSet.getDouble("chart_value")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return points;
    }

    // Выполняет запросы, где каждая строка содержит подпись и два числовых значения.
    private List<DashboardChartPoint> getDoubleValuePoints(String sql) {
        List<DashboardChartPoint> points = new ArrayList<>();

        try (Connection connection = DataBaseConnection.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()) {

            while (resultSet.next()) {
                points.add(new DashboardChartPoint(
                        resultSet.getString("chart_label"),
                        resultSet.getDouble("chart_value"),
                        resultSet.getDouble("chart_secondary_value")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return points;
    }
}
