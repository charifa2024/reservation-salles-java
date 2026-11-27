package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static final String URL =
        "jdbc:mysql://localhost:3307/ReservationDB?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "reservation";
    private static final String PASSWORD = "reservation123";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    
    public static void main(String[] args) {
        try (Connection c = getConnection()) {
            System.out.println("Connexion réussie à " + c.getCatalog());
        } catch (SQLException e) {
            System.out.println("Erreur : " + e.getMessage());
        }
    }
}
