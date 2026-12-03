
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.modele.*;
import sn.l3gl.biblio.modele.Emprunt;
import java.time.LocalDate;

public class JeuDeDonnees {

    public static void remplir(
            DocumentDaoMemoire documents,
            AdherentDaoMemoire adherents,
            EmpruntDaoMemoire emprunts) {


        // =====================================
        // 1. AJOUT DES ADHÉRENTS
        // =====================================

        adherents.ajouter(new Etudiant(
                "E001", "Diop", "Awa",
                "awa.diop@etu.campus.sn", "L3"
        ));

        adherents.ajouter(new Etudiant(
                "E002", "Ndiaye", "Moussa",
                "moussa.ndiaye@etu.campus.sn", "L3"
        ));

        adherents.ajouter(new Etudiant(
                "E003", "Fall", "Fatou",
                "fatou.fall@etu.campus.sn", "M1"
        ));

        adherents.ajouter(new Etudiant(
                "E004", "Sow", "Ibrahima",
                "ibrahima.sow@etu.campus.sn", "L2"
        ));

        adherents.ajouter(new Enseignant(
                "P001", "Sarr", "Mamadou",
                "mamadou.sarr@campus.sn", "Génie Logiciel"
        ));

        adherents.ajouter(new Enseignant(
                "P002", "Ba", "Aïssatou",
                "aissatou.ba@campus.sn", "Réseaux et Télécoms"
        ));



        // =====================================
        // 2. AJOUT DES LIVRES
        // =====================================

        Livre livre1 = new Livre(
                "L001", "Clean Code", 2008, 3,
                "Robert C. Martin", "9780132350884"
        );
        livre1.setExemplairesDisponibles(1);
        documents.ajouter(livre1);

        Livre livre2 = new Livre(
                "L002", "Effective Java", 2018, 2,
                "Joshua Bloch", "9780134685991"
        );
        livre2.setExemplairesDisponibles(1);
        documents.ajouter(livre2);

        Livre livre3 = new Livre(
                "L003", "Head First Design Patterns", 2020, 2,
                "Eric Freeman", "9781492078005"
        );
        livre3.setExemplairesDisponibles(2);
        documents.ajouter(livre3);

        Livre livre4 = new Livre(
                "L004", "Design Patterns", 1994, 1,
                "Erich Gamma", "9780201633610"
        );
        livre4.setExemplairesDisponibles(0);
        documents.ajouter(livre4);

        Livre livre5 = new Livre(
                "L005", "Refactoring", 2018, 1,
                "Martin Fowler", "9780134757599"
        );
        livre5.setExemplairesDisponibles(0);
        documents.ajouter(livre5);

        Livre livre6 = new Livre(
                "L006", "Introduction to Algorithms", 2022, 2,
                "Thomas H. Cormen", "9780262046305"
        );
        livre6.setExemplairesDisponibles(2);
        documents.ajouter(livre6);



        // =====================================
        // 3. AJOUT DES MÉMOIRES
        // =====================================

        Memoire memoire1 = new Memoire(
                "M001",
                "Application de gestion des inscriptions en ligne",
                2025,
                "Moustapha Gueye",
                "Génie Logiciel"
        );

        documents.ajouter(memoire1);

        Memoire memoire2 = new Memoire(
                "M002",
                "Supervision d'un réseau de campus avec SNMP",
                2024,
                "Khady Mbaye",
                "Réseaux et Télécoms"
        );

        documents.ajouter(memoire2);



        // =====================================
        // 4. AJOUT DES REVUES
        // =====================================

        Revue revue1 = new Revue(
                "R001",
                "Communications of the ACM",
                2025,
                1,
                11
        );
        revue1.setExemplairesDisponibles(1);
        documents.ajouter(revue1);

        Revue revue2 = new Revue(
                "R002",
                "IEEE Software",
                2025,
                2,
                6
        );
        revue2.setExemplairesDisponibles(2);
        documents.ajouter(revue2);


        // =====================================
        // 5. AJOUT DES 8 EMPRUNTS INITIAUX
        // =====================================

        emprunts.ajouterEmpruntInitial(
                new Emprunt(
                        adherents.trouverParId("E001").orElseThrow(),
                        documents.trouverParId("L001").orElseThrow(),
                        LocalDate.parse("2026-11-10"),
                        LocalDate.parse("2026-12-01")
                ), 1
        );

        emprunts.ajouterEmpruntInitial(
                new Emprunt(
                        adherents.trouverParId("E001").orElseThrow(),
                        documents.trouverParId("L002").orElseThrow(),
                        LocalDate.parse("2026-11-15"),
                        LocalDate.parse("2026-12-06")
                ), 2
        );

        emprunts.ajouterEmpruntInitial(
                new Emprunt(
                        adherents.trouverParId("E002").orElseThrow(),
                        documents.trouverParId("L005").orElseThrow(),
                        LocalDate.parse("2026-10-01"),
                        LocalDate.parse("2026-10-22")
                ), 3
        );

        emprunts.ajouterEmpruntInitial(
                new Emprunt(
                        adherents.trouverParId("P001").orElseThrow(),
                        documents.trouverParId("L004").orElseThrow(),
                        LocalDate.parse("2026-11-01"),
                        LocalDate.parse("2026-11-22")
                ), 4
        );

        Emprunt emprunt5 = new Emprunt(
                adherents.trouverParId("E003").orElseThrow(),
                documents.trouverParId("M001").orElseThrow(),
                LocalDate.parse("2026-10-05"),
                LocalDate.parse("2026-10-12")
        );
        emprunt5.marquerRetour(LocalDate.parse("2026-10-11"));
        emprunts.ajouterEmpruntInitial(emprunt5, 5);

        Emprunt emprunt6 = new Emprunt(
                adherents.trouverParId("E004").orElseThrow(),
                documents.trouverParId("L001").orElseThrow(),
                LocalDate.parse("2026-09-15"),
                LocalDate.parse("2026-10-06")
        );
        emprunt6.marquerRetour(LocalDate.parse("2026-10-10"));
        emprunts.ajouterEmpruntInitial(emprunt6, 6);

        Emprunt emprunt7 = new Emprunt(
                adherents.trouverParId("E002").orElseThrow(),
                documents.trouverParId("L003").orElseThrow(),
                LocalDate.parse("2026-09-20"),
                LocalDate.parse("2026-10-11")
        );
        emprunt7.marquerRetour(LocalDate.parse("2026-10-05"));
        emprunts.ajouterEmpruntInitial(emprunt7, 7);

        emprunts.ajouterEmpruntInitial(
                new Emprunt(
                        adherents.trouverParId("E003").orElseThrow(),
                        documents.trouverParId("L001").orElseThrow(),
                        LocalDate.parse("2026-11-20"),
                        LocalDate.parse("2026-12-11")
                ), 8
        );


    }
}
