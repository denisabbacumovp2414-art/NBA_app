package com.example.nba_teamsshou.models;

/**
 * Справочная модель соревнования/турнира, к которому привязан матч.
 */
public class Competition {
    private int id_competition;
    private String namec;

    public Competition() {
    }
    public Competition(int id_competition, String namec){
        this.id_competition = id_competition;
        this.namec = namec;
    }

    public int getId_competition() {
        return id_competition;
    }

    public void setId_competition(int id_competition) {
        this.id_competition = id_competition;
    }

    public String getNamec() {
        return namec;
    }

    public void setNamec(String namec) {
        this.namec = namec;
    }
}
