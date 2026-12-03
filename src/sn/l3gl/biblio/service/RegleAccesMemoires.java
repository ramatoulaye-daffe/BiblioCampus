package sn.l3gl.biblio.service;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Memoire;

public class RegleAccesMemoires implements RegleEmprunt {

    @Override
    public void verifier(DemandeEmprunt demande)
            throws EmpruntImpossibleException {

        // La règle concerne uniquement les mémoires
        if (!(demande.document() instanceof Memoire)) {
            return;
        }

        // Vérifier si l'adhérent est autorisé
        boolean autorise = demande.adherent().getType().equals("ENSEIGNANT");

        if (demande.adherent() instanceof Etudiant etudiant) {
            autorise = etudiant.estEnMaster();
        }

        if (!autorise) {
            throw new EmpruntImpossibleException(
                    EmpruntImpossibleException.Motif.ACCES_REFUSE,
                    "Seuls les enseignants et les étudiants en Master peuvent emprunter les mémoires."
            );
        }
    }
}