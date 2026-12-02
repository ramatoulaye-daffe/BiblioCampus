package sn.l3gl.biblio.service;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;

public class RegleDisponibilite implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande)
            throws EmpruntImpossibleException {

        if (demande.document().getExemplairesDisponibles() <= 0) {

            throw new EmpruntImpossibleException(
                    EmpruntImpossibleException.Motif.INDISPONIBLE,
                    "Aucun exemplaire de ce document n'est disponible."
            );
        }
    }
}