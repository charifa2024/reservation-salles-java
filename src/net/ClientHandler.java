package net;

import db.*;
import model.*;
import util.LogManager;
import java.io.*;
import java.net.Socket;
import java.net.SocketException;
import java.sql.SQLException;

public class ClientHandler implements Runnable {
    private static final Object VERROU = new Object();

    private final Socket socket;
    private Utilisateur utilisateur; // logged-in user
    private final UtilisateurDAO utilisateurDAO = new UtilisateurDAO();
    private final SalleDAO salleDAO = new SalleDAO();
    private final ReservationDAO reservationDAO = new ReservationDAO();

    public ClientHandler(Socket socket) { this.socket = socket; }

    @Override
    public void run() {
        String adresse = socket.getRemoteSocketAddress().toString();
        System.out.println("[" + Thread.currentThread().getName() + "] connecté : " + adresse);
        try (Socket s = socket) {
            ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
            out.flush();
            ObjectInputStream in = new ObjectInputStream(s.getInputStream());

            while (true) {
                Request req = (Request) in.readObject();
                Response rep = traiter(req);
                LogManager.log(email(), req.getAction().name(),
                        (rep.isSucces() ? "SUCCES" : "ECHEC") + " - " + rep.getMessage());
                out.writeObject(rep);
                out.reset();
                out.flush();
                if (req.getAction() == Request.Action.LOGOUT) break;
            }
        } catch (EOFException | SocketException e) {
            // client closed the connection
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Erreur avec " + adresse + " : " + e.getMessage());
        } finally {
            System.out.println("[" + Thread.currentThread().getName() + "] déconnecté");
            ReservationServer.clientDeconnecte();
        }
    }

    private Response traiter(Request req) {
        try {
            if (req.getAction() != Request.Action.LOGIN && utilisateur == null)
                return Response.erreur("Vous devez d'abord vous authentifier.");

            switch (req.getAction()) {
                case LOGIN: {
                    String[] ids = (String[]) req.getData();
                    Utilisateur u = utilisateurDAO.authentifier(ids[0], ids[1]);
                    if (u == null) return Response.erreur("Email ou mot de passe incorrect.");
                    utilisateur = u;
                    return Response.ok("Bienvenue " + u.getNom(), u);
                }
                case LOGOUT:
                    return Response.ok("Au revoir", null);

                case LISTER_SALLES:
                    return Response.ok("Salles chargées", salleDAO.findAll());
                case AJOUTER_SALLE:
                    verifierAdmin();
                    salleDAO.add((Salle) req.getData());
                    return Response.ok("Salle ajoutée", null);
                case MODIFIER_SALLE:
                    verifierAdmin();
                    salleDAO.update((Salle) req.getData());
                    return Response.ok("Salle modifiée", null);
                case SUPPRIMER_SALLE:
                    verifierAdmin();
                    salleDAO.delete((Integer) req.getData());
                    return Response.ok("Salle supprimée", null);

                // ----- Reservations -----
                case LISTER_RESERVATIONS:
                    return Response.ok("Réservations chargées", reservationDAO.findAll());
                case RECHERCHER_RESERVATIONS:
                    return Response.ok("Résultats", reservationDAO.search((String) req.getData()));
                case AJOUTER_RESERVATION: {
                    Reservation r = (Reservation) req.getData();
                    r.setIdUtilisateur(utilisateur.getId());
                    int id;
                    synchronized (VERROU) { id = reservationDAO.add(r); }
                    return Response.ok("Réservation confirmée (n°" + id + ")", id);
                }
                case MODIFIER_RESERVATION: {
                    Reservation r = (Reservation) req.getData();
                    verifierProprietaire(r.getId());
                    synchronized (VERROU) { reservationDAO.update(r); }
                    return Response.ok("Réservation modifiée", null);
                }
                case ANNULER_RESERVATION: {
                    int id = (Integer) req.getData();
                    verifierProprietaire(id);
                    reservationDAO.annuler(id);
                    return Response.ok("Réservation annulée", null);
                }
                case SUPPRIMER_RESERVATION: {
                    int id = (Integer) req.getData();
                    verifierProprietaire(id);
                    reservationDAO.delete(id);
                    return Response.ok("Réservation supprimée", null);
                }
                case STATISTIQUES:
                    return Response.ok("Statistiques", reservationDAO.statistiques());
                default:
                    return Response.erreur("Action inconnue");
            }
        } catch (ConflitException | SecurityException e) {
            return Response.erreur(e.getMessage());
        } catch (SQLException e) {
            return Response.erreur("Erreur base de données : " + e.getMessage());
        }
    }

    private void verifierAdmin() {
        if (!utilisateur.isAdmin()) throw new SecurityException("Action réservée à l'administrateur.");
    }

    private void verifierProprietaire(int idReservation) throws SQLException {
        Reservation r = reservationDAO.findById(idReservation);
        if (r == null) throw new SecurityException("Réservation introuvable.");
        if (!utilisateur.isAdmin() && r.getIdUtilisateur() != utilisateur.getId())
            throw new SecurityException("Vous ne pouvez modifier que vos propres réservations.");
    }

    private String email() { return utilisateur == null ? "anonyme" : utilisateur.getEmail(); }
}