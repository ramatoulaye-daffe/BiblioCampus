package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Livre extends Document implements Empruntable, AvecAuteur {

    public static final int DUREE_EMPRUNT_JOURS = 21;

    private String auteur;
    private String isbn;

    public Livre(String code, String titre, int annee,
                 int nbExemplaires, String auteur, String isbn) {

        super(code, titre, annee, nbExemplaires);

        setAuteur(auteur);
        setIsbn(isbn);
    }

    @Override
    public String getType() {
        return "LIVRE";
    }

    @Override
    public String getDescription() {
        return "Livre de " + auteur + " (ISBN " + isbn + ")";
    }

    @Override
    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        if (auteur == null || auteur.trim().isEmpty()) {
            throw new DonneeInvalideException("L'auteur est obligatoire.");
        }

        this.auteur = auteur.trim();
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        if (isbn == null || !isbn.matches("\\d{13}")) {
            throw new DonneeInvalideException(
                    "L'ISBN doit contenir exactement 13 chiffres."
            );
        }

        this.isbn = isbn;
    }

    @Override
    public int dureeMaxJours() {
        return DUREE_EMPRUNT_JOURS;
    }
}