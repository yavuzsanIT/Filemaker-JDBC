package com.example.filemaker;

import java.sql.*;
import java.util.Properties;

import helpers.ConfigReader;

/**
 * Simple FileMaker JDBC example.
 *
 * Notes:
 * - You must obtain the FileMaker JDBC driver jar (fmjdbc.jar) from your
 * FileMaker installation
 * and place it on the classpath (for example: lib/fmjdbc.jar) before running.
 * - The database name provided in config.properties will be inserted into the
 * JDBC URL.
 */
public class Main {
    public static void main(String[] args) {

        Properties cfg = ConfigReader.readConfig();
        if (cfg == null) {
            System.err.println("Error reading configuration. Exiting.");
            return;
        }

        String host = cfg.getProperty("host");
        String database = cfg.getProperty("database");
        String user = cfg.getProperty("user");
        String password = cfg.getProperty("password");

        // Use jdbc:filemaker:// format which is recognized by the FileMaker JDBC driver
        // Basic handling for spaces in DB name. If your DB name contains special
        // characters,
        // consider encoding or renaming for URL safety.
        String url = "jdbc:filemaker://" + host + "/" + database;

        System.out.println("Connecting to FileMaker: " + url);

        try {
            // Load the FileMaker JDBC driver class. This class is provided by fmjdbc.jar.
            System.out.println("Loading FileMaker JDBC driver class...");
            Class<?> driverClass = Class.forName("com.filemaker.jdbc.Driver");
            System.out.println("Driver class loaded: " + driverClass.getName());

            System.out.println("Attempting connection to: " + url);
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                System.out.println("Connected. Querying table orjNo...");

                String sql = "SELECT * FROM \"orjNo\""; // quoted table name
                try (PreparedStatement ps = conn.prepareStatement(sql);
                        ResultSet rs = ps.executeQuery()) {
                    ResultSetMetaData md = rs.getMetaData();
                    int cols = md.getColumnCount();
                    

                    // Print header
                    for (int i = 1; i <= cols; i++) {
                        System.out.print(md.getColumnLabel(i));
                        if (i < cols)
                            System.out.print(" | ");
                    }
                    System.out.println();

                    // print type of columns
                    for (int i = 1; i <= cols; i++) {
                        System.out.print(md.getColumnTypeName(i));
                        if (i < cols)
                            System.out.print(" | ");
                    }
                    System.out.println();

                    // Print rows
                    //while (rs.next()) {
                    //    for (int i = 1; i <= cols; i++) {
                    //        Object v = rs.getObject(i);
                    //        System.out.print(v == null ? "NULL" : v.toString());
                    //        if (i < cols)
                    //            System.out.print(" | ");
                    //    }
                    //    System.out.println();
                    //}
                }
            }
        } catch (ClassNotFoundException e) {
            System.err.println("FileMaker JDBC driver class not found. Make sure fmjdbc.jar is on the classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("SQL/connection error:");
            e.printStackTrace();
        }
    }
}
