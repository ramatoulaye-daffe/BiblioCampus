
package sn.l3gl.biblio.exception;

public class RessourceIntrouvableException extends BiblioException {

    public RessourceIntrouvableException(String message) {
        super(message);
    }

    public RessourceIntrouvableException(
            String typeRessource, Object identifiant) {

        super(typeRessource + " introuvable : " + identifiant);
    }
}
