package sn.l3gl.biblio;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;

import sn.l3gl.biblio.dao.jdbc.AdherentDaoJdbc;
import sn.l3gl.biblio.dao.jdbc.DocumentDaoJdbc;
import sn.l3gl.biblio.dao.jdbc.EmpruntDaoJdbc;

import sn.l3gl.biblio.dao.memoire.AdherentDaoMemoire;
import sn.l3gl.biblio.dao.memoire.DocumentDaoMemoire;
import sn.l3gl.biblio.dao.memoire.EmpruntDaoMemoire;

import sn.l3gl.biblio.service.EmpruntService;
import sn.l3gl.biblio.service.StatistiquesService;
import sn.l3gl.biblio.service.Scenario;
import sn.l3gl.biblio.service.AffichageConsole;

import sn.l3gl.biblio.service.Regles;
import sn.l3gl.biblio.service.PolitiquePenalite;
import sn.l3gl.biblio.service.PenaliteJournaliere;
import sn.l3gl.biblio.service.PenalitePlafonnee;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import java.util.Arrays;

import sn.l3gl.biblio.dao.jdbc.FournisseurConnexion;
import sn.l3gl.biblio.dao.jdbc.ConnexionMySql;

import sn.l3gl.biblio.exception.DaoException;

public class Main {

    public static void main(String[] args) {

        try {

            boolean modeMemoire = Arrays.asList(args).contains("--memoire");

            LocalDate date = LocalDate.now();

            for (String arg : args) {
                if (arg.startsWith("--date=")) {
                    date = LocalDate.parse(arg.substring(7));
                }
            }

            Clock horloge = Clock.fixed(
                    date.atStartOfDay(ZoneId.systemDefault()).toInstant(),
                    ZoneId.systemDefault()
            );

            System.out.println("Mode : "
                    + (modeMemoire ? "MÉMOIRE" : "MYSQL"));

            System.out.println("Date : " + date);

            AdherentDao adherents;
            DocumentDao documents;
            EmpruntDao emprunts;

            if (modeMemoire) {

                AdherentDaoMemoire adherentsMemoire = new AdherentDaoMemoire();
                DocumentDaoMemoire documentsMemoire = new DocumentDaoMemoire();

                adherents = adherentsMemoire;
                documents = documentsMemoire;

                emprunts = new EmpruntDaoMemoire(
                        documentsMemoire,
                        adherentsMemoire
                );

            }else {

                FournisseurConnexion fournisseur =
                        ConnexionMySql.depuisFichier();

                adherents = new AdherentDaoJdbc(fournisseur);
                documents = new DocumentDaoJdbc(fournisseur);
                emprunts = new EmpruntDaoJdbc(fournisseur);
            }

            PolitiquePenalite penalite = new PenalitePlafonnee(
                    new PenaliteJournaliere(),
                    5_000
            );

            EmpruntService service = new EmpruntService(
                    adherents,
                    documents,
                    emprunts,
                    Regles.standard(),
                    penalite,
                    horloge
            );

            StatistiquesService stats = new StatistiquesService(emprunts);

            Scenario scenario = new Scenario(
                    service,
                    stats,
                    documents,
                    new AffichageConsole(System.out)
            );

            if (modeMemoire) {
                scenario.executer(date);
            } else {
                System.out.println("Mode MySQL : connexion à la base réussie.");
                System.out.println("Aucune opération de démonstration exécutée.");
            }

        } catch (DaoException e) {
            System.err.println("Erreur d'accès aux données : " + e.getMessage());

            if (e.getCause() != null) {
                System.err.println("Cause : " + e.getCause().getMessage());
            }
        }


    }

}
