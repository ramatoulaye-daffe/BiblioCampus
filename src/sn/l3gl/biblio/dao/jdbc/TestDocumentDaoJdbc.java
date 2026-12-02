package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Livre;

public class TestDocumentDaoJdbc {

    public static void main(String[] args) {

        FournisseurConnexion fournisseur =
                ConnexionMySql.depuisFichier();

        DocumentDao dao =
                new DocumentDaoJdbc(fournisseur);

        // 1. Tester la récupération de tous les documents
        System.out.println("=== TOUS LES DOCUMENTS ===");

        for (Document document : dao.trouverTous()) {
            System.out.println(
                    document.getCode() + " - "
                            + document.getTitre() + " - "
                            + document.getType()
            );
        }

        // 2. Tester la recherche par code
        System.out.println("\n=== RECHERCHE L001 ===");

        dao.trouverParId("L001").ifPresentOrElse(
                document -> System.out.println(document.getDescription()),
                () -> System.out.println("Document introuvable.")
        );

        // 3. Tester la recherche par titre
        System.out.println("\n=== RECHERCHE DESIGN ===");

        for (Document document : dao.rechercherParTitre("Design")) {
            System.out.println(document.getTitre());
        }

        // 4. Afficher le nombre total
        System.out.println("\nNombre total : " + dao.trouverTous().size());

        // 5. Tester l'ajout d'un livre
        System.out.println("\n=== TEST AJOUT ===");

        Livre nouveauLivre = new Livre(
                "L999",
                "Java pour les débutants",
                2026,
                3,
                "Jean Dupont",
                "1234567890123"
        );

        dao.ajouter(nouveauLivre);

        System.out.println("Livre ajouté avec succès !");

        dao.trouverParId("L999").ifPresentOrElse(
                document -> System.out.println(document.getDescription()),
                () -> System.out.println("Document introuvable.")
        );

        // Nettoyage du test
                dao.supprimer("L999");

                System.out.println("Livre de test supprimé.");

        // 6. Tester la modification d'un document
        System.out.println("\n=== TEST MODIFICATION ===");

        Document livre = dao.trouverParId("L001").orElseThrow();

        livre.setTitre("Clean Code - Edition modifiée");

        boolean modifie = dao.modifier(livre);

        if (modifie) {
            System.out.println("Document modifié avec succès !");
        } else {
            System.out.println("Aucune modification effectuée.");
        }

        dao.trouverParId("L001").ifPresent(
                document -> System.out.println(document.getTitre())
        );

        // Restaurer le titre original
        Document livreOriginal = dao.trouverParId("L001").orElseThrow();

        livreOriginal.setTitre("Clean Code");

        dao.modifier(livreOriginal);

        System.out.println("Titre original restauré.");
    }
}