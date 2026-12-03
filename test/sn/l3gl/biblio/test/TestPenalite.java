package sn.l3gl.biblio.test;

import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.service.PolitiquePenalite;
import sn.l3gl.biblio.service.PenaliteJournaliere;
import sn.l3gl.biblio.service.PenalitePlafonnee;

import java.time.LocalDate;

public class TestPenalite {

    public static void main(String[] args) {

        // Création d'un étudiant
        Etudiant etudiant = new Etudiant(
                "ETU001",
                "Diop",
                "Aminata",
                "aminata@gmail.com",
                "L3"
        );

        // Création d'un livre
        Livre livre = new Livre(
                "L001",
                "Clean Code",
                2008,
                3,
                "Robert C. Martin",
                "9780132350884"
        );

        // Date de l'emprunt
        LocalDate dateEmprunt = LocalDate.of(2026, 1, 1);

        // Création de l'emprunt
        Emprunt emprunt = new Emprunt(
                etudiant,
                livre,
                dateEmprunt,
                dateEmprunt.plusDays(21)
        );

        // Stratégie 1 : pénalité journalière
        PolitiquePenalite penaliteSimple = new PenaliteJournaliere();

        // Date de retour après 36 jours de retard
        LocalDate dateRetour1 = emprunt.getDateRetourPrevue().plusDays(36);

        long montant1 = penaliteSimple.calculer(emprunt, dateRetour1);

        System.out.println("Pénalité pour 36 jours de retard : "
                + montant1 + " FCFA");


        // Stratégie 2 : pénalité journalière avec plafond de 5000 FCFA
        PolitiquePenalite penalitePlafonnee = new PenalitePlafonnee(
                new PenaliteJournaliere(),
                5000
        );

        // Date de retour après 80 jours de retard
        LocalDate dateRetour2 = emprunt.getDateRetourPrevue().plusDays(80);

        long montant2 = penalitePlafonnee.calculer(emprunt, dateRetour2);

        System.out.println("Pénalité pour 80 jours de retard : "
                + montant2 + " FCFA");

    }
}