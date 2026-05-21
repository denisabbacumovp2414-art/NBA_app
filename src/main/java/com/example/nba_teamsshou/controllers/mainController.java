package com.example.nba_teamsshou.controllers;

import com.example.nba_teamsshou.ui.AppUiSupport;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Главный контроллер оболочки приложения: управляет боковым меню, навигацией и загрузкой экранов.
 */
public class mainController {
    // Размеры и ссылки боковой панели, которые используются при наведении и кликах по соцсетям.
    private static final double SIDEBAR_COLLAPSED_WIDTH = 86;
    private static final double SIDEBAR_EXPANDED_WIDTH = 230;
    private static final double MIN_EXPANDED_CONTENT_SCALE = 0.86;
    private static final double MAX_EXPANDED_CONTENT_SCALE = 0.94;
    private static final String INSTAGRAM_URL = "https://www.instagram.com/dnx_nba10";
    private static final String FACEBOOK_URL = "https://www.facebook.com/Denis_Abbacumov";
    private static final String TELEGRAM_URL = "https://t.me/deniss_nba";
    private static final String SOCIAL_ICON_RESOURCE_DIRECTORY = "/com/example/nba_teamsshou/images/social/";
    private static final String[] SOCIAL_ICON_EXTENSIONS = {"png", "jpg", "jpeg"};
    private static final List<Path> SOCIAL_ICON_DIRECTORIES = List.of(
            Path.of("src", "main", "resources", "com", "example", "nba_teamsshou", "images", "social"),
            Path.of("target", "classes", "com", "example", "nba_teamsshou", "images", "social")
    );
    // Масштаб нужен, чтобы контент не перекрывался расширенной боковой панелью.
    private final Scale contentScale = new Scale(1, 1, 0, 0);

    // Элементы основного каркаса и кнопки навигации из main-view.fxml.
    @FXML
    private StackPane contentPane;
    @FXML
    private VBox sidebar;
    @FXML
    private VBox navBox;
    @FXML
    private VBox socialLinksBox;
    @FXML
    private ImageView nbaLogoImageView;
    @FXML
    private Label nbaLogoFallbackLabel;
    @FXML
    private ImageView instagramIconImageView;
    @FXML
    private Label instagramIconFallbackLabel;
    @FXML
    private ImageView facebookIconImageView;
    @FXML
    private Label facebookIconFallbackLabel;
    @FXML
    private ImageView telegramIconImageView;
    @FXML
    private Label telegramIconFallbackLabel;
    @FXML
    private Button homeNavButton;
    @FXML
    private Button dashboardNavButton;
    @FXML
    private Button teamsNavButton;
    @FXML
    private Button playersNavButton;
    @FXML
    private Button gamesNavButton;
    @FXML
    private Button statisticsNavButton;
    @FXML
    private Button awardsNavButton;

    @FXML
    private void initialize() {
        configureContentScaling();
        configureSidebar();
        loadSidebarLogo();
        loadSocialIcons();
        showHome();
    }

    private void configureContentScaling() {
        contentPane.getTransforms().add(contentScale);
    }

    // Настраивает поведение бокового меню: свернуто по умолчанию, раскрывается при наведении.
    private void configureSidebar() {
        collapseSidebar();
        sidebar.setOnMouseEntered(event -> expandSidebar());
        sidebar.setOnMouseExited(event -> collapseSidebar());
    }

    private void expandSidebar() {
        sidebar.setPrefWidth(SIDEBAR_EXPANDED_WIDTH);
        sidebar.setMinWidth(SIDEBAR_EXPANDED_WIDTH);
        navBox.setVisible(true);
        navBox.setManaged(true);
        socialLinksBox.setVisible(true);
        socialLinksBox.setManaged(true);
        setContentHorizontalScale(calculateExpandedContentScale());
    }

    private void collapseSidebar() {
        sidebar.setPrefWidth(SIDEBAR_COLLAPSED_WIDTH);
        sidebar.setMinWidth(SIDEBAR_COLLAPSED_WIDTH);
        navBox.setVisible(false);
        navBox.setManaged(false);
        socialLinksBox.setVisible(false);
        socialLinksBox.setManaged(false);
        setContentHorizontalScale(1);
    }

    private double calculateExpandedContentScale() {
        double sceneWidth = contentPane.getScene() == null
                ? contentPane.getWidth() + SIDEBAR_COLLAPSED_WIDTH
                : contentPane.getScene().getWidth();
        double collapsedContentWidth = sceneWidth - SIDEBAR_COLLAPSED_WIDTH;
        double expandedContentWidth = sceneWidth - SIDEBAR_EXPANDED_WIDTH;

        if (collapsedContentWidth <= 0 || expandedContentWidth <= 0) {
            return MIN_EXPANDED_CONTENT_SCALE;
        }

        double scale = expandedContentWidth / collapsedContentWidth;
        return Math.max(MIN_EXPANDED_CONTENT_SCALE, Math.min(MAX_EXPANDED_CONTENT_SCALE, scale));
    }

