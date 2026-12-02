package sn.l3gl.biblio.service;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.modele.Emprunt;

public class RegleDejaEmprunte implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande)
            throws EmpruntImpossibleException {

        boolean dejaEmprunte = demande.empruntsEnCours()
                .stream()
                .anyMatch(emprunt ->
                        emprunt.getDocument().getCode()
                                .equals(demande.document().getCode())
                );

        if (dejaEmprunte) {
            throw new EmpruntImpossibleException(
                    EmpruntImpossibleException.Motif.DEJA_EMPRUNTE,
                    "L'adhérent possède déjà ce document en emprunt."
            );
        }
    }
}