package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.models.Award;
import com.example.nba_teamsshou.ui.AwardTrophySupport;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

/**
 * Контроллер окна с подробной информацией о награде и ее получателе.
 */
public class AwardDetailController {
    // Элементы FXML, которые заполняются при открытии карточки награды.
    @FXML
    private ImageView awardTrophyImageView;
    @FXML
    private StackPane awardTrophyFallbackPane;
    @FXML
    private Label awardTrophyInitialsLabel;
    @FXML
    private Label awardTrophyNameLabel;
    @FXML
    private Label awardTitleLabel;
    @FXML
    private Label awardRecipientLabel;
    @FXML
    private Label awardRecipientMetaLabel;
    @FXML
    private Label awardSeasonLabel;
    @FXML
    private Label awardTypeLabel;
    @FXML
    private Label awardDateLabel;
    @FXML
    private Label awardDescriptionLabel;
    @FXML
    private Label recipientTextTitleLabel;
    @FXML
    private Label recipientTextLabel;

    /**
     * Получает выбранную награду из списка и переносит ее данные на экран.
     */
    public void setAward(Award award) {
        AwardTrophySupport.applyLargeTrophy(
                award,
                awardTrophyImageView,
                awardTrophyFallbackPane,
                awardTrophyInitialsLabel,
                awardTrophyNameLabel
        );

        awardTitleLabel.setText(valueOrDash(award.getAwardName()));
        awardRecipientLabel.setText(valueOrDash(award.getRecipientName()));
        awardRecipientMetaLabel.setText(award.getRecipientMeta());
        awardSeasonLabel.setText(valueOrDash(award.getSeason()));
        awardTypeLabel.setText(award.getAwardTypeText());
        awardDateLabel.setText(award.getAwardDateText());
        awardDescriptionLabel.setText(award.getDescriptionText());
        recipientTextTitleLabel.setText("PLAYER".equals(award.getAwardType())
                ? "Текст игрока"
                : "Текст команды");
        recipientTextLabel.setText(buildRecipientText(award));
    }

    // Формирует короткий текст от лица игрока или команды для блока описания.
    private String buildRecipientText(Award award) {
        String recipient = valueOrDash(award.getRecipientName());
        String season = valueOrDash(award.getSeason());

        if ("PLAYER".equals(award.getAwardType())) {
            return recipient + ": Эта награда для меня - результат работы всей команды в сезоне "
                    + season + ". Спасибо партнерам, тренерам и болельщикам за поддержку.";
        }

        return recipient + ": Эта награда принадлежит каждому игроку и каждому человеку в клубе. "
                + "Сезон " + season + " показал наш характер, дисциплину и командную работу.";
    }

    private String valueOrDash(String value) {
        return value == null || value.isBlank() || "null".equals(value) ? "-" : value;
    }
}
