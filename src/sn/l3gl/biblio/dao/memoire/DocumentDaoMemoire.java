
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.modele.Document;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class DocumentDaoMemoire implements DocumentDao {

    // TreeMap conserve les documents dans l'ordre de leurs codes
    private final Map<String, Document> documents = new TreeMap<>();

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
