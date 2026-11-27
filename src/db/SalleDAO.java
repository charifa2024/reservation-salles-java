package db;

import model.Salle;
import java.sql.*;
import java.util.ArrayList;

public class SalleDAO {

    public ArrayList<Salle> findAll() throws SQLException {
        ArrayList<Salle> liste = new ArrayList<>();
        String sql = "SELECT * FROM salle ORDER BY nom";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(new Salle(rs.getInt("id"), rs.getString("nom"), rs.getString("type"),
                                    rs.getInt("capacite"), rs.getBoolean("disponible")));
            }
        }
        return liste;
    }

    public int add(Salle s) throws SQLException {
        String sql = "INSERT INTO salle (nom, type, capacite, disponible) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getType());
            ps.setInt(3, s.getCapacite());
            ps.setBoolean(4, s.isDisponible());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public boolean update(Salle s) throws SQLException {
        String sql = "UPDATE salle SET nom = ?, type = ?, capacite = ?, disponible = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, s.getNom());
            ps.setString(2, s.getType());
            ps.setInt(3, s.getCapacite());
            ps.setBoolean(4, s.isDisponible());
            ps.setInt(5, s.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM salle WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}