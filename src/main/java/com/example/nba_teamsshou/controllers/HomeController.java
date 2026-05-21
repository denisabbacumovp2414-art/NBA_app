package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.db.DashboardDB;
import com.example.nba_teamsshou.db.GameDB;
import com.example.nba_teamsshou.models.DashboardStats;
import com.example.nba_teamsshou.models.Game;
import com.example.nba_teamsshou.models.Team;
import com.example.nba_teamsshou.ui.TeamLogoSupport;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.Cursor;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.net.URL;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Контроллер главного экрана: выводит краткую статистику, главный матч и ближайшие игры.
 */
public class HomeController {
    // Статусы и формат даты, используемые в карточках матчей на главной.
    private static final String STATUS_SCHEDULED = "SCHEDULED";
    private static final String STATUS_FINISHED = "FINISHED";
    private static final DateTimeFormatter HOME_DATE_FORMAT =
            DateTimeFormatter.ofPattern("d MMM", Locale.forLanguageTag("ru"));

    // Элементы hero-блока, счетчиков и карточек ближайших матчей.
    @FXML
    private ImageView homeHeroImageView;
    @FXML
    private Label teamsCountLabel;
    @FXML
    private Label playersCountLabel;
    @FXML
    private Label scheduledGamesLabel;
    @FXML
    private Label highlightStatusLabel;
    @FXML
    private StackPane highlightHomeLogoBox;
    @FXML
    private Label highlightHomeNameLabel;
    @FXML
    private Label highlightScoreLabel;
    @FXML
    private StackPane highlightAwayLogoBox;
    @FXML
    private Label highlightAwayNameLabel;
    @FXML
    private Label highlightCourtLabel;
    @FXML
    private Label highlightDateLabel;
    @FXML
    private Label allGamesLinkLabel;
    @FXML
    private Label upcomingDateLabel1;
    @FXML
    private StackPane upcomingHomeLogoBox1;
    @FXML
    private Label upcomingHomeNameLabel1;
    @FXML
    private StackPane upcomingAwayLogoBox1;
    @FXML
    private Label upcomingAwayNameLabel1;
    @FXML
    private Label upcomingTimeLabel1;
    @FXML
    private Label upcomingDateLabel2;
    @FXML
    private StackPane upcomingHomeLogoBox2;
    @FXML
    private Label upcomingHomeNameLabel2;
    @FXML
    private StackPane upcomingAwayLogoBox2;
    @FXML
    private Label upcomingAwayNameLabel2;
    @FXML
    private Label upcomingTimeLabel2;
    @FXML
    private Label upcomingDateLabel3;
    @FXML
    private StackPane upcomingHomeLogoBox3;
    @FXML
    private Label upcomingHomeNameLabel3;
    @FXML
    private StackPane upcomingAwayLogoBox3;
    @FXML
    private Label upcomingAwayNameLabel3;
    @FXML
    private Label upcomingTimeLabel3;

    // Данные берутся из БД, а действие навигации передается главным контроллером.
    private final GameDB gameDB = new GameDB();
    private Runnable openGamesAction;

    @FXML
    private void initialize() {
        configureAllGamesLink();
        loadHeroImage();
        loadDashboardStats();
        loadGameCards();
    }

    /**
     * Главный контроллер передает сюда действие перехода к экрану всех матчей.
     */
    public void setOpenGamesAction(Runnable openGamesAction) {
        this.openGamesAction = openGamesAction;
    }

    private void configureAllGamesLink() {
        allGamesLinkLabel.setCursor(Cursor.HAND);
        allGamesLinkLabel.setOnMouseClicked(event -> {
            if (openGamesAction != null) {
                openGamesAction.run();
            }
        });
    }

    // Ищет изображение главного баннера среди поддерживаемых расширений.
    private void loadHeroImage() {
        for (String fileName : List.of("home-hero.jpg", "home-hero.png", "home-hero.jpeg")) {
            URL heroUrl = getClass().getResource("/com/example/nba_teamsshou/images/" + fileName);
            if (heroUrl == null) {
                continue;
            }

            Image image = new Image(heroUrl.toExternalForm(), false);
            if (!image.isError()) {
                homeHeroImageView.setImage(image);
                homeHeroImageView.setVisible(true);
                homeHeroImageView.setManaged(true);
                return;
            }
        }

        homeHeroImageView.setVisible(false);
        homeHeroImageView.setManaged(false);
    }

    private void loadDashboardStats() {
        DashboardStats stats = new DashboardDB().getDashboardStats();
        teamsCountLabel.setText(String.valueOf(stats.getTeamsCount()));
        playersCountLabel.setText(String.valueOf(stats.getPlayersCount()));
        scheduledGamesLabel.setText(String.valueOf(stats.getScheduledGamesCount()));
    }

