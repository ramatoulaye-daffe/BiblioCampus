package sn.l3gl.biblio.service;
import sn.l3gl.biblio.catalogue.Catalogue;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.modele.Document;

import java.time.LocalDate;
import java.util.List;

import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.RessourceIntrouvableException;

import sn.l3gl.biblio.exception.BiblioException;

public class Scenario {

    private final EmpruntService empruntService;
    private final StatistiquesService statistiquesService;
    private final DocumentDao documentDao;
    private final AffichageConsole affichage;

    public Scenario(
            EmpruntService empruntService,
            StatistiquesService statistiquesService,
            DocumentDao documentDao,
            AffichageConsole affichage) {

        this.empruntService = empruntService;
        this.statistiquesService = statistiquesService;
        this.documentDao = documentDao;
        this.affichage = affichage;
    }

    public void executer(LocalDate date) {

        // 1. Afficher l'en-tête
        affichage.afficherEntete(date);

        // 2. Récupérer tous les documents
        List<Document> documents = documentDao.trouverTous();

        // 3. Construire le catalogue
        Catalogue catalogue = new Catalogue(documents);

        // 4. Afficher les documents triés par titre
        affichage.afficherCatalogue(
                catalogue.trier(Catalogue.PAR_TITRE)
        );

        // 5. Afficher les documents par type
        affichage.afficherDocumentsParType(catalogue.parType());

        // 6. Afficher les auteurs
        affichage.afficherAuteurs(catalogue.auteurs());

        // 7. Afficher le taux de disponibilité
        affichage.afficherTauxDisponibilite(
                catalogue.tauxDisponibilite()
        );

        // 8. Effectuer les demandes d'emprunt
        affichage.afficherMessage(
                "=== Demandes d'emprunt =========================================="
        );

        tenterEmprunt("E004", "L003");
        tenterEmprunt("E002", "L006");
        tenterEmprunt("E001", "L003");
        tenterEmprunt("E001", "L006");
        tenterEmprunt("E003", "L001");
        tenterEmprunt("E004", "R001");
        tenterEmprunt("P002", "L005");
        tenterEmprunt("X999", "L001");

        // 9. Afficher les emprunts en retard
        affichage.afficherMessage(
                "=== Retards en cours ============================================"
        );
        for (Emprunt emprunt : empruntService.empruntsEnRetard()) {

            affichage.afficherMessage(
                    "  #" + emprunt.getId()
                            + " " + emprunt.getAdherent().getNomComplet()
                            + " " + emprunt.getDocument().getTitre()
                            + " " + emprunt.joursDeRetard(date) + " j de retard"
                            + " " + empruntService.penaliteEstimee(emprunt)
                            + " FCFA"
            );
        }

        // 10. Effectuer les retours
        affichage.afficherMessage(
                "=== Retours ====================================================="
        );

        tenterRetour(3);
        tenterRetour(5);

        // 11. Nouvel emprunt après le retour
        tenterEmprunt("P002", "L005");

        // 12. Afficher les statistiques finales
        affichage.afficherStatistiques(
                statistiquesService.topDocuments(),
                statistiquesService.empruntsParTypeAdherent(),
                statistiquesService.nombreAdherentsEnRetard(date),
                statistiquesService.tauxRetourALHeure()
        );

    }

    private void tenterEmprunt(String matricule, String codeDocument) {

        try {
            Emprunt emprunt = empruntService.emprunter(matricule, codeDocument);

            affichage.afficherMessage(
                    "[OK] " + matricule
                            + " emprunte « " + emprunt.getDocument().getTitre()
                            + " » (n°" + emprunt.getId()
                            + ", retour le " + emprunt.getDateRetourPrevue() + ")"
            );

        } catch (EmpruntImpossibleException e) {

            affichage.afficherMessage("[REFUS] " + e.getMessage());

        } catch (RessourceIntrouvableException e) {

            affichage.afficherMessage("[ERREUR] " + e.getMessage());
        }
    }

    private void tenterRetour(int id) {

        try {
            long penalite = empruntService.retourner(id);

            affichage.afficherMessage(
                    "[OK] Retour de l'emprunt n°" + id
                            + " - pénalité : " + penalite + " FCFA"
            );

        } catch (BiblioException e) {

            affichage.afficherMessage(
                    "[ERREUR] " + e.getMessage()
            );
        }
    }


}
