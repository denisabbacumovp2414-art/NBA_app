package com.example.nba_teamsshou.models;

/**
 * Сезонная статистика команды для отчета: баланс побед, средние очки и процент побед.
 */
public class TeamSeasonStats {
    private int teamId;
    private String teamName;
    private String season;
    private int gamesPlayed;
    private int wins;
    private int losses;
    private double avgPointsFor;
    private double avgPointsAgainst;

    public int getTeamId() {
        return teamId;
    }

    public void setTeamId(int teamId) {
        this.teamId = teamId;
    }

    public String getTeamName() {
        return teamName;
    }

    public void setTeamName(String teamName) {
        this.teamName = teamName;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public int getGamesPlayed() {
        return gamesPlayed;
    }

    public void setGamesPlayed(int gamesPlayed) {
        this.gamesPlayed = gamesPlayed;
    }

    public int getWins() {
        return wins;
    }

    public void setWins(int wins) {
        this.wins = wins;
    }

    public int getLosses() {
        return losses;
    }

    public void setLosses(int losses) {
        this.losses = losses;
    }

    public double getAvgPointsFor() {
        return avgPointsFor;
    }

    public void setAvgPointsFor(double avgPointsFor) {
        this.avgPointsFor = avgPointsFor;
    }

    public double getAvgPointsAgainst() {
        return avgPointsAgainst;
    }

    public void setAvgPointsAgainst(double avgPointsAgainst) {
        this.avgPointsAgainst = avgPointsAgainst;
    }

    // Доля побед защищена от деления на ноль при отсутствии матчей.
    public double getWinPercentage() {
        if (gamesPlayed == 0) {
            return 0;
        }
        return (double) wins / gamesPlayed;
    }

    // Разница набранных и пропущенных очков в среднем за матч.
    public double getAvgPointDifferential() {
        return avgPointsFor - avgPointsAgainst;
    }

    // Текстовый вид баланса для таблицы.
    public String getRecordText() {
        return wins + " W - " + losses + " L";
    }
}
