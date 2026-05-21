package com.example.nba_teamsshou.models;

/**
 * Базовая модель строки PlayerStats: показатели игрока в конкретном матче.
 */
public class PlayerStats {
    private int stat_id;
    private int id_game;
    private int player_id;
    private int points;
    private int rebounds;
    private int assists;
    private double minutes_played;



    public PlayerStats() {
    }

    public PlayerStats(int stat_id, int id_game, int player_id, int points, int rebounds, int assists, double minutes_played) {
        this.stat_id = stat_id;
        this.id_game = id_game;
        this.player_id = player_id;
        this.points = points;
        this.rebounds = rebounds;
        this.assists = assists;
        this.minutes_played = minutes_played;
    }

    public int getStat_id() {
        return stat_id;
    }

    public void setStat_id(int stat_id) {
        this.stat_id = stat_id;
    }

    public int getId_game() {
        return id_game;
    }

    public void setId_game(int id_game) {
        this.id_game = id_game;
    }

    public int getPlayer_id() {
        return player_id;
    }

    public void setPlayer_id(int player_id) {
        this.player_id = player_id;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getRebounds() {
        return rebounds;
    }

    public void setRebounds(int rebounds) {
        this.rebounds = rebounds;
    }

    public int getAssists() {
        return assists;
    }

    public void setAssists(int assists) {
        this.assists = assists;
    }

    public double getMinutes_played() {
        return minutes_played;
    }

    public void setMinutes_played(double minutes_played) {
        this.minutes_played = minutes_played;
    }
}
