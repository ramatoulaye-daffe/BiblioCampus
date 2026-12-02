
package sn.l3gl.biblio.modele;

import java.time.LocalDate;
import java.util.Objects;

public class Emprunt {

    private Long id;
    private final Adherent adherent;
    private final Document document;
    private final LocalDate dateEmprunt;
    private final LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;


    public Emprunt(Adherent adherent, Document document,
                   LocalDate dateEmprunt,
                   LocalDate dateRetourPrevue) {

        this.adherent = Objects.requireNonNull(
                adherent, "L'adhérent est obligatoire."
        );

        this.document = Objects.requireNonNull(
                document, "Le document est obligatoire."
        );

        this.dateEmprunt = Objects.requireNonNull(
                dateEmprunt, "La date d'emprunt est obligatoire."
        );

        this.dateRetourPrevue = Objects.requireNonNull(
                dateRetourPrevue, "La date de retour prévue est obligatoire."
        );

        if (dateRetourPrevue.isBefore(dateEmprunt)) {
            throw new IllegalArgumentException(
                    "La date de retour prévue ne peut pas être antérieure à la date d'emprunt."
            );
        }
    }

    //getters

    public Long getId() {
        return id;
    }

    public void attribuerId(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "L'identifiant doit être positif."
            );
        }

        if (this.id != null) {
            throw new IllegalStateException(
                    "L'identifiant est déjà attribué."
            );
        }

        this.id = id;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    public Document getDocument() {
        return document;
    }

    public LocalDate getDateEmprunt() {
        return dateEmprunt;
    }

    public LocalDate getDateRetourPrevue() {
        return dateRetourPrevue;
    }

    public LocalDate getDateRetourEffective() {
        return dateRetourEffective;
    }

    //emprunt est en cours
    public boolean estEnCours() {
        return dateRetourEffective == null;
    }

    //emprunt est en retard
    public boolean estEnRetard(LocalDate jour) {
        return estEnCours() && jour.isAfter(dateRetourPrevue);
    }

    //calcule le nombre de jours de retard
    public long joursDeRetard(LocalDate jour) {
        if (!estEnRetard(jour)) {
            return 0;
        }

        return java.time.temporal.ChronoUnit.DAYS.between(
                dateRetourPrevue, jour
        );
    }

    //Marquer le retour du document

    public void marquerRetour(LocalDate jour) {

        Objects.requireNonNull(
                jour, "La date de retour est obligatoire."
        );

        if (!estEnCours()) {
            throw new IllegalStateException(
                    "Ce document a déjà été rendu."
            );
        }

        if (jour.isBefore(dateEmprunt)) {
            throw new IllegalArgumentException(
                    "La date de retour ne peut pas être antérieure à l'emprunt."
            );
        }

        this.dateRetourEffective = jour;
    }


}
