package sn.l3gl.biblio.service;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.modele.Emprunt;

public class RegleAucunRetard implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande)
            throws EmpruntImpossibleException {

        boolean aUnRetard = demande.empruntsEnCours()
                .stream()
                .anyMatch(emprunt ->
                        emprunt.estEnRetard(demande.date())
                );

        if (aUnRetard) {
            throw new EmpruntImpossibleException(
                    EmpruntImpossibleException.Motif.RETARD_NON_REGLE,
                    "L'adhérent possède un emprunt en retard."
            );
        }
    }
}