package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;
import java.io.InputStream;

public class DBConnection {
    public static Connection getConnection() throws Exception {
        Properties props = new Properties();
        InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties");
        if (in == null) {
            throw new RuntimeException("Файл db.properties не знайдено");
        }
        props.load(in);
        return DriverManager.getConnection(
                props.getProperty("db.url"),
                props.getProperty("db.user"),
                props.getProperty("db.password")
        );
    }
}