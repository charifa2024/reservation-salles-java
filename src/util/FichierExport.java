package util;

import model.Reservation;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

public final class FichierExport {

    public static void exporterCSV(List<Reservation> liste, File fichier) throws IOException {
        try (BufferedWriter w = Files.newBufferedWriter(fichier.toPath(), StandardCharsets.UTF_8)) {
            w.write("id;utilisateur;salle;date;heureDebut;heureFin;motif;statut");
            w.newLine();
            for (Reservation r : liste) {
                w.write(r.getId() + ";" + csv(r.getNomUtilisateur()) + ";" + csv(r.getNomSalle()) + ";"
                        + r.getDate() + ";" + r.getHeureDebut() + ";" + r.getHeureFin() + ";"
                        + csv(r.getMotif()) + ";" + r.getStatut());
                w.newLine();
            }
        }
    }

    private static String csv(String s) {
        if (s == null) return "";
        if (s.contains(";") || s.contains("\"")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    public static void sauvegarderBinaire(List<Reservation> liste, File fichier) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(fichier))) {
            out.writeObject(new ArrayList<>(liste));
        }
    }

    @SuppressWarnings("unchecked")
    public static List<Reservation> chargerBinaire(File fichier) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(fichier))) {
            return (List<Reservation>) in.readObject();
        }
    }
}
