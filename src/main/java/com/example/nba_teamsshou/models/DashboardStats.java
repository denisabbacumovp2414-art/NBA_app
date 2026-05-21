package com.example.nba_teamsshou.models;

/**
 * Набор агрегированных KPI для верхних карточек аналитической панели.
 */
public class DashboardStats {
    private int teamsCount;
    private int playersCount;
    private int gamesCount;
    private int finishedGamesCount;
    private int scheduledGamesCount;
    private int awardsCount;
    private int totalPoints;
    private double averageGamePoints;
    private String nextGame;
    private String topPlayer;
    private String topTeam;

    public int getTeamsCount() {
        return teamsCount;
    }

    public void setTeamsCount(int teamsCount) {
        this.teamsCount = teamsCount;
    }

    public int getPlayersCount() {
        return playersCount;
    }

    public void setPlayersCount(int playersCount) {
        this.playersCount = playersCount;
    }

    public int getScheduledGamesCount() {
        return scheduledGamesCount;
    }

    public void setScheduledGamesCount(int scheduledGamesCount) {
        this.scheduledGamesCount = scheduledGamesCount;
    }

    public int getGamesCount() {
        return gamesCount;
    }

    public void setGamesCount(int gamesCount) {
        this.gamesCount = gamesCount;
    }

    public int getFinishedGamesCount() {
        return finishedGamesCount;
    }

    public void setFinishedGamesCount(int finishedGamesCount) {
        this.finishedGamesCount = finishedGamesCount;
    }

    public int getAwardsCount() {
        return awardsCount;
    }

    public void setAwardsCount(int awardsCount) {
        this.awardsCount = awardsCount;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public double getAverageGamePoints() {
        return averageGamePoints;
    }

    public void setAverageGamePoints(double averageGamePoints) {
        this.averageGamePoints = averageGamePoints;
    }

    public String getNextGame() {
        return nextGame;
    }

    public void setNextGame(String nextGame) {
        this.nextGame = nextGame;
    }

    public String getTopPlayer() {
        return topPlayer;
    }

    public void setTopPlayer(String topPlayer) {
        this.topPlayer = topPlayer;
    }

    public String getTopTeam() {
        return topTeam;
    }

    public void setTopTeam(String topTeam) {
        this.topTeam = topTeam;
    }
}
