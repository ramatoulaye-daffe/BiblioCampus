package sn.l3gl.biblio.service;

import java.util.ArrayList;
import java.util.List;

public final class Regles {

    private Regles() {
        // Empêche l'instanciation de cette classe.
    }

    public static List<RegleEmprunt> standard() {

        return List.of(
                new RegleAucunRetard(),
                new RegleDejaEmprunte(),
                new RegleQuota(),
                new RegleDisponibilite()
        );
    }

    public static List<RegleEmprunt> avecAccesMemoires() {

        List<RegleEmprunt> regles = new ArrayList<>(standard());

        regles.add(new RegleAccesMemoires());

        return List.copyOf(regles);
    }
}