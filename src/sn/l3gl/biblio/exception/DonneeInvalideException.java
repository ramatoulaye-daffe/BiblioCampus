
package sn.l3gl.biblio.exception;

/**
 * Exception non vérifiée : une donnée viole un invariant.
 */
public class DonneeInvalideException extends RuntimeException {

    public DonneeInvalideException(String message) {
        super(message);
    }
}
