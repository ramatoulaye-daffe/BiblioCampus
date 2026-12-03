
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpruntDaoMemoire implements EmpruntDao {

    private final List<Emprunt> emprunts = new ArrayList<>();

    private final DocumentDao documentDao;

    private int prochainId = 1;

    public EmpruntDaoMemoire(DocumentDao documentDao) {
        this.documentDao = documentDao;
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
