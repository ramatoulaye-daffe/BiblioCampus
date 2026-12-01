
package sn.l3gl.biblio.modele;

import java.time.Year;
import java.util.Objects;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public abstract class Document implements Comparable<Document> {

    private final String code;
    private String titre;
    private int annee;
    private final int nbExemplaires;
    private int exemplairesDisponibles;

    // 2. Constructeur
    protected Document(String code, String titre, int annee, int nbExemplaires) {

        if (code == null || code.trim().isEmpty()) {
            throw new DonneeInvalideException("Le code du document est obligatoire.");
        }

        if (nbExemplaires < 1) {
            throw new DonneeInvalideException(
                    "Le nombre d'exemplaires doit être au moins égal à 1."
            );
        }

        this.code = code.trim().toUpperCase();
        setTitre(titre);
        setAnnee(annee);

        this.nbExemplaires = nbExemplaires;
        this.exemplairesDisponibles = nbExemplaires;
    }

    // 3. Méthodes abstraites
    public abstract String getType();

    public abstract String getDescription();

    // 4. Gestion de la disponibilité
    public boolean estDisponible() {
        return exemplairesDisponibles > 0;
    }

    public void sortirExemplaire() {
        if (!estDisponible()) {
            throw new IllegalStateException(
                    "Aucun exemplaire disponible."
            );
        }

        exemplairesDisponibles--;
    }

    public void rentrerExemplaire() {
        if (exemplairesDisponibles >= nbExemplaires) {
            throw new IllegalStateException(
                    "Tous les exemplaires sont déjà rentrés."
            );
        }

        exemplairesDisponibles++;
    }

    // 5. Getters
    public String getCode() {
        return code;
    }

    public String getTitre() {
        return titre;
    }

    public int getAnnee() {
        return annee;
    }

    public int getNbExemplaires() {
        return nbExemplaires;
    }

    public int getExemplairesDisponibles() {
        return exemplairesDisponibles;
    }

    // 6. Setters avec validation
    public final void setTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le titre est obligatoire."
            );
        }

        this.titre = titre.trim();
    }

    public final void setAnnee(int annee) {
        int anneeCourante = Year.now().getValue();

        if (annee < 1450 || annee > anneeCourante) {
            throw new DonneeInvalideException(
                    "L'année doit être comprise entre 1450 et "
                            + anneeCourante + "."
            );
        }

        this.annee = annee;
    }

    /**
     * Permet au DAO de restaurer l'état d'un document
     * récupéré depuis la base de données.
     */
    public void setExemplairesDisponibles(int disponibles) {
        if (disponibles < 0 || disponibles > nbExemplaires) {
            throw new DonneeInvalideException(
                    "Le nombre d'exemplaires disponibles est invalide."
            );
        }

        this.exemplairesDisponibles = disponibles;
    }

    // 7. Comparaison des documents selon leur code
    @Override
    public int compareTo(Document autre) {
        return this.code.compareTo(autre.code);
    }

    // 8. Égalité basée uniquement sur le code
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Document)) {
            return false;
        }

        Document autre = (Document) obj;

        return code.equals(autre.code);
    }

    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    // 9. Représentation textuelle
    @Override
    public String toString() {
        return String.format(
                "[%-7s] %s - %s (%d) %d/%d dispo",
                getType(),
                code,
                titre,
                annee,
                exemplairesDisponibles,
                nbExemplaires
        );
    }
}
