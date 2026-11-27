package net;

import util.LogManager;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.atomic.AtomicInteger;

public class ReservationServer {
    public static final int PORT = 5000;
    private static final AtomicInteger connectes = new AtomicInteger();
    private static final AtomicInteger compteur = new AtomicInteger();

    public static void main(String[] args) {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Serveur démarré sur le port " + PORT);
            LogManager.log("SERVEUR", "DEMARRAGE", "port " + PORT);
            while (true) {
                Socket socket = serverSocket.accept();
                Thread t = new Thread(new ClientHandler(socket), "Client-" + compteur.incrementAndGet());
                t.start();
                System.out.println("Clients connectés : " + connectes.incrementAndGet());
            }
        } catch (IOException e) {
            System.out.println("Erreur serveur : " + e.getMessage());
        }
    }

    static void clientDeconnecte() {
        System.out.println("Clients connectés : " + connectes.decrementAndGet());
    }
}