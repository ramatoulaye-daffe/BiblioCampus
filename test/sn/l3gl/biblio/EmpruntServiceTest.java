
package sn.l3gl.biblio;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import sn.l3gl.biblio.dao.memoire.*;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.service.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertEquals;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.BiblioException;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

class EmpruntServiceTest {

    private static final LocalDate AUJOURDHUI =
            LocalDate.of(2026, 11, 27);

    private DocumentDaoMemoire documents;
    private AdherentDaoMemoire adherents;
    private EmpruntDaoMemoire emprunts;
    private EmpruntService service;

    @BeforeEach
    void preparer() {

        documents = new DocumentDaoMemoire();
        adherents = new AdherentDaoMemoire();

        emprunts = new EmpruntDaoMemoire(
                documents,
                adherents
        );

        ZoneId zone = ZoneId.of("Africa/Dakar");

        Clock horloge = Clock.fixed(
                AUJOURDHUI.atStartOfDay(zone).toInstant(),
                zone
        );

        service = new EmpruntService(
                adherents,
                documents,
                emprunts,
                Regles.avecAccesMemoires(),new PenalitePlafonnee(
                new PenaliteJournaliere(),
                5_000
                ),
                horloge
        );
    }

    @Test
    void unRetardEmpecheDEmprunter() {

        EmpruntImpossibleException ex = assertThrows(
                EmpruntImpossibleException.class,
                () -> service.emprunter("E002", "L006")
        );

        assertEquals(
                EmpruntImpossibleException.Motif.RETARD_NON_REGLE,
                ex.getMotif()
        );
    }

    @Test
    void retourEmpruntEnRetardCalculePenalite() throws BiblioException {

        long penalite = service.retourner(3);

        assertEquals(3_600L, penalite);
    }

    @Test
    void penaliteNeDepassePasLePlafond() throws BiblioException {

        Emprunt empruntAncien = new Emprunt(
                adherents.trouverParId("E004").orElseThrow(),
                documents.trouverParId("L006").orElseThrow(),
                LocalDate.of(2026, 9, 1),
                LocalDate.of(2026, 9, 28)
        );

        empruntAncien.getDocument().sortirExemplaire();

        emprunts.ajouterEmpruntInitial(empruntAncien, 9);

        long penalite = service.retourner(9);

        assertEquals(5_000L, penalite);
    }

    @Test
    void adherentSansRetardPeutEmprunter() {

        assertDoesNotThrow(
                () -> service.emprunter("E004", "L006")
        );

        assertEquals(
                1,
                emprunts.trouverEnCoursParAdherent("E004").size()
        );
    }

    @Test
    void documentIndisponibleNePeutPasEtreEmprunte() {

        EmpruntImpossibleException ex = assertThrows(
                EmpruntImpossibleException.class,
                () -> service.emprunter("E004", "L004")
        );

        assertEquals(
                EmpruntImpossibleException.Motif.INDISPONIBLE,
                ex.getMotif()
        );
    }

}
