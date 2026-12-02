
package sn.l3gl.biblio.service;

import sn.l3gl.biblio.modele.Emprunt;
import java.time.LocalDate;
import java.util.Objects;

public class PenalitePlafonnee implements PolitiquePenalite {

    private final PolitiquePenalite base;
    private final long plafond;

    public PenalitePlafonnee(PolitiquePenalite base, long plafond) {
        this.base = Objects.requireNonNull(base);

        if (plafond < 0) {
            throw new IllegalArgumentException(
                    "Le plafond ne peut pas être négatif."
            );
        }

        this.plafond = plafond;
    }

    @Override
    public long calculer(Emprunt emprunt, LocalDate date) {
        return Math.min(base.calculer(emprunt, date), plafond);
    }
}
