package com.example.nba_teamsshou.models;

/**
 * Строка таблицы матчей команды с соперником, местом игры, счетом и результатом.
 */
public class TeamGameRow {
    private int idGame;
    private String season;
    private String gameDate;
    private String gameTime;
    private String status;
    private String competitionName;
    private int teamId;
    private String teamName;
    private String opponentName;
    private String homeAway;
    private String court;
    private Integer teamScore;
    private Integer opponentScore;

    public int getIdGame() {
        return idGame;
    }

    public void setIdGame(int idGame) {
        this.idGame = idGame;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public String getGameDate() {
        return gameDate;
    }

    public void setGameDate(String gameDate) {
        this.gameDate = gameDate;
    }

    public String getGameTime() {
        return gameTime;
    }

    public void setGameTime(String gameTime) {
        this.gameTime = gameTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCompetitionName() {
        return competitionName;
    }

    public void setCompetitionName(String competitionName) {
        this.competitionName = competitionName;
    }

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

    public String getOpponentName() {
        return opponentName;
    }

    public void setOpponentName(String opponentName) {
        this.opponentName = opponentName;
    }

    public String getHomeAway() {
        return homeAway;
    }

    public void setHomeAway(String homeAway) {
        this.homeAway = homeAway;
    }

    public String getCourt() {
        return court;
    }

    public void setCourt(String court) {
        this.court = court;
    }

    public Integer getTeamScore() {
        return teamScore;
    }

    public void setTeamScore(Integer teamScore) {
        this.teamScore = teamScore;
    }

    public Integer getOpponentScore() {
        return opponentScore;
    }

    public void setOpponentScore(Integer opponentScore) {
        this.opponentScore = opponentScore;
    }

    // Возвращает счет команды и соперника либо прочерк для будущих матчей.
    public String getScoreText() {
        if (teamScore == null || opponentScore == null) {
            return "-";
        }
        return teamScore + " : " + opponentScore;
    }

    // Определяет W/L с точки зрения выбранной команды.
    public String getResult() {
        if (!"FINISHED".equals(status) || teamScore == null || opponentScore == null) {
            return status;
        }
        if (teamScore > opponentScore) {
            return "WIN";
        }
        if (teamScore < opponentScore) {
            return "LOSS";
        }
        return "DRAW";
    }
}
