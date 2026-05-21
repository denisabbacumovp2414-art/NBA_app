package com.example.nba_teamsshou.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Центральная фабрика JDBC-подключений к локальной базе SQL Server NBA_Teams_App.
 */
public class DataBaseConnection {
    private static final String DB_URL = "jdbc:sqlserver://localhost:1433;"
            + "databaseName=NBA_Teams_App;"
            + "integratedSecurity=true;"
            + "encrypt=true;"
            + "trustServerCertificate=true;";

    // Создает новое соединение; вызывающий код закрывает его через try-with-resources.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
}
