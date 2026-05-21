package com.example.nba_teamsshou.models;

/**
 * Базовая модель игрока, напрямую повторяющая поля таблицы Players.
 */
public class Players {
    private int player_id;
    private String name_players;
    private int age;
    private String position;
    private int team_id;

    public Players() {
    }

    public Players(int player_id, String name_players, int age, String position, int team_id) {
        this.player_id = player_id;
        this.name_players = name_players;
        this.age = age;
        this.position = position;
        this.team_id = team_id;
    }

    public int getPlayer_id() {
        return player_id;
    }

    public void setPlayer_id(int player_id) {
        this.player_id = player_id;
    }

    public String getName_players() {
        return name_players;
    }

    public void setName_players(String name_players) {
        this.name_players = name_players;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public int getTeam_id() {
        return team_id;
    }

    public void setTeam_id(int team_id) {
        this.team_id = team_id;
    }
}
