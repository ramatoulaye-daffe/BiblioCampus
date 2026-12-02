package sn.l3gl.biblio.dao;

import sn.l3gl.biblio.modele.Emprunt;

import java.util.List;
import java.util.Optional;

public interface EmpruntDao {

    // Enregistrer un nouvel emprunt
    void enregistrerEmprunt(Emprunt emprunt);

    // Enregistrer le retour d'un document
    void enregistrerRetour(Emprunt emprunt);

    // Rechercher un emprunt par son identifiant
    Optional<Emprunt> trouverParId(int id);

    // Trouver les emprunts en cours d'un adhérent
    List<Emprunt> trouverEnCoursParAdherent(String matricule);

    // Trouver tous les emprunts en cours
    List<Emprunt> trouverEnCours();

    // Trouver tous les emprunts
    List<Emprunt> trouverTous();
}