package ui;

import net.ReservationClient;
import net.Request;
import net.Response;
import javax.swing.*;
import java.awt.Component;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

public final class Async {

    public static void envoyer(Component parent, ReservationClient client, Request req, Consumer<Response> onOk) {
        envoyer(parent, client, req, onOk, null);
    }

    public static void envoyer(Component parent, ReservationClient client, Request req,
                               Consumer<Response> onOk, Runnable onErreur) {
        new SwingWorker<Response, Void>() {
            @Override
            protected Response doInBackground() throws Exception {
                return client.envoyer(req);          
            }

            @Override
            protected void done() {             
                try {
                    onOk.accept(get());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    JOptionPane.showMessageDialog(parent, e.getCause().getMessage(),
                            "Connexion perdue", JOptionPane.ERROR_MESSAGE);
                    if (onErreur != null) onErreur.run();
                }
            }
        }.execute();
    }
}
