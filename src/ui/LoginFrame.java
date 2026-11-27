package ui;

import model.Utilisateur;
import net.ReservationClient;
import net.ReservationServer;
import net.Request;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField txtServeur = new JTextField("localhost", 18);
    private final JTextField txtEmail = new JTextField("admin@ensa.ma", 18);
    private final JPasswordField txtMdp = new JPasswordField(18);
    private final JButton btnConnexion = new JButton("Se connecter");
    private final JLabel lblStatut = new JLabel(" ");

    public LoginFrame() {
        super("Authentification");
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 5, 5, 5);
        g.anchor = GridBagConstraints.WEST;

        JLabel titre = new JLabel("Réservation de salles");
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 18f));
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; form.add(titre, g);
        g.gridwidth = 1;
        g.gridy = 1; form.add(new JLabel("Serveur :"), g);     g.gridx = 1; form.add(txtServeur, g);
        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Email :"), g);  g.gridx = 1; form.add(txtEmail, g);
        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Mot de passe :"), g); g.gridx = 1; form.add(txtMdp, g);
        g.gridx = 1; g.gridy = 4; form.add(btnConnexion, g);
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; form.add(lblStatut, g);

        lblStatut.setForeground(Color.RED);
        btnConnexion.addActionListener(e -> connecter());
        getRootPane().setDefaultButton(btnConnexion);

        setContentPane(form);
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void connecter() {
        String email = txtEmail.getText().trim();
        String mdp = new String(txtMdp.getPassword());
        if (email.isEmpty() || mdp.isEmpty()) {
            lblStatut.setText("Email et mot de passe obligatoires.");
            return;
        }
        btnConnexion.setEnabled(false);
        lblStatut.setText("Connexion...");
        ReservationClient client = new ReservationClient(txtServeur.getText().trim(), ReservationServer.PORT);

        Async.envoyer(this, client, new Request(Request.Action.LOGIN, new String[]{email, mdp}), rep -> {
            btnConnexion.setEnabled(true);
            if (rep.isSucces()) {
                new MainFrame(client, (Utilisateur) rep.getData()).setVisible(true);
                dispose();
            } else {
                lblStatut.setText(rep.getMessage());
                client.fermer();
            }
        }, () -> { btnConnexion.setEnabled(true); lblStatut.setText("Serveur injoignable."); });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
