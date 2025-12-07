package streetFoot;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public class DBManager {

    private static final String URL = "jdbc:sqlite:streetfoot_db.db";

    public Connection connect() {
        Connection conn = null;
        try {
            conn = DriverManager.getConnection(URL);
        } catch (SQLException e) {
            System.err.println("Erreur de connexion a la BDD: " + e.getMessage());
        }
        return conn;
    }

    public void initializeDB() {
        String sql = "CREATE TABLE IF NOT EXISTS Matchs (id INTEGER PRIMARY KEY, equipeA TEXT, scoreA INTEGER, equipeB TEXT, scoreB INTEGER, dateSimulation TEXT);";
        try (Connection conn = connect(); Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
            System.out.println("Base de données initialisée (SQLite).");
        } catch (SQLException e) {
            System.err.println("Erreur d'initialisation de la BDD: " + e.getMessage());
        }
    }

    public void saveMatchResult(String nomA, int scoreA, String nomB, int scoreB) {
        String sql = "INSERT INTO Matchs(equipeA, scoreA, equipeB, scoreB, dateSimulation) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nomA);
            pstmt.setInt(2, scoreA);
            pstmt.setString(3, nomB);
            pstmt.setInt(4, scoreB);
            pstmt.setString(5, LocalDateTime.now().toString());
            pstmt.executeUpdate();
            System.out.println("Resultat du match enregistre dans la BDD.");
        } catch (SQLException e) {
            System.err.println("Erreur d'enregistrement du match: " + e.getMessage());
        }
    }

    public void displayMatchHistory() {
        String sql = "SELECT * FROM Matchs ORDER BY dateSimulation DESC LIMIT 5";
        System.out.println("\n--- 5 DERNIERS MATCHS SIMULÉS (SGBD) ---");
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                System.out.printf("%s : %s (%d) vs %s (%d)\n",
                        rs.getString("dateSimulation").substring(0, 10),
                        rs.getString("equipeA"),
                        rs.getInt("scoreA"),
                        rs.getString("equipeB"),
                        rs.getInt("scoreB"));
            }
        } catch (SQLException e) {
            System.err.println("Erreur de lecture de l'historique: " + e.getMessage());
        }
    }
}