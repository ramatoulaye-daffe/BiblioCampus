package sn.l3gl.biblio;

import java.time.LocalDate;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.modele.Livre;

import java.util.ArrayList;
import java.util.List;

import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;
import sn.l3gl.biblio.modele.Empruntable;

import java.sql.Connection;
import java.sql.SQLException;

import sn.l3gl.biblio.dao.jdbc.ConnexionMySql;

public class Main {

    public static void main(String[] args) {

        try {
            ConnexionMySql fournisseur = ConnexionMySql.depuisFichier();

            try (Connection connexion = fournisseur.getConnexion()) {
                System.out.println("Connexion MySQL réussie !");
                System.out.println("Base : " + connexion.getCatalog());
            }

        } catch (SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
        }

        Adherent etudiant = new Etudiant(
                "E001", "Diop", "Awa",
                "awa.diop@example.com", "L3"
        );

        Livre livre = new Livre(
                "L001",
                "Clean Code",
                2008,
                3,
                "Robert C. Martin",
                "9780132350884"
        );

        Emprunt emprunt = new Emprunt(
                etudiant,
                livre,
                LocalDate.of(2026, 12, 1),
                LocalDate.of(2026, 12, 10)
        );

        System.out.println("=== TEST EMPRUNT ===");

        System.out.println("Adhérent : " +
                emprunt.getAdherent().getNomComplet());

        System.out.println("Document : " +
                emprunt.getDocument().getTitre());

        System.out.println("En cours : " +
                emprunt.estEnCours());

        System.out.println("En retard au 15/12 : " +
                emprunt.estEnRetard(LocalDate.of(2026, 12, 15)));

        System.out.println("Jours de retard : " +
                emprunt.joursDeRetard(LocalDate.of(2026, 12, 15)));

        emprunt.marquerRetour(LocalDate.of(2026, 12, 15));

        System.out.println("En cours après retour : " + emprunt.estEnCours());


        List<Document> fonds = new ArrayList<>();

        fonds.add(new Livre(
                "L001",
                "Clean Code",
                2008,
                3,
                "Robert C. Martin",
                "9780132350884"
        ));

        fonds.add(new Memoire(
                "M001",
                "Gestion des bibliothèques",
                2025,
                "Moustapha Gueye",
                "Génie Logiciel"
        ));

        fonds.add(new Revue(
                "R001",
                "Informatique Magazine",
                2024,
                2,
                11
        ));

        System.out.println("=== FONDS DOCUMENTAIRE ===");

        for (Document d : fonds) {
            System.out.println(d.getType() + " : " + d.getDescription());
        }

        long nb = fonds.stream()
                .filter(d -> d instanceof Empruntable)
                .count();

        System.out.println("Documents empruntables : " + nb);

        EmpruntImpossibleException exception =
                new EmpruntImpossibleException(
                        EmpruntImpossibleException.Motif.QUOTA_ATTEINT,
                        "L'étudiant a atteint son quota d'emprunts."
                );

        System.out.println("Motif : " + exception.getMotif());
        System.out.println("Message : " + exception.getMessage());

    }


}
