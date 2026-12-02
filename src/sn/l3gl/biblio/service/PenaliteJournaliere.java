
package sn.l3gl.biblio.service;

import sn.l3gl.biblio.modele.Emprunt;
import java.time.LocalDate;

public class PenaliteJournaliere implements PolitiquePenalite {

    private static final long TARIF_PAR_JOUR = 100L;

    @Override
    public long calculer(Emprunt emprunt, LocalDate date) {
        return emprunt.joursDeRetard(date) * TARIF_PAR_JOUR;
    }
}
