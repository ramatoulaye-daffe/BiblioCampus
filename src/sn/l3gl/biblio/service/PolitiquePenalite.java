
package sn.l3gl.biblio.service;

import sn.l3gl.biblio.modele.Emprunt;
import java.time.LocalDate;

@FunctionalInterface
public interface PolitiquePenalite {

    long calculer(Emprunt emprunt, LocalDate date);

    static PolitiquePenalite aucune() {
        return (emprunt, date) -> 0L;
    }
}
