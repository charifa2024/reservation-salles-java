package db;

import model.Reservation;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import model.Statistiques;
public class ReservationDAO {

    private static final String SELECT_BASE =
        "SELECT r.*, u.nom AS nomUtilisateur, s.nom AS nomSalle FROM reservation r " +
        "JOIN utilisateur u ON u.id = r.idUtilisateur " +
        "JOIN salle s ON s.id = r.idSalle ";

    public ArrayList<Reservation> findAll() throws SQLException {
        return query(SELECT_BASE + "ORDER BY r.`date` DESC, r.heureDebut");
    }

    public ArrayList<Reservation> search(String motCle) throws SQLException {
        String sql = SELECT_BASE + "WHERE u.nom LIKE ? OR s.nom LIKE ? OR r.motif LIKE ? " +
                     "OR r.statut LIKE ? OR CAST(r.`date` AS CHAR) LIKE ? ORDER BY r.`date` DESC";
        return query(sql, "%" + motCle + "%");
    }

    public Reservation findById(int id) throws SQLException {
        ArrayList<Reservation> l = query(SELECT_BASE + "WHERE r.id = ?", id);
        return l.isEmpty() ? null : l.get(0);
    }

    public int add(Reservation r) throws SQLException, ConflitException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false); // transaction
            try {
                verifierDisponibilite(c, r, 0);
                String sql = "INSERT INTO reservation (idUtilisateur, idSalle, `date`, heureDebut, heureFin, motif, statut) " +
                             "VALUES (?, ?, ?, ?, ?, ?, ?)";
                int id;
                try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, r.getIdUtilisateur());
                    ps.setInt(2, r.getIdSalle());
                    ps.setObject(3, r.getDate());
                    ps.setObject(4, r.getHeureDebut());
                    ps.setObject(5, r.getHeureFin());
                    ps.setString(6, r.getMotif());
                    ps.setString(7, r.getStatut());
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) { rs.next(); id = rs.getInt(1); }
                }
                c.commit();
                return id;
            } catch (ConflitException e) {
                c.rollback();
                throw e;
            } catch (SQLException e) {
                c.rollback();
                if ("45000".equals(e.getSQLState())) throw new ConflitException("Salle indisponible sur ce créneau.");
                throw e;
            }
        }
    }

    public boolean update(Reservation r) throws SQLException, ConflitException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                verifierDisponibilite(c, r, r.getId());
                String sql = "UPDATE reservation SET idSalle = ?, `date` = ?, heureDebut = ?, heureFin = ?, " +
                             "motif = ?, statut = ? WHERE id = ?";
                boolean ok;
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    ps.setInt(1, r.getIdSalle());
                    ps.setObject(2, r.getDate());
                    ps.setObject(3, r.getHeureDebut());
                    ps.setObject(4, r.getHeureFin());
                    ps.setString(5, r.getMotif());
                    ps.setString(6, r.getStatut());
                    ps.setInt(7, r.getId());
                    ok = ps.executeUpdate() > 0;
                }
                c.commit();
                return ok;
            } catch (ConflitException e) {
                c.rollback();
                throw e;
            } catch (SQLException e) {
                c.rollback();
                if ("45000".equals(e.getSQLState())) throw new ConflitException("Salle indisponible sur ce créneau.");
                throw e;
            }
        }
    }

    public boolean annuler(int id) throws SQLException {
        return executer("UPDATE reservation SET statut = 'ANNULEE' WHERE id = ?", id);
    }

    public boolean delete(int id) throws SQLException {
        return executer("DELETE FROM reservation WHERE id = ?", id);
    }

    private void verifierDisponibilite(Connection c, Reservation r, int idExclu)
            throws SQLException, ConflitException {
        if (!r.getHeureFin().isAfter(r.getHeureDebut()))
            throw new ConflitException("L'heure de fin doit être après l'heure de début.");

        try (PreparedStatement ps = c.prepareStatement("SELECT disponible FROM salle WHERE id = ? FOR UPDATE")) {
            ps.setInt(1, r.getIdSalle());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new ConflitException("Salle introuvable.");
                if (!rs.getBoolean(1)) throw new ConflitException("Cette salle est marquée indisponible.");
            }
        }
        if ("ANNULEE".equals(r.getStatut())) return;

        String sql = "SELECT COUNT(*) FROM reservation WHERE idSalle = ? AND `date` = ? AND statut = 'CONFIRMEE' " +
                     "AND heureDebut < ? AND heureFin > ? AND id <> ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, r.getIdSalle());
            ps.setObject(2, r.getDate());
            ps.setObject(3, r.getHeureFin());
            ps.setObject(4, r.getHeureDebut());
            ps.setInt(5, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) > 0) throw new ConflitException("Salle indisponible : déjà réservée sur ce créneau.");
            }
        }
    }

    private boolean executer(String sql, int id) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private ArrayList<Reservation> query(String sql, Object... params) throws SQLException {
        ArrayList<Reservation> liste = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            int nb = sql.length() - sql.replace("?", "").length();
            for (int i = 1; i <= nb; i++) ps.setObject(i, params[Math.min(i - 1, params.length - 1)]);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation r = new Reservation();
                    r.setId(rs.getInt("id"));
                    r.setIdUtilisateur(rs.getInt("idUtilisateur"));
                    r.setIdSalle(rs.getInt("idSalle"));
                    r.setDate(rs.getObject("date", LocalDate.class));
                    r.setHeureDebut(rs.getObject("heureDebut", LocalTime.class));
                    r.setHeureFin(rs.getObject("heureFin", LocalTime.class));
                    r.setMotif(rs.getString("motif"));
                    r.setStatut(rs.getString("statut"));
                    r.setNomUtilisateur(rs.getString("nomUtilisateur"));
                    r.setNomSalle(rs.getString("nomSalle"));
                    liste.add(r);
                }
            }
        }
        return liste;
    }
    public Statistiques statistiques() throws SQLException {
        Statistiques s = new Statistiques();
        try (Connection c = DatabaseConnection.getConnection(); Statement st = c.createStatement()) {
            s.getIndicateurs().put("Total réservations", compter(st, "SELECT COUNT(*) FROM reservation"));
            s.getIndicateurs().put("Confirmées", compter(st, "SELECT COUNT(*) FROM reservation WHERE statut='CONFIRMEE'"));
            s.getIndicateurs().put("Annulées", compter(st, "SELECT COUNT(*) FROM reservation WHERE statut='ANNULEE'"));
            s.getIndicateurs().put("Aujourd'hui", compter(st, "SELECT COUNT(*) FROM reservation WHERE `date`=CURDATE() AND statut='CONFIRMEE'"));
            s.getIndicateurs().put("Salles", compter(st, "SELECT COUNT(*) FROM salle"));
            s.getIndicateurs().put("Salles disponibles", compter(st, "SELECT COUNT(*) FROM salle WHERE disponible=TRUE"));
            String sql = "SELECT s.nom, COUNT(r.id) FROM salle s LEFT JOIN reservation r " +
                         "ON r.idSalle = s.id AND r.statut='CONFIRMEE' GROUP BY s.id, s.nom ORDER BY 2 DESC";
            try (ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) s.getParSalle().put(rs.getString(1), rs.getInt(2));
            }
        }
        return s;
    }

    private int compter(Statement st, String sql) throws SQLException {
        try (ResultSet rs = st.executeQuery(sql)) { rs.next(); return rs.getInt(1); }
    }
}