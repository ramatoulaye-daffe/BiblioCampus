package sn.l3gl.biblio.service;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;

public class RegleQuota implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande)
            throws EmpruntImpossibleException {

        int quota = demande.adherent().getQuota();

        int nombreEmprunts = demande.empruntsEnCours().size();

        if (nombreEmprunts >= quota) {
            throw new EmpruntImpossibleException(
                    EmpruntImpossibleException.Motif.QUOTA_ATTEINT,
                    "L'adhérent a atteint son quota d'emprunts."
            );
        }
    }
}