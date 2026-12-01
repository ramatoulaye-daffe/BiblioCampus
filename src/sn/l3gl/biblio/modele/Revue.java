package sn.l3gl.biblio.modele;

import sn.l3gl.biblio.exception.DonneeInvalideException;

public class Revue extends Document {

    private int numero;

    public Revue(String code, String titre, int annee,
                 int nbExemplaires, int numero) {

        super(code, titre, annee, nbExemplaires);
        setNumero(numero);
    }

    @Override
    public String getType() {
        return "REVUE";
    }

    @Override
    public String getDescription() {
        return "Revue n°" + numero + " - consultation sur place";
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        if (numero < 1) {
            throw new DonneeInvalideException(
                    "Le numéro de la revue doit être positif."
            );
        }

        this.numero = numero;
    }
}