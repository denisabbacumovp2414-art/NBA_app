// Описывает модуль JavaFX-приложения и явно открывает пакеты для FXML/таблиц.
module com.example.nba_teamsshou {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires java.desktop;
    requires com.microsoft.sqlserver.jdbc;

    opens com.example.nba_teamsshou to javafx.fxml;
    exports com.example.nba_teamsshou;
    exports com.example.nba_teamsshou.controllers;
    opens com.example.nba_teamsshou.controllers to javafx.fxml;
    exports com.example.nba_teamsshou.models;
    opens com.example.nba_teamsshou.models to javafx.base;
}
