package ui;

import model.Utilisateur;
import net.ReservationClient;
import net.Request;
import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class MainFrame extends JFrame {
    private final ReservationClient client;

    public MainFrame(ReservationClient client, Utilisateur utilisateur) {
        super("Gestion des réservations — " + utilisateur.getNom() + " [" + utilisateur.getRole() + "]");
        this.client = client;

        DashboardPanel dashboard = new DashboardPanel(client);
        ReservationPanel reservations = new ReservationPanel(client, utilisateur);

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Tableau de bord", dashboard);
        onglets.addTab("Réservations", reservations);
        if (utilisateur.isAdmin()) onglets.addTab("Administration des salles", new SallePanel(client));

        onglets.addChangeListener(e -> {
            Component c = onglets.getSelectedComponent();
            if (c instanceof DashboardPanel) ((DashboardPanel) c).rafraichir();
            if (c instanceof ReservationPanel) ((ReservationPanel) c).rafraichir();
            if (c instanceof SallePanel) ((SallePanel) c).rafraichir();
        });

        add(onglets, BorderLayout.CENTER);
        add(new JLabel("  Connecté : " + utilisateur.getEmail()), BorderLayout.SOUTH);

        setSize(1000, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { quitter(); }
        });
    }

    private void quitter() {
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                try { client.envoyer(new Request(Request.Action.LOGOUT, null)); } catch (Exception ignored) {}
                client.fermer();
                return null;
            }
            @Override protected void done() { System.exit(0); }
        }.execute();
    }
}