    private void setContentHorizontalScale(double scale) {
        contentScale.setX(scale);
        contentScale.setY(1);
    }

    private void loadSidebarLogo() {
        URL logoUrl = getClass().getResource("/com/example/nba_teamsshou/images/nba-logo.png");
        if (logoUrl == null) {
            nbaLogoImageView.setVisible(false);
            nbaLogoFallbackLabel.setVisible(true);
            return;
        }

        Image logo = new Image(logoUrl.toExternalForm(), false);
        boolean hasLogo = !logo.isError();
        nbaLogoImageView.setImage(hasLogo ? logo : null);
        nbaLogoImageView.setVisible(hasLogo);
        nbaLogoFallbackLabel.setVisible(!hasLogo);
    }

    private void loadSocialIcons() {
        applySocialIcon("instagram", instagramIconImageView, instagramIconFallbackLabel);
        applySocialIcon("facebook", facebookIconImageView, facebookIconFallbackLabel);
        applySocialIcon("telegram", telegramIconImageView, telegramIconFallbackLabel);
    }

    private void applySocialIcon(String iconName, ImageView imageView, Label fallbackLabel) {
        Image image = loadSocialIcon(iconName);
        boolean hasImage = image != null;
        imageView.setImage(image);
        imageView.setVisible(hasImage);
        imageView.setManaged(hasImage);
        fallbackLabel.setVisible(!hasImage);
        fallbackLabel.setManaged(!hasImage);
    }

    private Image loadSocialIcon(String iconName) {
        for (Path directory : SOCIAL_ICON_DIRECTORIES) {
            for (String extension : SOCIAL_ICON_EXTENSIONS) {
                Path path = directory.resolve(iconName + "." + extension);
                if (!Files.isRegularFile(path)) {
                    continue;
                }

                Image image = createImage(path.toUri().toString());
                if (image != null) {
                    return image;
                }
            }
        }

        for (String extension : SOCIAL_ICON_EXTENSIONS) {
            URL resource = getClass().getResource(SOCIAL_ICON_RESOURCE_DIRECTORY + iconName + "." + extension);
            if (resource == null) {
                continue;
            }

            Image image = createImage(resource.toExternalForm());
            if (image != null) {
                return image;
            }
        }
        return null;
    }

    private Image createImage(String url) {
        Image image = new Image(url, 40, 40, true, true, false);
        return image.isError() ? null : image;
    }

    @FXML
    private void showHome() {
        loadView("Home-view.fxml");
        setActiveNavButton(homeNavButton);
    }

    @FXML
    private void showDashboard() {
        loadView("Dashboard-view.fxml");
        setActiveNavButton(dashboardNavButton);
    }

    @FXML
    private void showTeams() {
        loadView("Team-view.fxml");
        setActiveNavButton(teamsNavButton);
    }

    @FXML
    private void showPlayers() {
        loadView("Players-view.fxml");
        setActiveNavButton(playersNavButton);
    }

    @FXML
    private void showGames() {
        loadView("Game-view.fxml");
        setActiveNavButton(gamesNavButton);
    }

    @FXML
    private void showStatistics() {
        loadView("PlayerStats-view.fxml");
        setActiveNavButton(statisticsNavButton);
    }

    @FXML
    private void showAwards() {
        loadView("Awards-view.fxml");
        setActiveNavButton(awardsNavButton);
    }

    @FXML
    private void openInstagram() {
        openExternalUrl(INSTAGRAM_URL);
    }

    @FXML
    private void openFacebook() {
        openExternalUrl(FACEBOOK_URL);
    }

    @FXML
    private void openTelegram() {
        openExternalUrl(TELEGRAM_URL);
    }

    private void loadView(String viewName) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/example/nba_teamsshou/views/" + viewName
            ));
            Node view = loader.load();
            Object controller = loader.getController();
            if (controller instanceof HomeController homeController) {
                homeController.setOpenGamesAction(this::showGames);
            }
            contentPane.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void setActiveNavButton(Button activeButton) {
        List.of(homeNavButton, dashboardNavButton, teamsNavButton, playersNavButton, gamesNavButton, statisticsNavButton, awardsNavButton)
                .forEach(button -> button.getStyleClass().remove("navButtonActive"));
        activeButton.getStyleClass().add("navButtonActive");
    }

    private void openExternalUrl(String url) {
        try {
            URI uri = new URI(url);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(uri);
                return;
            }

            new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", uri.toString()).start();
        } catch (IOException | URISyntaxException e) {
            showOpenLinkError();
        }
    }

    private void showOpenLinkError() {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Ошибка");
        alert.setHeaderText(null);
        alert.setContentText("Не удалось открыть ссылку.");
        AppUiSupport.styleDialog(alert);
        alert.showAndWait();
    }
}
