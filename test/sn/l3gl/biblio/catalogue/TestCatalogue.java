
package sn.l3gl.biblio.catalogue;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

public class TestCatalogue {

    public static void main(String[] args) {

        // Les 6 livres
        Livre l1 = new Livre("L001", "Clean Code", 2008, 3,
                "Robert C. Martin", "9780132350884");
        l1.setExemplairesDisponibles(1);

        Livre l2 = new Livre("L002", "Effective Java", 2018, 2,
                "Joshua Bloch", "9780134685991");
        l2.setExemplairesDisponibles(1);

        Livre l3 = new Livre("L003", "Head First Design Patterns", 2020, 2,
                "Eric Freeman", "9781492078005");

        Livre l4 = new Livre("L004", "Design Patterns", 1994, 1,
                "Erich Gamma", "9780201633610");
        l4.setExemplairesDisponibles(0);

        Livre l5 = new Livre("L005", "Refactoring", 2018, 1,
                "Martin Fowler", "9780134757599");
        l5.setExemplairesDisponibles(0);

        Livre l6 = new Livre("L006", "Introduction to Algorithms", 2022, 2,
                "Thomas H. Cormen", "9780262046305");

        // Les 2 mémoires
                Memoire m1 = new Memoire("M001",
                        "Application de gestion des inscriptions en ligne",
                        2025, "Moustapha Gueye", "Génie Logiciel");

                Memoire m2 = new Memoire("M002",
                        "Supervision d'un réseau de campus avec SNMP",
                        2024, "Khady Mbaye", "Réseaux et Télécoms");

        // Les 2 revues
                Revue r1 = new Revue("R001",
                        "Communications of the ACM", 2025, 1, 11);

                Revue r2 = new Revue("R002",
                        "IEEE Software", 2025, 2, 6);

        // Création du catalogue
                Catalogue catalogue = new Catalogue();

                catalogue.ajouter(l1);
                catalogue.ajouter(l2);
                catalogue.ajouter(l3);
                catalogue.ajouter(l4);
                catalogue.ajouter(l5);
                catalogue.ajouter(l6);
                catalogue.ajouter(m1);
                catalogue.ajouter(m2);
                catalogue.ajouter(r1);
                catalogue.ajouter(r2);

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

        /**Test 3 : tester la suppression
                System.out.println("Suppression réussie : "
                        + catalogue.retirer("R001"));

                System.out.println("Nombre après suppression : "
                        + catalogue.taille()); **/


        // Test 4 : afficher les documents triés par titre
        System.out.println("\n=== DOCUMENTS TRIES PAR TITRE ===");

        catalogue.trier(Catalogue.PAR_TITRE)
                .forEach(System.out::println);


        // Test 5 : regrouper les documents par type
                System.out.println("\n=== DOCUMENTS PAR TYPE ===");

                catalogue.parType().forEach((type, documents) -> {
                    System.out.println(type + " : " + documents.size());

                    documents.forEach(System.out::println);
                });


        // Test 6 : compter les documents par type
                System.out.println("\n=== NOMBRE PAR TYPE ===");
                System.out.println(catalogue.nombreParType());


        // Test 7 : afficher les auteurs
                System.out.println("\n=== AUTEURS ===");
                System.out.println(catalogue.auteurs());


        // Test 8 : calculer le taux de disponibilité
                System.out.println("\n=== TAUX DE DISPONIBILITE ===");

                System.out.printf("%.2f %% %n",
                        catalogue.tauxDisponibilite() * 100);


        // Test 9 : rechercher les documents contenant « design »
                System.out.println("\n=== RECHERCHE : DESIGN ===");

                catalogue.rechercher("design")
                        .forEach(System.out::println);
            }

}