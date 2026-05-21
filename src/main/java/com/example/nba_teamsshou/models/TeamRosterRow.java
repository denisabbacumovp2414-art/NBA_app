package com.example.nba_teamsshou.models;

/**
 * Строка состава команды: объединяет данные команды и игрока для детального экрана.
 */
public class TeamRosterRow {
    private int teamId;
    private String teamName;
    private String city;
    private String arena;
    private int playerId;
    private String namePlayers;
    private int age;
    private String position;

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

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getArena() {
        return arena;
    }

    public void setArena(String arena) {
        this.arena = arena;
    }

    public int getPlayerId() {
        return playerId;
    }

    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public String getNamePlayers() {
        return namePlayers;
    }

    public void setNamePlayers(String namePlayers) {
        this.namePlayers = namePlayers;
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
}
