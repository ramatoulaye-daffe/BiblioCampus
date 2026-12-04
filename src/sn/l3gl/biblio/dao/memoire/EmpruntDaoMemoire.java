
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.dao.AdherentDao;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.l3gl.biblio.modele.Adherent;
import java.time.LocalDate;

public class EmpruntDaoMemoire implements EmpruntDao {

    private final List<Emprunt> emprunts = new ArrayList<>();

    private final DocumentDao documentDao;
    private final AdherentDao adherentDao;

    private int prochainId = 1;

    public EmpruntDaoMemoire(
            DocumentDao documentDao,
            AdherentDao adherentDao
    ) {
        this.documentDao = documentDao;
        this.adherentDao = adherentDao;

        // Chargement des emprunts initiaux
        ajouterEmpruntInitial(creerEmprunt(
                "E001", "L001", "2026-11-10", "2026-12-01", null
        ), 1);

        ajouterEmpruntInitial(creerEmprunt(
                "E001", "L002", "2026-11-15", "2026-12-06", null
        ), 2);

        ajouterEmpruntInitial(creerEmprunt(
                "E002", "L005", "2026-10-01", "2026-10-22", null
        ), 3);

        ajouterEmpruntInitial(creerEmprunt(
                "P001", "L004", "2026-11-01", "2026-11-22", null
        ), 4);

        ajouterEmpruntInitial(creerEmprunt(
                "E003", "M001", "2026-10-05", "2026-10-12", "2026-10-11"
        ), 5);

        ajouterEmpruntInitial(creerEmprunt(
                "E004", "L001", "2026-09-15", "2026-10-06", "2026-10-10"
        ), 6);

        ajouterEmpruntInitial(creerEmprunt(
                "E002", "L003", "2026-09-20", "2026-10-11", "2026-10-05"
        ), 7);

        ajouterEmpruntInitial(creerEmprunt(
                "E003", "L001", "2026-11-20", "2026-12-11", null
        ), 8);
    }

    private Emprunt creerEmprunt(
            String matricule,
            String codeDocument,
            String dateEmprunt,
            String dateRetourPrevue,
            String dateRetourEffective
    ) {

        // Retrouver l'adhérent
        Adherent adherent = adherentDao.trouverParId(matricule)
                .orElseThrow(() -> new IllegalStateException(
                        "Adhérent introuvable : " + matricule
                ));

        // Retrouver le document
        Document document = documentDao.trouverParId(codeDocument)
                .orElseThrow(() -> new IllegalStateException(
                        "Document introuvable : " + codeDocument
                ));

        // Créer l'emprunt
        Emprunt emprunt = new Emprunt(
                adherent,
                document,
                LocalDate.parse(dateEmprunt),
                LocalDate.parse(dateRetourPrevue)
        );

        // Enregistrer la date de retour si le document a déjà été rendu
        if (dateRetourEffective != null) {
            emprunt.marquerRetour(LocalDate.parse(dateRetourEffective));
        }

        return emprunt;
    }

    @Override
    public void enregistrerEmprunt(Emprunt emprunt) {

        emprunt.attribuerId((long) prochainId++);

        emprunts.add(emprunt);

        Document document = documentDao
                .trouverParId(emprunt.getDocument().getCode())
                .orElseThrow(() -> new IllegalStateException(
                        "Document introuvable : "
                                + emprunt.getDocument().getCode()));

        document.sortirExemplaire();
    }


    // Ajoute un emprunt historique sans modifier le stock.
    public void ajouterEmpruntInitial(Emprunt emprunt, int id) {
        emprunt.attribuerId((long) id);
        emprunts.add(emprunt);

        // Le prochain emprunt aura un identifiant supérieur.
        prochainId = Math.max(prochainId, id + 1);
    }


    @Override
    public void enregistrerRetour(Emprunt emprunt) {

        Document document = documentDao
                .trouverParId(emprunt.getDocument().getCode())
                .orElseThrow(() -> new IllegalStateException(
                        "Document introuvable : "
                                + emprunt.getDocument().getCode()));

        document.rentrerExemplaire();
    }

    @Override
    public Optional<Emprunt> trouverParId(int id) {
        return emprunts.stream()
                .filter(emprunt -> emprunt.getId() != null
                        && emprunt.getId().equals((long) id))
                .findFirst();
    }

    @Override
    public List<Emprunt> trouverEnCoursParAdherent(String matricule) {
        return emprunts.stream()
                .filter(Emprunt::estEnCours)
                .filter(emprunt -> emprunt.getAdherent()
                        .getMatricule().equals(matricule))
                .toList();
    }

    @Override
    public List<Emprunt> trouverEnCours() {
        return emprunts.stream()
                .filter(Emprunt::estEnCours)
                .toList();
    }

    @Override
    public List<Emprunt> trouverTous() {
        return new ArrayList<>(emprunts);
    }

}
