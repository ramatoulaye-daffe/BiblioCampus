
package sn.l3gl.biblio.catalogue;

import sn.l3gl.biblio.modele.Document;

import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import sn.l3gl.biblio.exception.DonneeInvalideException;
import java.util.Objects;
import java.util.Optional;
import java.util.List;
import sn.l3gl.biblio.modele.Empruntable;
import java.util.TreeMap;
import java.util.stream.Collectors;
import sn.l3gl.biblio.modele.AvecAuteur;
import java.util.TreeSet;
import java.util.SortedSet;
import java.util.Locale;

public class Catalogue {

    public static final Comparator<Document> PAR_TITRE =
            Comparator.comparing(
                    Document::getTitre,
                    String.CASE_INSENSITIVE_ORDER
            ).thenComparing(Document::getCode);

    public static final Comparator<Document> PAR_ANNEE_DECROISSANTE =
            Comparator.comparingInt(Document::getAnnee)
                    .reversed()
                    .thenComparing(Document::getTitre);

    private final Map<String, Document> documents =
            new LinkedHashMap<>();

    public Catalogue() {
    }

    public Catalogue(Collection<? extends Document> initiaux) {
        initiaux.forEach(this::ajouter);
    }

    public void ajouter(Document d) {

        Objects.requireNonNull(d, "Le document ne peut pas être null.");

        String code = d.getCode();

        if (documents.putIfAbsent(code, d) != null) {
            throw new DonneeInvalideException(
                    "Un document avec le code " + code + " existe déjà."
            );
        }
    }

    public boolean retirer(String code) {
        return documents.remove(code) != null;
    }

    public Optional<Document> trouver(String code) {
        return Optional.ofNullable(documents.get(code));
    }

    public int taille() {
        return documents.size();
    }

    public List<Document> tous() {
        return List.copyOf(documents.values());
    }

    public List<Document> trier(Comparator<? super Document> ordre) {
        return documents.values()
                .stream()
                .sorted(ordre)
                .toList();
    }

    public List<Document> rechercher(String motCle) {
        String recherche = motCle.toLowerCase(Locale.ROOT);

        return documents.values()
                .stream()
                .filter(d -> d.getTitre()
                        .toLowerCase(Locale.ROOT)
                        .contains(recherche))
                .toList();
    }

    public List<Document> empruntablesDisponibles() {
        return documents.values()
                .stream()
                .filter(d -> d instanceof Empruntable)
                .filter(Document::estDisponible)
                .toList();
    }

    public Map<String, List<Document>> parType() {
        return documents.values()
                .stream()
                .collect(Collectors.groupingBy(
                        Document::getType,
                        TreeMap::new,
                        Collectors.toList()
                ));
    }

    public Map<String, Long> nombreParType() {
        return documents.values()
                .stream()
                .collect(Collectors.groupingBy(
                        Document::getType,
                        TreeMap::new,
                        Collectors.counting()
                ));
    }

    public SortedSet<String> auteurs() {
        return documents.values()
                .stream()
                .filter(d -> d instanceof AvecAuteur)
                .map(d -> ((AvecAuteur) d).getAuteur())
                .collect(Collectors.toCollection(TreeSet::new));
    }

    public double tauxDisponibilite() {
        int totalExemplaires = documents.values()
                .stream()
                .mapToInt(Document::getNbExemplaires)
                .sum();

        int exemplairesDisponibles = documents.values()
                .stream()
                .mapToInt(Document::getExemplairesDisponibles)
                .sum();

        if (totalExemplaires == 0) {
            return 0.0;
        }

        return (double) exemplairesDisponibles / totalExemplaires;
    }


}

