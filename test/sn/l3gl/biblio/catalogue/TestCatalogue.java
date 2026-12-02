
package sn.l3gl.biblio.catalogue;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

public class TestCatalogue {

    public static void main(String[] args) {

        Livre livre1 = new Livre(
                "L001", "Java pour débutants", 2022,
                3, "Robert Martin", "9780132350884"
        );

        Livre livre2 = new Livre(
                "L002", "Python avancé", 2024,
                2, "Robert Martin", "9780132350885"
        );

        Memoire memoire = new Memoire(
                "M001", "Génie logiciel", 2025,
                "Aminata Diallo", "Informatique"
        );

        Revue revue = new Revue(
                "R001", "Science informatique", 2023,
                2, 11
        );

        Catalogue catalogue = new Catalogue();

        catalogue.ajouter(livre1);
        catalogue.ajouter(livre2);
        catalogue.ajouter(memoire);
        catalogue.ajouter(revue);

        System.out.println("Nombre de documents : " + catalogue.taille());
        System.out.println("Tous les documents : " + catalogue.tous());
        System.out.println("Recherche Java : " + catalogue.rechercher("JAVA"));
        System.out.println("Documents par type : " + catalogue.parType());
        System.out.println("Nombre par type : " + catalogue.nombreParType());
        System.out.println("Auteurs : " + catalogue.auteurs());
        System.out.println("Taux de disponibilité : " + catalogue.tauxDisponibilite());

        System.out.println("Documents empruntables : "
                + catalogue.empruntablesDisponibles());

        System.out.println("Tri par titre : "
                + catalogue.trier(Catalogue.PAR_TITRE));

        System.out.println("Tri par année : "
                + catalogue.trier(Catalogue.PAR_ANNEE_DECROISSANTE));


        // Test 1 : empêcher les doublons
        try {
            catalogue.ajouter(new Livre(
                    "L001", "Autre livre", 2025,
                    1, "Auteur test", "9780132350886"
            ));
        } catch (Exception e) {
            System.out.println("Doublon détecté : " + e.getMessage());
        }

        // Test 2 : vérifier que la liste est non modifiable
                try {
                    catalogue.tous().clear();
                } catch (UnsupportedOperationException e) {
                    System.out.println("Liste non modifiable : OK");
                }

        // Test 3 : tester la suppression
                System.out.println("Suppression réussie : "
                        + catalogue.retirer("R001"));

                System.out.println("Nombre après suppression : "
                        + catalogue.taille());
    }

}