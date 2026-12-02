package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.EmpruntDao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import sn.l3gl.biblio.modele.Emprunt;
import java.time.LocalDate;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.modele.Document;
import java.util.Optional;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.dao.jdbc.AdherentDaoJdbc;
import sn.l3gl.biblio.modele.Adherent;

public class TestEmpruntDaoJdbc {

    public static void main(String[] args) {

        FournisseurConnexion fournisseur = () ->
                DriverManager.getConnection(
                        "jdbc:mysql://localhost:3306/biblio_campus",
                        "root",
                        ""
                );

        EmpruntDao dao = new EmpruntDaoJdbc(fournisseur);

        DocumentDao documentDao = new DocumentDaoJdbc(fournisseur);

        Document livre = documentDao.trouverParId("L002")
                .orElseThrow(() -> new RuntimeException("Livre L002 introuvable."));

        AdherentDao adherentDao = new AdherentDaoJdbc(fournisseur);

        Adherent adherent = adherentDao.trouverParId("E001")
                .orElseThrow(() -> new RuntimeException("Adhérent E001 introuvable."));
        System.out.println("Connexion et DAO initialisés avec succès !");

        System.out.println("\n===== LISTE DE TOUS LES EMPRUNTS =====");

        dao.trouverTous().forEach(emprunt -> {
            System.out.println(
                    "ID : " + emprunt.getId()
                            + " | Adhérent : " + emprunt.getAdherent().getNom()
                            + " " + emprunt.getAdherent().getPrenom()
                            + " | Document : " + emprunt.getDocument().getTitre()
                            + " | Date d'emprunt : " + emprunt.getDateEmprunt()
                            + " | Retour prévu : " + emprunt.getDateRetourPrevue()
            );
        });

        System.out.println("\n===== EMPRUNTS EN COURS =====");

        dao.trouverEnCours().forEach(emprunt -> {
            System.out.println(
                    "ID : " + emprunt.getId()
                            + " | Adhérent : " + emprunt.getAdherent().getNom()
                            + " " + emprunt.getAdherent().getPrenom()
                            + " | Document : " + emprunt.getDocument().getTitre()
                            + " | Retour prévu : " + emprunt.getDateRetourPrevue()
            );
        });

        System.out.println("\n===== EMPRUNTS D'UN ADHÉRENT =====");

        String matricule = "E001"; // Remplace par un matricule existant dans ta base.

        dao.trouverEnCoursParAdherent(matricule).forEach(emprunt -> {
            System.out.println(
                    "Document : " + emprunt.getDocument().getTitre()
                            + " | Date d'emprunt : " + emprunt.getDateEmprunt()
                            + " | Retour prévu : " + emprunt.getDateRetourPrevue()
            );
        });

        System.out.println("\n===== RECHERCHE D'UN EMPRUNT PAR ID =====");

        int idEmprunt = 1; // Remplace par un ID existant.

        dao.trouverParId(idEmprunt).ifPresentOrElse(
                emprunt -> System.out.println(
                        "Emprunt trouvé : "
                                + emprunt.getDocument().getTitre()
                                + " | Adhérent : "
                                + emprunt.getAdherent().getNom()
                                + " | ID : "
                                + emprunt.getId()
                ),
                () -> System.out.println("Aucun emprunt trouvé.")
        );

        System.out.println("\n===== TEST ENREGISTREMENT EMPRUNT =====");

        // Récupérer un emprunt existant pour retrouver
        // les objets Adherent et Document
        Emprunt nouvelEmprunt = new Emprunt(
                adherent,
                livre,
                LocalDate.now(),
                LocalDate.now().plusDays(14)
        );
        System.out.println("Document utilisé : "
                + nouvelEmprunt.getDocument().getCode());

        System.out.println("Stock disponible : "
                + nouvelEmprunt.getDocument().getExemplairesDisponibles());

        dao.enregistrerEmprunt(nouvelEmprunt);

        System.out.println("Nouvel emprunt enregistré !");
        System.out.println("Identifiant : " + nouvelEmprunt.getId());

        System.out.println("\n===== TEST ENREGISTREMENT RETOUR =====");

        nouvelEmprunt.marquerRetour(LocalDate.now());

        dao.enregistrerRetour(nouvelEmprunt);

        System.out.println("Retour enregistré avec succès !");
        System.out.println("Date de retour : "
                + nouvelEmprunt.getDateRetourEffective());


    }
}