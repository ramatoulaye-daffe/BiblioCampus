package sn.l3gl.biblio.service;
import sn.l3gl.biblio.exception.EmpruntImpossibleException;

@FunctionalInterface
public interface RegleEmprunt {

    void verifier(DemandeEmprunt demande)
            throws EmpruntImpossibleException;
}