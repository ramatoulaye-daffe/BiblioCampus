
package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Etudiant extends Adherent {

    private String niveau;

    public Etudiant(String matricule, String nom, String prenom,
                    String email, String niveau) {

        super(matricule, nom, prenom, email);
        setNiveau(niveau);
    }

    @Override
    public int getQuota() {
        return 3;
    }

    @Override
    public String getType() {
        return "ETUDIANT";
    }

    public String getNiveau() {
        return niveau;
    }

    public void setNiveau(String niveau) {
        if (niveau == null) {
            throw new DonneeInvalideException("Le niveau est obligatoire.");
        }

        String valeur = niveau.trim().toUpperCase();

        if (!valeur.matches("L[1-3]|M[1-2]")) {
            throw new DonneeInvalideException(
                    "Le niveau doit être L1, L2, L3, M1 ou M2."
            );
        }

        this.niveau = valeur;
    }

    public boolean estEnMaster() {
        return niveau.startsWith("M");
    }
}
