package sn.l3gl.biblio.service;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.dao.EmpruntDao;

import java.util.List;
import java.util.Objects;

import java.time.Clock;

import sn.l3gl.biblio.exception.EmpruntImpossibleException;
import sn.l3gl.biblio.exception.RessourceIntrouvableException;
import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Emprunt;
import sn.l3gl.biblio.modele.Empruntable;

import sn.l3gl.biblio.exception.BiblioException;

import java.time.LocalDate;

public class EmpruntService {

    private final AdherentDao adherentDao;
    private final DocumentDao documentDao;
    private final EmpruntDao empruntDao;
    private final List<RegleEmprunt> regles;
    private final PolitiquePenalite politiquePenalite;
    private final Clock clock;


    public EmpruntService(
            AdherentDao adherentDao,
            DocumentDao documentDao,
            EmpruntDao empruntDao,
            List<RegleEmprunt> regles,
            PolitiquePenalite politiquePenalite,
            Clock clock
    ) {
        this.adherentDao = Objects.requireNonNull(adherentDao);
        this.documentDao = Objects.requireNonNull(documentDao);
        this.empruntDao = Objects.requireNonNull(empruntDao);
        this.regles = List.copyOf(regles);
        this.politiquePenalite = Objects.requireNonNull(politiquePenalite);
        this.clock = Objects.requireNonNull(clock);
    }

    public Emprunt emprunter(String matricule, String codeDocument)
            throws RessourceIntrouvableException, EmpruntImpossibleException {

        // 1. Rechercher l'adhérent
        Adherent adherent = adherentDao.trouverParId(matricule)
                .orElseThrow(() ->
                        new RessourceIntrouvableException("Adhérent", matricule)
                );

        // 2. Rechercher le document
        Document document = documentDao.trouverParId(codeDocument)
                .orElseThrow(() ->
                        new RessourceIntrouvableException("Document", codeDocument)
                );
        // 3. Vérifier si le document peut être emprunté
        if (!(document instanceof Empruntable empruntable)) {
            throw new EmpruntImpossibleException(
                    EmpruntImpossibleException.Motif.NON_EMPRUNTABLE,
                    "Ce document ne peut pas être emprunté."
            );
        }

        // 4. Récupérer les emprunts en cours de l'adhérent
        List<Emprunt> empruntsEnCours =
                empruntDao.trouverEnCoursParAdherent(matricule);

        // 5. Préparer la demande d'emprunt
        LocalDate date = LocalDate.now(clock);

        DemandeEmprunt demande = new DemandeEmprunt(
                adherent,
                document,
                empruntsEnCours,
                date
        );

        // 6. Vérifier toutes les règles d'emprunt
        for (RegleEmprunt regle : regles) {
            regle.verifier(demande);
        }

        // 7. Calculer la date de retour prévue
        LocalDate dateRetourPrevue =
                empruntable.dateRetourPrevue(date);

        // 8. Créer l'emprunt
        Emprunt emprunt = new Emprunt(
                adherent,
                document,
                date,
                dateRetourPrevue
        );

        // 9. Enregistrer l'emprunt
                empruntDao.enregistrerEmprunt(emprunt);

                return emprunt;
    }

    public long retourner(int id) throws BiblioException {
        // 1. Rechercher l'emprunt par son identifiant
        Emprunt emprunt = empruntDao.trouverParId(id)
                .orElseThrow(() ->
                        new RessourceIntrouvableException("Emprunt", id)
                );

        // 2. Vérifier que l'emprunt n'a pas déjà été retourné
        if (!emprunt.estEnCours()) {
            throw new BiblioException(
                    "Cet emprunt a déjà été retourné."
            );
        }

        // 3. Récupérer la date du retour
        LocalDate dateRetour = LocalDate.now(clock);

        // 4. Calculer la pénalité
        long penalite = politiquePenalite.calculer(emprunt, dateRetour);

        // 5. Marquer le retour du document
        emprunt.marquerRetour(dateRetour);

        // 6. Enregistrer le retour dans le DAO
                empruntDao.enregistrerRetour(emprunt);

        // 7. Retourner le montant de la pénalité
                return penalite;
    }


    public List<Emprunt> empruntsEnRetard() {

        LocalDate date = LocalDate.now(clock);

        return empruntDao.trouverEnCours()
                .stream()
                .filter(emprunt -> emprunt.estEnRetard(date))
                .sorted(
                        (e1, e2) -> Long.compare(
                                e2.joursDeRetard(date),
                                e1.joursDeRetard(date)
                        )
                )
                .toList();
    }


    public long penaliteEstimee(Emprunt emprunt) {

        LocalDate date = LocalDate.now(clock);

        return politiquePenalite.calculer(emprunt, date);
    }



}