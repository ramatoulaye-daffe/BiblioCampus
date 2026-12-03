
package sn.l3gl.biblio;

import sn.l3gl.biblio.dao.memoire.*;

public class TestJeuDeDonnees {

    public static void main(String[] args) {

        DocumentDaoMemoire documents = new DocumentDaoMemoire();
        AdherentDaoMemoire adherents = new AdherentDaoMemoire();
        EmpruntDaoMemoire emprunts = new EmpruntDaoMemoire(
                documents,
                adherents
        );

        // Charger les données initiales
        JeuDeDonnees.remplir(documents, adherents, emprunts);

        // Vérifier les résultats
        System.out.println("===== VÉRIFICATION DES DONNÉES =====");

        System.out.println("Nombre d'adhérents : "
                + adherents.trouverTous().size());

        System.out.println("Nombre de documents : "
                + documents.trouverTous().size());

        System.out.println("Nombre d'emprunts : "
                + emprunts.trouverTous().size());

        System.out.println("Emprunts en cours : "
                + emprunts.trouverEnCours().size());

        System.out.println("\n===== STOCK DES DOCUMENTS =====");

        documents.trouverTous().forEach(document ->
                System.out.println(
                        document.getTitre() + " : "
                                + document.getExemplairesDisponibles()
                                + "/" + document.getNbExemplaires()
                )
        );
    }
}
