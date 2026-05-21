package com.example.nba_teamsshou.ui;

import com.example.nba_teamsshou.models.Award;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.Locale;

/**
 * UI-хелпер для трофеев наград: ищет картинку и строит fallback-бейдж.
 */
public final class AwardTrophySupport {
    private static final String TROPHY_ROOT = "/com/example/nba_teamsshou/images/awards/";
    private static final String[] SUPPORTED_EXTENSIONS = {"png", "jpg", "jpeg", "gif"};

    private AwardTrophySupport() {
    }

    // Создает компактный трофей для строки таблицы наград.
    public static StackPane createCompactTrophy(Award award) {
        StackPane frame = new StackPane();
        frame.getStyleClass().add("awardListTrophyFrame");
        frame.setAlignment(Pos.CENTER);
        frame.setMinSize(62, 62);
        frame.setPrefSize(62, 62);
        frame.setMaxSize(62, 62);

        Image image = loadTrophy(award);
        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(56);
            imageView.setFitHeight(56);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.getStyleClass().add("awardListTrophyImage");
            frame.getChildren().add(imageView);
        } else {
            frame.getChildren().add(createFallbackBadge(
                    award,
                    "awardListTrophyFallback",
                    "awardListTrophyInitials",
                    "awardListTrophyMeta"
            ));
        }
        return frame;
    }

    // Заполняет крупный блок трофея на детальном экране.
    public static void applyLargeTrophy(
            Award award,
            ImageView imageView,
            StackPane fallbackPane,
            Label initialsLabel,
            Label nameLabel
    ) {
        Image image = loadTrophy(award);
        boolean hasImage = image != null;

        imageView.setImage(image);
        imageView.setVisible(hasImage);
        imageView.setManaged(hasImage);
        fallbackPane.setVisible(!hasImage);
        fallbackPane.setManaged(!hasImage);

        if (!hasImage) {
            initialsLabel.setText(abbreviationFor(award));
            nameLabel.setText(award.getAwardTypeText().toUpperCase(Locale.ROOT));
        }
    }

    // Ищет изображение по id награды, затем по slug-названию.
    public static Image loadTrophy(Award award) {
        Image image = findImage(String.valueOf(award.getAwardId()));
        if (image != null) {
            return image;
        }
        return findImage(slugify(award.getAwardName()));
    }

    // Если файла нет, показывает текстовый бейдж с аббревиатурой.
    private static StackPane createFallbackBadge(Award award, String frameClass, String initialsClass, String metaClass) {
        StackPane badge = new StackPane();
        badge.getStyleClass().add(frameClass);

        Label initials = new Label(abbreviationFor(award));
        initials.getStyleClass().add(initialsClass);

        Label meta = new Label(award.getAwardTypeText().toUpperCase(Locale.ROOT));
        meta.getStyleClass().add(metaClass);

        VBox content = new VBox(1, initials, meta);
        content.setAlignment(Pos.CENTER);
        badge.getChildren().add(content);
        return badge;
    }

    private static Image findImage(String baseName) {
        if (baseName == null || baseName.isBlank()) {
            return null;
        }

        for (String extension : SUPPORTED_EXTENSIONS) {
            URL resource = AwardTrophySupport.class.getResource(TROPHY_ROOT + baseName + "." + extension);
            if (resource == null) {
                continue;
            }

            Image image = new Image(resource.toExternalForm(), false);
            if (!image.isError()) {
                return image;
            }
        }
        return null;
    }

    private static String abbreviationFor(Award award) {
        String name = award.getAwardName();
        if (name == null || name.isBlank()) {
            return "NBA";
        }
        if (name.toLowerCase(Locale.ROOT).contains("valuable")) {
            return "MVP";
        }
        if (name.toLowerCase(Locale.ROOT).contains("champion")) {
            return "CH";
        }

        String[] parts = name.trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) {
                continue;
            }
            initials.append(part.charAt(0));
            if (initials.length() == 3) {
                break;
            }
        }
        return initials.toString().toUpperCase(Locale.ROOT);
    }

    private static String slugify(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }
}
