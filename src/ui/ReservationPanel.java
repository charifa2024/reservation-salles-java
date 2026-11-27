package ui;

import model.Reservation;
import model.Salle;
import model.Utilisateur;
import net.ReservationClient;
import net.Request;
import util.FichierExport;
import util.LogManager;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ReservationPanel extends JPanel {
    private final ReservationClient client;
    private final Utilisateur utilisateur;
    private List<Reservation> donnees = new ArrayList<>();
    private List<Salle> salles = new ArrayList<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"ID", "Utilisateur", "Salle", "Date", "Début", "Fin", "Motif", "Statut"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(modele);
    private final JTextField txtRecherche = new JTextField(20);

    public ReservationPanel(ReservationClient client, Utilisateur utilisateur) {
        super(new BorderLayout(5, 5));
        this.client = client;
        this.utilisateur = utilisateur;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel haut = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnRechercher = new JButton("Rechercher");
        JButton btnTout = new JButton("Tout afficher");
        haut.add(new JLabel("Recherche :"));
        haut.add(txtRecherche);
        haut.add(btnRechercher);
        haut.add(btnTout);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnAnnuler = new JButton("Annuler");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnCsv = new JButton("Exporter CSV");
        JButton btnSauver = new JButton("Sauvegarder (.dat)");
        JButton btnCharger = new JButton("Charger (.dat)");
        for (JButton b : new JButton[]{btnAjouter, btnModifier, btnAnnuler, btnSupprimer}) bas.add(b);
        bas.add(new JSeparator(SwingConstants.VERTICAL));
        for (JButton b : new JButton[]{btnCsv, btnSauver, btnCharger}) bas.add(b);

        add(haut, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnRechercher.addActionListener(e -> rechercher());
        txtRecherche.addActionListener(e -> rechercher());
        btnTout.addActionListener(e -> { txtRecherche.setText(""); rafraichir(); });
        btnAjouter.addActionListener(e -> ajouter());
        btnModifier.addActionListener(e -> modifier());
        btnAnnuler.addActionListener(e -> action(Request.Action.ANNULER_RESERVATION, "Annuler"));
        btnSupprimer.addActionListener(e -> action(Request.Action.SUPPRIMER_RESERVATION, "Supprimer définitivement"));
        btnCsv.addActionListener(e -> exporterCsv());
        btnSauver.addActionListener(e -> sauvegarder());
        btnCharger.addActionListener(e -> charger());

        rafraichir();
    }

    @SuppressWarnings("unchecked")
    public void rafraichir() {
        Async.envoyer(this, client, new Request(Request.Action.LISTER_SALLES, null), rep -> {
            if (rep.isSucces()) salles = (List<Salle>) rep.getData();
        });
        Async.envoyer(this, client, new Request(Request.Action.LISTER_RESERVATIONS, null), rep -> {
            if (rep.isSucces()) afficher((List<Reservation>) rep.getData());
            else JOptionPane.showMessageDialog(this, rep.getMessage());
        });
    }

    @SuppressWarnings("unchecked")
    private void rechercher() {
        String motCle = txtRecherche.getText().trim();
        Async.envoyer(this, client, new Request(Request.Action.RECHERCHER_RESERVATIONS, motCle), rep -> {
            if (rep.isSucces()) afficher((List<Reservation>) rep.getData());
        });
    }

    private void afficher(List<Reservation> liste) {
        donnees = liste;
        modele.setRowCount(0);
        for (Reservation r : liste) {
            modele.addRow(new Object[]{r.getId(), r.getNomUtilisateur(), r.getNomSalle(), r.getDate(),
                    r.getHeureDebut(), r.getHeureFin(), r.getMotif(), r.getStatut()});
        }
    }

    private Reservation selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réservation dans le tableau.");
            return null;
        }
        return donnees.get(table.convertRowIndexToModel(ligne));
    }

    private void ajouter() {
        Reservation r = formulaire("Nouvelle réservation", null);
        if (r != null) envoyer(new Request(Request.Action.AJOUTER_RESERVATION, r));
    }

    private void modifier() {
        Reservation sel = selection();
        if (sel == null) return;
        Reservation r = formulaire("Modifier la réservation n°" + sel.getId(), sel);
        if (r != null) envoyer(new Request(Request.Action.MODIFIER_RESERVATION, r));
    }

    private void action(Request.Action action, String libelle) {
        Reservation sel = selection();
        if (sel == null) return;
        int ok = JOptionPane.showConfirmDialog(this, libelle + " la réservation n°" + sel.getId() + " ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) envoyer(new Request(action, sel.getId()));
    }

    private void envoyer(Request req) {
        Async.envoyer(this, client, req, rep -> {
            JOptionPane.showMessageDialog(this, rep.getMessage(), rep.isSucces() ? "Succès" : "Erreur",
                    rep.isSucces() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            rafraichir();
        });
    }

    private Reservation formulaire(String titre, Reservation base) {
        if (salles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Aucune salle chargée.");
            return null;
        }
        JComboBox<Salle> cbSalle = new JComboBox<>(salles.toArray(new Salle[0]));
        JTextField txtDate = new JTextField(base == null ? LocalDate.now().plusDays(1).toString() : base.getDate().toString());
        JTextField txtDebut = new JTextField(base == null ? "09:00" : base.getHeureDebut().toString());
        JTextField txtFin = new JTextField(base == null ? "10:00" : base.getHeureFin().toString());
        JTextField txtMotif = new JTextField(base == null ? "" : base.getMotif());
        if (base != null) {
            for (Salle s : salles) if (s.getId() == base.getIdSalle()) cbSalle.setSelectedItem(s);
        }

        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Salle :"));                  p.add(cbSalle);
        p.add(new JLabel("Date (AAAA-MM-JJ) :"));      p.add(txtDate);
        p.add(new JLabel("Heure début (HH:MM) :"));    p.add(txtDebut);
        p.add(new JLabel("Heure fin (HH:MM) :"));      p.add(txtFin);
        p.add(new JLabel("Motif :"));                  p.add(txtMotif);

        while (true) {
            int choix = JOptionPane.showConfirmDialog(this, p, titre, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choix != JOptionPane.OK_OPTION) return null;
            try {
                LocalDate date = LocalDate.parse(txtDate.getText().trim());
                LocalTime debut = LocalTime.parse(txtDebut.getText().trim());
                LocalTime fin = LocalTime.parse(txtFin.getText().trim());
                if (!fin.isAfter(debut)) {
                    JOptionPane.showMessageDialog(this, "L'heure de fin doit être après l'heure de début.");
                    continue;
                }
                Reservation r = (base == null) ? new Reservation() : base;
                r.setIdSalle(((Salle) cbSalle.getSelectedItem()).getId());
                r.setDate(date);
                r.setHeureDebut(debut);
                r.setHeureFin(fin);
                r.setMotif(txtMotif.getText().trim());
                return r;
            } catch (DateTimeParseException e) {
                JOptionPane.showMessageDialog(this, "Format invalide. Date : 2026-12-01, heure : 09:00");
            }
        }
    }

    private File choisirFichier(String nomParDefaut, boolean enregistrer) {
        JFileChooser fc = new JFileChooser(new File("."));
        fc.setSelectedFile(new File(nomParDefaut));
        int r = enregistrer ? fc.showSaveDialog(this) : fc.showOpenDialog(this);
        return r == JFileChooser.APPROVE_OPTION ? fc.getSelectedFile() : null;
    }

    private void exporterCsv() {
        File f = choisirFichier("reservations.csv", true);
        if (f == null) return;
        try {
            FichierExport.exporterCSV(donnees, f);
            LogManager.log(utilisateur.getEmail(), "EXPORT_CSV", "SUCCES - " + f.getName());
            JOptionPane.showMessageDialog(this, donnees.size() + " réservations exportées dans " + f.getName());
        } catch (Exception e) {
            LogManager.log(utilisateur.getEmail(), "EXPORT_CSV", "ECHEC - " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }

    private void sauvegarder() {
        File f = choisirFichier("reservations.dat", true);
        if (f == null) return;
        try {
            FichierExport.sauvegarderBinaire(donnees, f);
            LogManager.log(utilisateur.getEmail(), "SAUVEGARDE_BINAIRE", "SUCCES - " + f.getName());
            JOptionPane.showMessageDialog(this, "Sauvegardé dans " + f.getName());
        } catch (Exception e) {
            LogManager.log(utilisateur.getEmail(), "SAUVEGARDE_BINAIRE", "ECHEC - " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }

    private void charger() {
        File f = choisirFichier("reservations.dat", false);
        if (f == null) return;
        try {
            afficher(FichierExport.chargerBinaire(f));
            LogManager.log(utilisateur.getEmail(), "LECTURE_BINAIRE", "SUCCES - " + f.getName());
            JOptionPane.showMessageDialog(this, donnees.size() + " réservations lues depuis " + f.getName()
                    + "\n(Cliquez sur « Tout afficher » pour revenir aux données du serveur.)");
        } catch (Exception e) {
            LogManager.log(utilisateur.getEmail(), "LECTURE_BINAIRE", "ECHEC - " + e.getMessage());
            JOptionPane.showMessageDialog(this, "Erreur : " + e.getMessage());
        }
    }
}
