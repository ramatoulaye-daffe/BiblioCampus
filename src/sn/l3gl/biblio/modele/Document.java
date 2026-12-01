
package sn.l3gl.biblio.modele;

import java.time.Year;
import java.util.Objects;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public abstract class Document implements Comparable<Document> {

    // Attributs
    private final String code;
    private String titre;
    private int annee;
    private final int nbExemplaires;
    private int exemplairesDisponibles;

    // Constructeur
    protected Document(String code, String titre, int annee, int nbExemplaires) {

        // Vérifier le code
        if (code == null || code.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le code du document est obligatoire."
            );
        }

        // Vérifier le nombre d'exemplaires
        if (nbExemplaires < 1) {
            throw new DonneeInvalideException(
                    "Un document doit avoir au moins un exemplaire."
            );
        }

        // Enregistrer le code proprement
        this.code = code.trim().toUpperCase();

        // Initialiser les autres attributs
        setTitre(titre);
        setAnnee(annee);

        this.nbExemplaires = nbExemplaires;
        this.exemplairesDisponibles = nbExemplaires;
    }

    // Méthodes abstraites
    public abstract String getType();

    public abstract String getDescription();

    // Vérifier la disponibilité
    public boolean estDisponible() {
        return exemplairesDisponibles > 0;
    }

    // Sortir un exemplaire
    public void sortirExemplaire() {
        if (!estDisponible()) {
            throw new DonneeInvalideException(
                    "Aucun exemplaire disponible pour ce document."
            );
        }

        exemplairesDisponibles--;
    }

    // Rentrer un exemplaire
    public void rentrerExemplaire() {
        if (exemplairesDisponibles >= nbExemplaires) {
            throw new DonneeInvalideException(
                    "Tous les exemplaires sont déjà disponibles."
            );
        }

        exemplairesDisponibles++;
    }

    // Getters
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

    // Setters avec validation
    public final void setTitre(String titre) {
        if (titre == null || titre.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le titre du document est obligatoire."
            );
        }

        this.titre = titre.trim();
    }

    public final void setAnnee(int annee) {
        if (annee < 1450 || annee > Year.now().getValue()) {
            throw new DonneeInvalideException(
                    "L'année doit être comprise entre 1450 et "
                            + Year.now().getValue() + "."
            );
        }

        this.annee = annee;
    }

    public void setExemplairesDisponibles(int exemplairesDisponibles) {
        if (exemplairesDisponibles < 0 ||
                exemplairesDisponibles > nbExemplaires) {

            throw new DonneeInvalideException(
                    "Le nombre d'exemplaires disponibles est invalide."
            );
        }

        this.exemplairesDisponibles = exemplairesDisponibles;
    }

    // Comparaison de deux documents selon leur code
    @Override
    public int compareTo(Document autre) {
        return this.code.compareTo(autre.code);
    }

    // Vérifier l'égalité selon le code
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }

        if (!(obj instanceof Document)) {
            return false;
        }

        Document autre = (Document) obj;

        return Objects.equals(this.code, autre.code);
    }

    // Calculer le hashCode selon le code
    @Override
    public int hashCode() {
        return Objects.hash(code);
    }

    // Représentation textuelle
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
