package com.example.nba_teamsshou.ui;

import com.example.nba_teamsshou.models.Team;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.Locale;
import java.util.Map;

/**
 * UI-хелпер логотипов команд: картинки, аббревиатуры, цвета и fallback-бейджи.
 */
public final class TeamLogoSupport {
    private static final String LOGO_ROOT = "/com/example/nba_teamsshou/images/teams/";
    private static final String[] SUPPORTED_EXTENSIONS = {"png", "jpg", "jpeg", "gif"};

    // Аббревиатуры и цвета нужны для fallback, если файл логотипа отсутствует.
    private static final Map<String, String> TEAM_ABBREVIATIONS = Map.ofEntries(
            Map.entry("Lakers", "LAL"),
            Map.entry("Warriors", "GSW"),
            Map.entry("Nets", "BKN"),
            Map.entry("Bulls", "CHI"),
            Map.entry("Heat", "MIA"),
            Map.entry("Celtics", "BOS"),
            Map.entry("Suns", "PHX"),
            Map.entry("Mavericks", "DAL"),
            Map.entry("Nuggets", "DEN"),
            Map.entry("Clippers", "LAC"),
            Map.entry("Knicks", "NYK"),
            Map.entry("Bucks", "MIL"),
            Map.entry("76ers", "PHI"),
            Map.entry("Spurs", "SAS"),
            Map.entry("Raptors", "TOR"),
            Map.entry("Hawks", "ATL"),
            Map.entry("Kings", "SAC"),
            Map.entry("Magic", "ORL"),
            Map.entry("Grizzlies", "MEM"),
            Map.entry("Thunder", "OKC")
    );

    private static final Map<String, TeamColors> TEAM_COLORS = Map.ofEntries(
            Map.entry("Lakers", new TeamColors("#552583", "#fdb927", "#ffffff")),
            Map.entry("Warriors", new TeamColors("#1d428a", "#ffc72c", "#ffffff")),
            Map.entry("Nets", new TeamColors("#0f1115", "#ffffff", "#ffffff")),
            Map.entry("Bulls", new TeamColors("#ce1141", "#ffffff", "#ffffff")),
            Map.entry("Heat", new TeamColors("#98002e", "#f9a01b", "#ffffff")),
            Map.entry("Celtics", new TeamColors("#007a33", "#ba9653", "#ffffff")),
            Map.entry("Suns", new TeamColors("#1d1160", "#e56020", "#ffffff")),
            Map.entry("Mavericks", new TeamColors("#00538c", "#b8c4ca", "#ffffff")),
            Map.entry("Nuggets", new TeamColors("#0e2240", "#fec524", "#ffffff")),
            Map.entry("Clippers", new TeamColors("#c8102e", "#1d428a", "#ffffff")),
            Map.entry("Knicks", new TeamColors("#006bb6", "#f58426", "#ffffff")),
            Map.entry("Bucks", new TeamColors("#00471b", "#eee1c6", "#ffffff")),
            Map.entry("76ers", new TeamColors("#006bb6", "#ed174c", "#ffffff")),
            Map.entry("Spurs", new TeamColors("#101113", "#c4ced4", "#ffffff")),
            Map.entry("Raptors", new TeamColors("#ce1141", "#000000", "#ffffff")),
            Map.entry("Hawks", new TeamColors("#e03a3e", "#c1d32f", "#ffffff")),
            Map.entry("Kings", new TeamColors("#5a2d81", "#63727a", "#ffffff")),
            Map.entry("Magic", new TeamColors("#0077c0", "#c4ced4", "#ffffff")),
            Map.entry("Grizzlies", new TeamColors("#5d76a9", "#f5b112", "#ffffff")),
            Map.entry("Thunder", new TeamColors("#007ac1", "#ef3b24", "#ffffff"))
    );

    private TeamLogoSupport() {
    }

