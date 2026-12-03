
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.modele.Document;

import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class DocumentDaoMemoire implements DocumentDao {

    // TreeMap conserve les documents dans l'ordre de leurs codes
    private final Map<String, Document> documents = new TreeMap<>();

    public DocumentDaoMemoire() {

        // Livres
        Livre livre1 = new Livre(
                "L001", "Clean Code", 2008, 3,
                "Robert C. Martin", "9780132350884"
        );
        livre1.setExemplairesDisponibles(1);
        ajouter(livre1);

        Livre livre2 = new Livre(
                "L002", "Effective Java", 2018, 2,
                "Joshua Bloch", "9780134685991"
        );
        livre2.setExemplairesDisponibles(1);
        ajouter(livre2);

        Livre livre3 = new Livre(
                "L003", "Head First Design Patterns", 2020, 2,
                "Eric Freeman", "9781492078005"
        );
        ajouter(livre3);

        Livre livre4 = new Livre(
                "L004", "Design Patterns", 1994, 1,
                "Erich Gamma", "9780201633610"
        );
        livre4.setExemplairesDisponibles(0);
        ajouter(livre4);

        Livre livre5 = new Livre(
                "L005", "Refactoring", 2018, 1,
                "Martin Fowler", "9780134757599"
        );
        livre5.setExemplairesDisponibles(0);
        ajouter(livre5);

        Livre livre6 = new Livre(
                "L006", "Introduction to Algorithms", 2022, 2,
                "Thomas H. Cormen", "9780262046305"
        );
        ajouter(livre6);

        // Mémoires
        ajouter(new Memoire(
                "M001", "Application de gestion des inscriptions en ligne",
                2025, "Moustapha Gueye", "Génie Logiciel"
        ));

        ajouter(new Memoire(
                "M002", "Supervision d'un réseau de campus avec SNMP",
                2024, "Khady Mbaye", "Réseaux et Télécoms"
        ));

        // Revues
        ajouter(new Revue(
                "R001", "Communications of the ACM", 2025, 1, 11
        ));

        ajouter(new Revue(
                "R002", "IEEE Software", 2025, 2, 6
        ));
    }


    @Override
    public void ajouter(Document document) {
        documents.put(document.getCode(), document);
    }

    @Override
    public Optional<Document> trouverParId(String code) {
        return Optional.ofNullable(documents.get(code));
    }

    @Override
    public List<Document> trouverTous() {
        return new ArrayList<>(documents.values());
    }

    @Override
    public boolean modifier(Document document) {
        String code = document.getCode();

        if (!documents.containsKey(code)) {
            return false;
        }

        documents.put(code, document);
        return true;
    }

    @Override
    public boolean supprimer(String code) {
        return documents.remove(code) != null;
    }

    @Override
    public List<Document> rechercherParTitre(String motCle) {
        return documents.values().stream()
                .filter(document -> document.getTitre()
                        .toLowerCase()
                        .contains(motCle.toLowerCase()))
                .toList();
    }
}
