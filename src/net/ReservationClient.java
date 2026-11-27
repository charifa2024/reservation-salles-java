package net;

import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;

public class ReservationClient {
    private final String hote;
    private final int port;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private Request dernierLogin; 

    public ReservationClient(String hote, int port) {
        this.hote = hote;
        this.port = port;
    }

    private void connecter() throws IOException {
        socket = new Socket();
        socket.connect(new InetSocketAddress(hote, port), 3000);
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());
    }

    // synchronized: a single request at a time on the socket
    public synchronized Response envoyer(Request req) throws IOException {
        try {
            if (socket == null || socket.isClosed()) {
                connecter();
                if (dernierLogin != null && req.getAction() != Request.Action.LOGIN) echanger(dernierLogin);
            }
            Response rep = echanger(req);
            if (req.getAction() == Request.Action.LOGIN && rep.isSucces()) dernierLogin = req;
            return rep;
        } catch (IOException e) {
            fermer();
            throw new IOException("Connexion au serveur perdue. Vérifiez que le serveur est démarré.", e);
        }
    }

    private Response echanger(Request req) throws IOException {
        out.writeObject(req);
        out.reset();
        out.flush();
        try {
            return (Response) in.readObject();
        } catch (ClassNotFoundException e) {
            throw new IOException(e);
        }
    }

    public synchronized void fermer() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        socket = null;
    }
}