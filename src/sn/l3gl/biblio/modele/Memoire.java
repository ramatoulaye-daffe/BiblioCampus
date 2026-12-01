
package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Memoire extends Document implements Empruntable, AvecAuteur {

    public static final int DUREE_EMPRUNT_JOURS = 7;

    private String auteur;
    private String filiere;

    public Memoire(String code, String titre, int annee,
                   String auteur, String filiere) {

        // Un mémoire possède toujours un seul exemplaire.
        super(code, titre, annee, 1);

        setAuteur(auteur);
        setFiliere(filiere);
    }

    @Override
    public String getType() {
        return "MEMOIRE";
    }

    @Override
    public String getDescription() {
        return "Mémoire " + filiere + " soutenu par " + auteur;
    }

    @Override
    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        if (auteur == null || auteur.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "L'auteur du mémoire est obligatoire."
            );
        }

        this.auteur = auteur.trim();
    }

    public String getFiliere() {
        return filiere;
    }

    public void setFiliere(String filiere) {
        if (filiere == null || filiere.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "La filière du mémoire est obligatoire."
            );
        }

        this.filiere = filiere.trim();
    }

    @Override
    public int dureeMaxJours() {
        return DUREE_EMPRUNT_JOURS;
    }
}
