package com.example.nba_teamsshou.models;

/**
 * Базовая модель команды из таблицы Teams.
 */
public class Team {
    private int team_id;
    private String team_name;
    private String city;
    private String arena;



    public Team(){
    }

    public Team(int team_id,String team_name, String city , String arena){
        this.team_id=team_id;
        this.team_name=team_name;
        this.city=city;
        this.arena=arena;
    }

    public int getTeam_id() {
        return team_id;
    }

    public void setTeam_id(int team_id) {
        this.team_id = team_id;
    }

    public String getTeam_name() {
        return team_name;
    }

    public void setTeam_name(String team_name) {
        this.team_name = team_name;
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
}
