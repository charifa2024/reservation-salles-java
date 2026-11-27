package ui;

import model.Salle;
import net.ReservationClient;
import net.Request;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class SallePanel extends JPanel {
    private final ReservationClient client;
    private List<Salle> salles = new ArrayList<>();
    private final DefaultTableModel modele = new DefaultTableModel(
            new Object[]{"ID", "Nom", "Type", "Capacité", "Disponible"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(modele);

    public SallePanel(ReservationClient client) {
        super(new BorderLayout(5, 5));
        this.client = client;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel bas = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnAjouter = new JButton("Ajouter");
        JButton btnModifier = new JButton("Modifier");
        JButton btnSupprimer = new JButton("Supprimer");
        JButton btnRafraichir = new JButton("Rafraîchir");
        bas.add(btnAjouter); bas.add(btnModifier); bas.add(btnSupprimer); bas.add(btnRafraichir);

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bas, BorderLayout.SOUTH);

        btnAjouter.addActionListener(e -> {
            Salle s = formulaire("Nouvelle salle", null);
            if (s != null) envoyer(new Request(Request.Action.AJOUTER_SALLE, s));
        });
        btnModifier.addActionListener(e -> {
            Salle sel = selection();
            if (sel == null) return;
            Salle s = formulaire("Modifier " + sel.getNom(), sel);
            if (s != null) envoyer(new Request(Request.Action.MODIFIER_SALLE, s));
        });
        btnSupprimer.addActionListener(e -> {
            Salle sel = selection();
            if (sel == null) return;
            int ok = JOptionPane.showConfirmDialog(this,
                    "Supprimer " + sel.getNom() + " ? Ses réservations seront aussi supprimées.",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (ok == JOptionPane.YES_OPTION) envoyer(new Request(Request.Action.SUPPRIMER_SALLE, sel.getId()));
        });
        btnRafraichir.addActionListener(e -> rafraichir());

        rafraichir();
    }

    @SuppressWarnings("unchecked")
    public void rafraichir() {
        Async.envoyer(this, client, new Request(Request.Action.LISTER_SALLES, null), rep -> {
            if (!rep.isSucces()) { JOptionPane.showMessageDialog(this, rep.getMessage()); return; }
            salles = (List<Salle>) rep.getData();
            modele.setRowCount(0);
            for (Salle s : salles)
                modele.addRow(new Object[]{s.getId(), s.getNom(), s.getType(), s.getCapacite(), s.isDisponible() ? "Oui" : "Non"});
        });
    }

    private Salle selection() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) { JOptionPane.showMessageDialog(this, "Sélectionnez une salle."); return null; }
        return salles.get(ligne);
    }

    private void envoyer(Request req) {
        Async.envoyer(this, client, req, rep -> {
            JOptionPane.showMessageDialog(this, rep.getMessage());
            rafraichir();
        });
    }

    private Salle formulaire(String titre, Salle base) {
        JTextField txtNom = new JTextField(base == null ? "" : base.getNom());
        JComboBox<String> cbType = new JComboBox<>(new String[]{"Amphithéâtre", "Salle de cours", "Salle TP", "Salle de réunion"});
        cbType.setEditable(true);
        if (base != null) cbType.setSelectedItem(base.getType());
        JSpinner spCapacite = new JSpinner(new SpinnerNumberModel(base == null ? 30 : base.getCapacite(), 1, 1000, 1));
        JCheckBox chkDispo = new JCheckBox("Disponible", base == null || base.isDisponible());

        JPanel p = new JPanel(new GridLayout(0, 2, 5, 5));
        p.add(new JLabel("Nom :"));      p.add(txtNom);
        p.add(new JLabel("Type :"));     p.add(cbType);
        p.add(new JLabel("Capacité :")); p.add(spCapacite);
        p.add(new JLabel(""));           p.add(chkDispo);

        while (true) {
            int choix = JOptionPane.showConfirmDialog(this, p, titre, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choix != JOptionPane.OK_OPTION) return null;
            if (txtNom.getText().trim().isEmpty()) { JOptionPane.showMessageDialog(this, "Le nom est obligatoire."); continue; }
            Salle s = (base == null) ? new Salle() : base;
            s.setNom(txtNom.getText().trim());
            s.setType(String.valueOf(cbType.getSelectedItem()));
            s.setCapacite((Integer) spCapacite.getValue());
            s.setDisponible(chkDispo.isSelected());
            return s;
        }
    }
}
