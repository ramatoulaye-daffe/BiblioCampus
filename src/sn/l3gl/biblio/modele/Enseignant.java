
package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Enseignant extends Adherent {

    private String departement;

    public Enseignant(String matricule, String nom, String prenom,
                      String email, String departement) {

        super(matricule, nom, prenom, email);
        setDepartement(departement);
    }

    @Override
    public int getQuota() {
        return 5;
    }

    @Override
    public String getType() {
        return "ENSEIGNANT";
    }

    public String getDepartement() {
        return departement;
    }

    public void setDepartement(String departement) {
        if (departement == null || departement.trim().isEmpty()) {
            throw new DonneeInvalideException(
                    "Le département est obligatoire."
            );
        }

        this.departement = departement.trim();
    }
}
