package com.example.nba_teamsshou.ui;

import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.net.URL;

/**
 * Общие UI-настройки приложения: иконка окна и единый стиль диалогов.
 */
public final class AppUiSupport {
    private static final String APP_ICON_PATH = "/com/example/nba_teamsshou/images/nba-logo.png";
    private static final String APP_STYLESHEET_PATH = "/com/example/nba_teamsshou/css/style.css";

    private static Image appIcon;

    private AppUiSupport() {
    }

    // Устанавливает NBA-иконку на окно, если ресурс найден.
    public static void applyAppIcon(Stage stage) {
        Image icon = loadAppIcon();
        if (stage != null && icon != null) {
            stage.getIcons().setAll(icon);
        }
    }

    // Подключает CSS и иконку к стандартным JavaFX-диалогам.
    public static void styleDialog(Dialog<?> dialog) {
        if (dialog == null) {
            return;
        }

        DialogPane dialogPane = dialog.getDialogPane();
        addAppStylesheet(dialogPane);
        if (!dialogPane.getStyleClass().contains("appDialog")) {
            dialogPane.getStyleClass().add("appDialog");
        }
        dialog.setOnShown(event -> applyWindowIcon(dialogPane.getScene() == null
                ? null
                : dialogPane.getScene().getWindow()));
    }

    private static void addAppStylesheet(DialogPane dialogPane) {
        URL stylesheetUrl = AppUiSupport.class.getResource(APP_STYLESHEET_PATH);
        if (stylesheetUrl == null) {
            return;
        }

        String stylesheet = stylesheetUrl.toExternalForm();
        if (!dialogPane.getStylesheets().contains(stylesheet)) {
            dialogPane.getStylesheets().add(stylesheet);
        }
    }

    private static void applyWindowIcon(Window window) {
        if (window instanceof Stage stage) {
            applyAppIcon(stage);
        }
    }

    private static Image loadAppIcon() {
        if (appIcon != null) {
            return appIcon;
        }

        URL iconUrl = AppUiSupport.class.getResource(APP_ICON_PATH);
        if (iconUrl == null) {
            return null;
        }

        Image image = new Image(iconUrl.toExternalForm(), false);
        if (!image.isError()) {
            appIcon = image;
        }
        return appIcon;
    }
}
