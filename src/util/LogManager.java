package util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class LogManager {
    private static final String FICHIER = "logs.txt";
    private static final DateTimeFormatter F = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static synchronized void log(String utilisateur, String operation, String resultat) {
        String ligne = "[" + LocalDateTime.now().format(F) + "] utilisateur=" + utilisateur
                     + " | operation=" + operation + " | resultat=" + resultat;
        try (PrintWriter pw = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(FICHIER, true), StandardCharsets.UTF_8))) {
            pw.println(ligne);
        } catch (IOException e) {
            System.err.println("Impossible d'écrire dans " + FICHIER);
        }
        System.out.println(ligne);
    }
}