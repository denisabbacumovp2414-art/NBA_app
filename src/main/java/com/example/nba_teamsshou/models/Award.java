package com.example.nba_teamsshou.models;

/**
 * Модель награды: хранит данные самой награды и уже подготовленную информацию о получателе.
 */
public class Award {
    // Поля соответствуют таблице Awards и JOIN-данным игрока или команды.
    private int awardId;
    private String awardName;
    private String awardType;
    private String season;
    private String awardDate;
    private String description;
    private Integer playerId;
    private String namePlayers;
    private String position;
    private Integer teamId;
    private String teamName;
    private String city;
    private String recipientName;

    public int getAwardId() {
        return awardId;
    }

    public void setAwardId(int awardId) {
        this.awardId = awardId;
    }

    public String getAwardName() {
        return awardName;
    }

    public void setAwardName(String awardName) {
        this.awardName = awardName;
    }

    public String getAwardType() {
        return awardType;
    }

    public void setAwardType(String awardType) {
        this.awardType = awardType;
    }

    public String getSeason() {
        return season;
    }

    public void setSeason(String season) {
        this.season = season;
    }

    public String getAwardDate() {
        return awardDate;
    }

    public void setAwardDate(String awardDate) {
        this.awardDate = awardDate;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getPlayerId() {
        return playerId;
    }

    public void setPlayerId(Integer playerId) {
        this.playerId = playerId;
    }

    public String getNamePlayers() {
        return namePlayers;
    }

    public void setNamePlayers(String namePlayers) {
        this.namePlayers = namePlayers;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public Integer getTeamId() {
        return teamId;
    }

    public void setTeamId(Integer teamId) {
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

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getAwardTypeText() {
        if ("PLAYER".equals(awardType)) {
            return "Игрок";
        }
        if ("TEAM".equals(awardType)) {
            return "Команда";
        }
        return awardType == null || awardType.isBlank() ? "-" : awardType;
    }

    public String getRecipientMeta() {
        if ("PLAYER".equals(awardType)) {
            return position == null || position.isBlank() ? "Игрок" : position;
        }
        if ("TEAM".equals(awardType)) {
            return city == null || city.isBlank() ? "Команда" : city;
        }
        return "-";
    }

    public String getAwardDateText() {
        return awardDate == null || awardDate.isBlank() || "null".equals(awardDate) ? "-" : awardDate;
    }

    public String getDescriptionText() {
        return description == null || description.isBlank() ? "-" : description;
    }
}
