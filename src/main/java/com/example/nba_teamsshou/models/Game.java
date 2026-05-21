package com.example.nba_teamsshou.models;

/**
 * Модель матча: базовые поля игры, команды, счет, статус и подготовленные значения для UI.
 */
public class Game {
    public static final int PERIOD_COUNT = 4;

    // Числовые id соответствуют таблицам Game, Teams и Competition.
    private int id_game;
    private int team1_id;
    private int team2_id;
    private int id_competition;
    private String game_date;
    private String game_time;
    private String court;
    private Integer home_score;
    private Integer away_score;
    private String status;
    private String season;
    private String homeTeamName;
    private String awayTeamName;
    private String homeTeamCity;
    private String awayTeamCity;
    private String competitionName;

    public Game() {
    }

    public int getId_game() {
        return id_game;
    }

    public void setId_game(int id_game) {
        this.id_game = id_game;
    }

    public int getTeam1_id() {
        return team1_id;
    }

    public void setTeam1_id(int team1_id) {
        this.team1_id = team1_id;
    }

    public int getTeam2_id() {
        return team2_id;
    }

    public void setTeam2_id(int team2_id) {
        this.team2_id = team2_id;
    }

    public int getId_competition() {
        return id_competition;
    }

    public void setId_competition(int id_competition) {
        this.id_competition = id_competition;
    }

    public String getGame_date() {
        return game_date;
    }

    public void setGame_date(String game_date) {
        this.game_date = game_date;
    }

    public String getGame_time() {
        return game_time;
    }

    public void setGame_time(String game_time) {
        this.game_time = game_time;
    }

    public String getCourt() {
        return court;
    }

    public void setCourt(String court) {
        this.court = court;
    }

    public Integer getHome_score() {
        return home_score;
    }

    public void setHome_score(Integer home_score) {
        this.home_score = home_score;
    }

    public Integer getAway_score() {
        return away_score;
    }

    public void setAway_score(Integer away_score) {
        this.away_score = away_score;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public String getHomeTeamName() {
        return homeTeamName;
    }

    public void setHomeTeamName(String homeTeamName) {
        this.homeTeamName = homeTeamName;
    }

    public String getAwayTeamName() {
        return awayTeamName;
    }

    public void setAwayTeamName(String awayTeamName) {
        this.awayTeamName = awayTeamName;
    }

    public String getHomeTeamCity() {
        return homeTeamCity;
    }

    public void setHomeTeamCity(String homeTeamCity) {
        this.homeTeamCity = homeTeamCity;
    }

    public String getAwayTeamCity() {
        return awayTeamCity;
    }

    public void setAwayTeamCity(String awayTeamCity) {
        this.awayTeamCity = awayTeamCity;
    }

    public String getCompetitionName() {
        return competitionName;
    }

    public void setCompetitionName(String competitionName) {
        this.competitionName = competitionName;
    }

    // Формирует счет или прочерк, если матч еще не завершен.
    public String getScoreText() {
        if (home_score == null || away_score == null) {
            return "-";
        }
        return home_score + " : " + away_score;
    }

    // Псевдо-разбивка счета по четвертям нужна для визуального блока матча.
    public Integer[] getHomePeriodScores() {
        return splitScoreByPeriods(home_score, true);
    }

    public Integer[] getAwayPeriodScores() {
        return splitScoreByPeriods(away_score, false);
    }

    // Возвращает человекочитаемую пару команд для таблиц и заголовков.
    public String getMatchup() {
        return homeTeamName + " vs " + awayTeamName;
    }

    // Делит итоговый счет на четыре части без хранения отдельных четвертей в БД.
    private Integer[] splitScoreByPeriods(Integer totalScore, boolean homeTeam) {
        Integer[] periodScores = new Integer[PERIOD_COUNT];
        if (totalScore == null) {
            return periodScores;
        }

        int baseScore = totalScore / PERIOD_COUNT;
        int remainder = totalScore % PERIOD_COUNT;
        for (int i = 0; i < PERIOD_COUNT; i++) {
            periodScores[i] = baseScore;
        }

        int[] extraPointOrder = homeTeam ? new int[]{0, 2, 1, 3} : new int[]{1, 3, 0, 2};
        for (int i = 0; i < remainder; i++) {
            int periodIndex = extraPointOrder[i];
            periodScores[periodIndex] = periodScores[periodIndex] + 1;
        }

        return periodScores;
    }
}
