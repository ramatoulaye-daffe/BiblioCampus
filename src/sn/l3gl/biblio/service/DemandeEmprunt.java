package sn.l3gl.biblio.service;

import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;

import java.time.LocalDate;
import java.util.List;

public record DemandeEmprunt(
        Adherent adherent,
        Document document,
        List<Emprunt> empruntsEnCours,
        LocalDate date
) {}