    // Создает компактный логотип для таблиц; при наличии callback делает его кликабельным.
    public static StackPane createCompactLogo(Team team, Runnable onOpen) {
        StackPane frame = new StackPane();
        frame.getStyleClass().add("teamListLogoFrame");
        frame.setAlignment(Pos.CENTER);
        frame.setMinSize(62, 62);
        frame.setPrefSize(62, 62);
        frame.setMaxSize(62, 62);

        Image image = loadLogo(team);
        if (image != null) {
            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(56);
            imageView.setFitHeight(56);
            imageView.setPreserveRatio(true);
            imageView.setSmooth(true);
            imageView.getStyleClass().add("teamListLogoImage");
            frame.getChildren().add(imageView);
        } else {
            frame.getChildren().add(createFallbackBadge(team, "teamListLogoFallback", "teamListLogoInitials", "teamListLogoName"));
        }

        if (onOpen != null) {
            frame.getStyleClass().add("clickableTeamLogo");
            frame.setOnMouseClicked(event -> onOpen.run());
        }

        return frame;
    }

    // Заполняет крупный логотип на карточке команды или матча.
    public static void applyLargeLogo(
            Team team,
            ImageView imageView,
            StackPane fallbackPane,
            Label initialsLabel,
            Label nameLabel
    ) {
        Image image = loadLogo(team);
        boolean hasImage = image != null;

        imageView.setImage(image);
        imageView.setVisible(hasImage);
        imageView.setManaged(hasImage);
        fallbackPane.setVisible(!hasImage);
        fallbackPane.setManaged(!hasImage);

        if (!hasImage) {
            TeamColors colors = colorsFor(team);
            initialsLabel.setText(abbreviationFor(team));
            nameLabel.setText(valueOrDash(team.getTeam_name()).toUpperCase(Locale.ROOT));
            fallbackPane.setStyle("-fx-background-color: " + colors.background()
                    + "; -fx-border-color: " + colors.accent() + ";");
            initialsLabel.setStyle("-fx-text-fill: " + colors.text() + ";");
            nameLabel.setStyle("-fx-text-fill: " + colors.accent() + ";");
        }
    }

    public static String abbreviationFor(Team team) {
        String teamName = valueOrDash(team.getTeam_name());
        return TEAM_ABBREVIATIONS.getOrDefault(teamName, buildInitials(team));
    }

    public static TeamColors colorsFor(Team team) {
        return TEAM_COLORS.getOrDefault(valueOrDash(team.getTeam_name()), new TeamColors("#20242c", "#f28c28", "#ffffff"));
    }

    // Ищет логотип по id команды, затем по slug имени.
    public static Image loadLogo(Team team) {
        String idBase = String.valueOf(team.getTeam_id());
        String slugBase = slugify(team.getTeam_name());

        Image image = findImage(idBase);
        if (image != null) {
            return image;
        }
        if (!slugBase.isBlank()) {
            return findImage(slugBase);
        }
        return null;
    }

    // Текстовый бейдж подставляется, когда файла логотипа нет.
    private static StackPane createFallbackBadge(Team team, String frameClass, String initialsClass, String nameClass) {
        TeamColors colors = colorsFor(team);
        StackPane badge = new StackPane();
        badge.getStyleClass().add(frameClass);
        badge.setStyle("-fx-background-color: " + colors.background()
                + "; -fx-border-color: " + colors.accent() + ";");

        Label initials = new Label(abbreviationFor(team));
        initials.getStyleClass().add(initialsClass);
        initials.setStyle("-fx-text-fill: " + colors.text() + ";");

        Label name = new Label(valueOrDash(team.getTeam_name()).toUpperCase(Locale.ROOT));
        name.getStyleClass().add(nameClass);
        name.setStyle("-fx-text-fill: " + colors.accent() + ";");

        VBox content = new VBox(1, initials, name);
        content.setAlignment(Pos.CENTER);
        badge.getChildren().add(content);
        return badge;
    }

    private static Image findImage(String baseName) {
        for (String extension : SUPPORTED_EXTENSIONS) {
            URL resource = TeamLogoSupport.class.getResource(LOGO_ROOT + baseName + "." + extension);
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

    private static String slugify(String value) {
        if (value == null || value.isBlank()) {
            return "";
        }
        return value.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
    }

    private static String buildInitials(Team team) {
        String city = valueOrDash(team.getCity());
        String name = valueOrDash(team.getTeam_name());
        String first = city.isEmpty() || "-".equals(city) ? "" : city.substring(0, 1);
        String second = name.isEmpty() || "-".equals(name) ? "" : name.substring(0, 1);
        return (first + second).toUpperCase(Locale.ROOT);
    }

    private static String valueOrDash(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    /**
     * Цветовая схема fallback-логотипа.
     */
    public record TeamColors(String background, String accent, String text) {
    }
}
