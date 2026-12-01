
package sn.l3gl.biblio.modele;

import java.util.regex.Pattern;
import sn.l3gl.biblio.exception.DonneeInvalideException;

public abstract class Adherent {

    private final String matricule;
    private String nom;
    private String prenom;
    private String email;

    private static final Pattern EMAIL =
            Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    public Adherent(String matricule, String nom,
                    String prenom, String email) {

        if (matricule == null || matricule.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le matricule est obligatoire."
            );
        }

        this.matricule = matricule.trim().toUpperCase();
        setNom(nom);
        setPrenom(prenom);
        setEmail(email);
    }

    public abstract int getQuota();

    public abstract String getType();

    public String getNomComplet() {
        return prenom + " " + nom.toUpperCase();
    }

    public String getMatricule() {
        return matricule;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le nom est obligatoire."
            );
        }

        this.nom = nom.trim();
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        if (prenom == null || prenom.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le prénom est obligatoire."
            );
        }

        this.prenom = prenom.trim();
    }

    public String getEmail() {
        return email;
    }

    public final void setEmail(String email) {
        if (email == null || !EMAIL.matcher(email).matches()) {
            throw new DonneeInvalideException(
                    "Email invalide : " + email
            );
        }

        this.email = email.toLowerCase();
    }
}