    private void loadGameCards() {
        ObservableList<Game> games = gameDB.getGames();
        Game highlight = findHighlightGame(games);
        showHighlightGame(highlight);

        List<Game> upcoming = games.stream()
                .filter(game -> STATUS_SCHEDULED.equals(game.getStatus()))
                .limit(3)
                .toList();

        showUpcomingGame(0, upcoming.size() > 0 ? upcoming.get(0) : null);
        showUpcomingGame(1, upcoming.size() > 1 ? upcoming.get(1) : null);
        showUpcomingGame(2, upcoming.size() > 2 ? upcoming.get(2) : null);
    }

    private Game findHighlightGame(ObservableList<Game> games) {
        for (Game game : games) {
            if (STATUS_SCHEDULED.equals(game.getStatus())) {
                return game;
            }
        }

        return games.isEmpty() ? null : games.getFirst();
    }

    private void showHighlightGame(Game game) {
        if (game == null) {
            highlightStatusLabel.setText("NO GAME");
            highlightHomeLogoBox.getChildren().clear();
            highlightHomeNameLabel.setText("-");
            highlightScoreLabel.setText("- : -");
            highlightAwayLogoBox.getChildren().clear();
            highlightAwayNameLabel.setText("-");
            highlightCourtLabel.setText("-");
            highlightDateLabel.setText("-");
            return;
        }

        highlightStatusLabel.setText(STATUS_FINISHED.equals(game.getStatus()) ? "FINAL" : "NEXT");
        highlightHomeLogoBox.getChildren().setAll(TeamLogoSupport.createCompactLogo(buildTeam(game.getTeam1_id(), game.getHomeTeamName()), null));
        highlightHomeNameLabel.setText(valueOrDash(game.getHomeTeamName()));
        highlightScoreLabel.setText(game.getScoreText());
        highlightAwayLogoBox.getChildren().setAll(TeamLogoSupport.createCompactLogo(buildTeam(game.getTeam2_id(), game.getAwayTeamName()), null));
        highlightAwayNameLabel.setText(valueOrDash(game.getAwayTeamName()));
        highlightCourtLabel.setText(valueOrDash(game.getCourt()));
        highlightDateLabel.setText(formatDate(game.getGame_date()) + " · " + formatTime(game.getGame_time()));
    }

    private void showUpcomingGame(int index, Game game) {
        Label dateLabel = switch (index) {
            case 0 -> upcomingDateLabel1;
            case 1 -> upcomingDateLabel2;
            default -> upcomingDateLabel3;
        };
        StackPane homeLogoBox = switch (index) {
            case 0 -> upcomingHomeLogoBox1;
            case 1 -> upcomingHomeLogoBox2;
            default -> upcomingHomeLogoBox3;
        };
        Label homeNameLabel = switch (index) {
            case 0 -> upcomingHomeNameLabel1;
            case 1 -> upcomingHomeNameLabel2;
            default -> upcomingHomeNameLabel3;
        };
        StackPane awayLogoBox = switch (index) {
            case 0 -> upcomingAwayLogoBox1;
            case 1 -> upcomingAwayLogoBox2;
            default -> upcomingAwayLogoBox3;
        };
        Label awayNameLabel = switch (index) {
            case 0 -> upcomingAwayNameLabel1;
            case 1 -> upcomingAwayNameLabel2;
            default -> upcomingAwayNameLabel3;
        };
        Label timeLabel = switch (index) {
            case 0 -> upcomingTimeLabel1;
            case 1 -> upcomingTimeLabel2;
            default -> upcomingTimeLabel3;
        };

        if (game == null) {
            dateLabel.setText("-");
            homeLogoBox.getChildren().clear();
            homeNameLabel.setText("-");
            awayLogoBox.getChildren().clear();
            awayNameLabel.setText("-");
            timeLabel.setText("-");
            return;
        }

        dateLabel.setText(formatDate(game.getGame_date()));
        homeLogoBox.getChildren().setAll(TeamLogoSupport.createCompactLogo(buildTeam(game.getTeam1_id(), game.getHomeTeamName()), null));
        homeNameLabel.setText(valueOrDash(game.getHomeTeamName()));
        awayLogoBox.getChildren().setAll(TeamLogoSupport.createCompactLogo(buildTeam(game.getTeam2_id(), game.getAwayTeamName()), null));
        awayNameLabel.setText(valueOrDash(game.getAwayTeamName()));
        timeLabel.setText(formatTime(game.getGame_time()));
    }

    private Team buildTeam(int teamId, String teamName) {
        Team team = new Team();
        team.setTeam_id(teamId);
        team.setTeam_name(teamName);
        team.setCity("");
        team.setArena("");
        return team;
    }

    private String formatDate(String value) {
        try {
            return LocalDate.parse(value).format(HOME_DATE_FORMAT);
        } catch (Exception e) {
            return valueOrDash(value);
        }
    }

    private String formatTime(String value) {
        try {
            LocalTime time = LocalTime.parse(value);
            return String.format("%02d:%02d", time.getHour(), time.getMinute());
        } catch (Exception e) {
            if (value == null || value.isBlank()) {
                return "-";
            }
            return value.length() >= 5 ? value.substring(0, 5) : value;
        }
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() || "null".equals(value) ? "-" : value;
    }
}
