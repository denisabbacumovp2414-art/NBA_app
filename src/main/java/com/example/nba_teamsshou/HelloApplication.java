package com.example.nba_teamsshou;

import com.example.nba_teamsshou.ui.AppUiSupport;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Главная точка входа JavaFX-приложения: загружает основной FXML, подключает CSS и показывает главное окно.
 */
public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(HelloApplication.class.getResource(
                "/com/example/nba_teamsshou/views/main-view.fxml"
        ));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 760);
        scene.getStylesheets().add(String.valueOf(HelloApplication.class.getResource(
                "/com/example/nba_teamsshou/css/style.css"
        )));
        stage.setTitle("NBA Teams");
        stage.setMinWidth(1000);
        stage.setMinHeight(680);
        stage.setScene(scene);
        stage.setMaximized(true);
        AppUiSupport.applyAppIcon(stage);
        stage.show();
    }
}
