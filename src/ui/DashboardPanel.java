package ui;

import model.Statistiques;
import net.ReservationClient;
import net.Request;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Map;

public class DashboardPanel extends JPanel {
    private final ReservationClient client;
    private final JPanel cartes = new JPanel(new GridLayout(2, 3, 10, 10));
    private final DefaultTableModel modeleSalles = new DefaultTableModel(
            new Object[]{"Salle", "Réservations confirmées"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DashboardPanel(ReservationClient client) {
        super(new BorderLayout(10, 10));
        this.client = client;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnRafraichir = new JButton("Rafraîchir");
        btnRafraichir.addActionListener(e -> rafraichir());
        JPanel haut = new JPanel(new BorderLayout());
        JLabel titre = new JLabel("Statistiques");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 18f));
        haut.add(titre, BorderLayout.WEST);
        haut.add(btnRafraichir, BorderLayout.EAST);

        JPanel centre = new JPanel(new BorderLayout(10, 10));
        centre.add(cartes, BorderLayout.NORTH);
        centre.add(new JScrollPane(new JTable(modeleSalles)), BorderLayout.CENTER);

        add(haut, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        rafraichir();
    }

    public void rafraichir() {
        Async.envoyer(this, client, new Request(Request.Action.STATISTIQUES, null), rep -> {
            if (!rep.isSucces()) { JOptionPane.showMessageDialog(this, rep.getMessage()); return; }
            Statistiques s = (Statistiques) rep.getData();
            cartes.removeAll();
            for (Map.Entry<String, Integer> e : s.getIndicateurs().entrySet()) cartes.add(carte(e.getKey(), e.getValue()));
            modeleSalles.setRowCount(0);
            for (Map.Entry<String, Integer> e : s.getParSalle().entrySet())
                modeleSalles.addRow(new Object[]{e.getKey(), e.getValue()});
            cartes.revalidate();
            cartes.repaint();
        });
    }

    private JPanel carte(String titre, int valeur) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.GRAY), BorderFactory.createEmptyBorder(10, 10, 10, 10)));
        JLabel v = new JLabel(String.valueOf(valeur), SwingConstants.CENTER);
        v.setFont(v.getFont().deriveFont(Font.BOLD, 28f));
        p.add(new JLabel(titre, SwingConstants.CENTER), BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }
}
