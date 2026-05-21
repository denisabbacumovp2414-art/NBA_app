package com.example.nba_teamsshou.ui;

import com.example.nba_teamsshou.models.Game;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Рендерит блок счета по четвертям для превью и детальной карточки матча.
 */
public final class GamePeriodScoreSupport {
    private static final String[] PERIOD_LABELS = {"Q1", "Q2", "Q3", "Q4"};

    private GamePeriodScoreSupport() {
    }

    // Полностью очищает контейнер и строит четыре строки Q1-Q4.
    public static void render(VBox container, Game game) {
        if (container == null) {
            return;
        }

        container.getChildren().clear();
        Integer[] homeScores = game == null ? emptyPeriodScores() : game.getHomePeriodScores();
        Integer[] awayScores = game == null ? emptyPeriodScores() : game.getAwayPeriodScores();

        for (int i = 0; i < Game.PERIOD_COUNT; i++) {
            container.getChildren().add(createPeriodRow(PERIOD_LABELS[i], homeScores[i], awayScores[i]));
        }
    }

    private static HBox createPeriodRow(String periodLabelText, Integer homeScore, Integer awayScore) {
        Label periodLabel = new Label(periodLabelText);
        periodLabel.getStyleClass().add("periodScorePeriod");

        Label scoreLabel = new Label(formatScore(homeScore) + " : " + formatScore(awayScore));
        scoreLabel.getStyleClass().add("periodScoreValue");

        HBox row = new HBox(8.0, periodLabel, scoreLabel);
        row.setAlignment(Pos.CENTER);
        row.getStyleClass().add("periodScoreRow");
        return row;
    }

    private static Integer[] emptyPeriodScores() {
        return new Integer[Game.PERIOD_COUNT];
    }

    private static String formatScore(Integer score) {
        return score == null ? "-" : String.valueOf(score);
    }
}
