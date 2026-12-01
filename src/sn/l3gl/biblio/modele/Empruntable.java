
package sn.l3gl.biblio.modele;

import java.time.LocalDate;

public interface Empruntable {

    int dureeMaxJours();

    //Calcule la date de retour prévue.

    default LocalDate dateRetourPrevue(LocalDate dateEmprunt) {
        return dateEmprunt.plusDays(dureeMaxJours());
    }

}
