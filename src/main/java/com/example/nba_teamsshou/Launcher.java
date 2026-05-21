package com.example.nba_teamsshou;

import javafx.application.Application;

/**
 * Класс-обертка для запуска JavaFX из собранного jar/IDE без прямого вызова Application.
 */
public class Launcher {
    public static void main(String[] args) {
        Application.launch(HelloApplication.class, args);
    }
}
