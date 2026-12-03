package sn.l3gl.biblio.service;
import sn.l3gl.biblio.modele.Document;

import java.io.PrintStream;
import java.util.List;
import java.util.Map;
import java.util.SortedSet;
import java.time.LocalDate;

public class AffichageConsole {

    private final PrintStream sortie;

    public AffichageConsole(PrintStream sortie) {
        this.sortie = sortie;
    }

    public void afficherEntete(LocalDate date) {
        sortie.println("=== BiblioCampus - date du jour : "
                + date
                + " ====================");
    }

    public void afficherCatalogue(List<Document> documents) {
        sortie.println("=== Catalogue trié par titre ====================================");

        for (Document document : documents) {
            sortie.println(document);
        }
    }

    public void afficherDocumentsParType(Map<String, List<Document>> documentsParType) {

        sortie.println("=== Documents par type ==========================================");

        for (Map.Entry<String, List<Document>> entree : documentsParType.entrySet()) {

            sortie.println("  " + entree.getKey()
                    + " (" + entree.getValue().size() + ")");

            for (Document document : entree.getValue()) {
                sortie.println("     - " + document.getCode()
                        + " " + document.getTitre());
            }
        }
    }

    public void afficherAuteurs(SortedSet<String> auteurs) {

        sortie.println("=== Auteurs =====================================================");

        sortie.println("  " + String.join(", ", auteurs));
    }

    public void afficherTauxDisponibilite(double taux) {

        sortie.printf("  Taux de disponibilité : %.0f %%\n", taux * 100);
    }

    public void afficherMessage(String message) {
        sortie.println(message);
    }

    public void afficherStatistiques(
            List<Map.Entry<String, Long>> topDocuments,
            Map<String, Long> empruntsParType,
            long adherentsEnRetard,
            double tauxRetourALHeure) {

        sortie.println("=== Statistiques ================================================");

        for (Map.Entry<String, Long> entree : topDocuments) {
            sortie.println("  " + entree.getKey()
                    + " " + entree.getValue() + " emprunt(s)");
        }

        sortie.println("  Emprunts par type d'adhérent : " + empruntsParType);

        sortie.println("  Adhérents en retard : " + adherentsEnRetard);

        sortie.printf("  Retours à l'heure : %.0f %%\n", tauxRetourALHeure);
    }


}
