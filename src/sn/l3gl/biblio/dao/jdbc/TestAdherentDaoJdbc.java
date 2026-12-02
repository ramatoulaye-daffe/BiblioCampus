package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.modele.Adherent;

public class TestAdherentDaoJdbc {

    public static void main(String[] args) {

        FournisseurConnexion fournisseur =
                ConnexionMySql.depuisFichier();

        AdherentDao dao =
                new AdherentDaoJdbc(fournisseur);

        // Tester la récupération de tous les adhérents
        System.out.println("=== LISTE DES ADHERENTS ===");

        for (Adherent adherent : dao.trouverTous()) {
            System.out.println(
                    adherent.getMatricule() + " - "
                            + adherent.getNomComplet() + " - "
                            + adherent.getClass().getSimpleName()
            );
        }

        // Tester la recherche par matricule
        System.out.println("\n=== RECHERCHE E001 ===");

        dao.trouverParId("E001").ifPresentOrElse(
                adherent -> System.out.println(adherent.getNomComplet()),
                () -> System.out.println("Adhérent introuvable.")
        );
    }
}