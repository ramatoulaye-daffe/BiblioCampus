package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.Emprunt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.time.LocalDate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Enseignant;

import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

import java.sql.Statement;
import java.sql.Types;

public class EmpruntDaoJdbc implements EmpruntDao {

    private final FournisseurConnexion fournisseur;

    private static final String SQL_AJOUTER = """
        INSERT INTO emprunt (
            matricule,
            code_document,
            date_emprunt,
            date_retour_prevue,
            date_retour_effective
        )
        VALUES (?, ?, ?, ?, NULL)
        """;

    private static final String SQL_SORTIR_EXEMPLAIRE = """
        UPDATE document
        SET exemplaires_disponibles = exemplaires_disponibles - 1
        WHERE code = ?
        AND exemplaires_disponibles > 0
        """;

    private static final String SQL_ENREGISTRER_RETOUR = """
        UPDATE emprunt
        SET date_retour_effective = ?
        WHERE id = ?
        AND date_retour_effective IS NULL
        """;

    private static final String SQL_RENTRER_EXEMPLAIRE = """
        UPDATE document
        SET exemplaires_disponibles = exemplaires_disponibles + 1
        WHERE code = ?
        AND exemplaires_disponibles < nb_exemplaires
        """;

    private static final String SQL_TROUVER_PAR_ID = """
        SELECT
            e.id AS emprunt_id,
            e.matricule,
            e.code_document,
            e.date_emprunt,
            e.date_retour_prevue,
            e.date_retour_effective,

            a.type AS adherent_type,
            a.nom AS adherent_nom,
            a.prenom AS adherent_prenom,
            a.email AS adherent_email,
            a.niveau AS adherent_niveau,
            a.departement AS adherent_departement,

            d.type AS document_type,
            d.code AS document_code,
            d.titre AS document_titre,
            d.annee AS document_annee,
            d.nb_exemplaires AS document_nb_exemplaires,
            d.exemplaires_disponibles AS document_exemplaires_disponibles,
            d.auteur AS document_auteur,
            d.isbn AS document_isbn,
            d.filiere AS document_filiere,
            d.numero AS document_numero

        FROM emprunt e

        INNER JOIN adherent a
            ON e.matricule = a.matricule

        INNER JOIN document d
            ON e.code_document = d.code

        WHERE e.id = ?
        """;

    private static final String SQL_EN_COURS_PAR_ADHERENT = """
        SELECT
            e.id AS emprunt_id,
            e.matricule,
            e.code_document,
            e.date_emprunt,
            e.date_retour_prevue,
            e.date_retour_effective,

            a.type AS adherent_type,
            a.nom AS adherent_nom,
            a.prenom AS adherent_prenom,
            a.email AS adherent_email,
            a.niveau AS adherent_niveau,
            a.departement AS adherent_departement,

            d.type AS document_type,
            d.code AS document_code,
            d.titre AS document_titre,
            d.annee AS document_annee,
            d.nb_exemplaires AS document_nb_exemplaires,
            d.exemplaires_disponibles AS document_exemplaires_disponibles,
            d.auteur AS document_auteur,
            d.isbn AS document_isbn,
            d.filiere AS document_filiere,
            d.numero AS document_numero

        FROM emprunt e

        INNER JOIN adherent a
            ON e.matricule = a.matricule

        INNER JOIN document d
            ON e.code_document = d.code

        WHERE e.matricule = ?
        AND e.date_retour_effective IS NULL

        ORDER BY e.date_emprunt DESC
        """;

    private static final String SQL_EMPRUNTS_EN_COURS = """
        SELECT
            e.id AS emprunt_id,
            e.matricule,
            e.code_document,
            e.date_emprunt,
            e.date_retour_prevue,
            e.date_retour_effective,

            a.type AS adherent_type,
            a.nom AS adherent_nom,
            a.prenom AS adherent_prenom,
            a.email AS adherent_email,
            a.niveau AS adherent_niveau,
            a.departement AS adherent_departement,

            d.type AS document_type,
            d.code AS document_code,
            d.titre AS document_titre,
            d.annee AS document_annee,
            d.nb_exemplaires AS document_nb_exemplaires,
            d.exemplaires_disponibles AS document_exemplaires_disponibles,
            d.auteur AS document_auteur,
            d.isbn AS document_isbn,
            d.filiere AS document_filiere,
            d.numero AS document_numero

        FROM emprunt e

        INNER JOIN adherent a
            ON e.matricule = a.matricule

        INNER JOIN document d
            ON e.code_document = d.code

        WHERE e.date_retour_effective IS NULL

        ORDER BY e.date_retour_prevue ASC
        """;

    private static final String SQL_TROUVER_TOUS = """
        SELECT
            e.id AS emprunt_id,
            e.matricule,
            e.code_document,
            e.date_emprunt,
            e.date_retour_prevue,
            e.date_retour_effective,

            a.type AS adherent_type,
            a.nom AS adherent_nom,
            a.prenom AS adherent_prenom,
            a.email AS adherent_email,
            a.niveau AS adherent_niveau,
            a.departement AS adherent_departement,

            d.type AS document_type,
            d.code AS document_code,
            d.titre AS document_titre,
            d.annee AS document_annee,
            d.nb_exemplaires AS document_nb_exemplaires,
            d.exemplaires_disponibles AS document_exemplaires_disponibles,
            d.auteur AS document_auteur,
            d.isbn AS document_isbn,
            d.filiere AS document_filiere,
            d.numero AS document_numero

        FROM emprunt e
        INNER JOIN adherent a ON e.matricule = a.matricule
        INNER JOIN document d ON e.code_document = d.code
        ORDER BY e.date_emprunt DESC
        """;


    public EmpruntDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    private Adherent versAdherent(ResultSet rs) throws SQLException {

        String type = rs.getString("adherent_type");
        String matricule = rs.getString("matricule");
        String nom = rs.getString("adherent_nom");
        String prenom = rs.getString("adherent_prenom");
        String email = rs.getString("adherent_email");

        if ("ETUDIANT".equalsIgnoreCase(type)) {
            return new Etudiant(
                    matricule,
                    nom,
                    prenom,
                    email,
                    rs.getString("adherent_niveau")
            );
        }

        if ("ENSEIGNANT".equalsIgnoreCase(type)) {
            return new Enseignant(
                    matricule,
                    nom,
                    prenom,
                    email,
                    rs.getString("adherent_departement")
            );
        }

        throw new SQLException("Type d'adhérent inconnu : " + type);
    }

    private Document versDocument(ResultSet rs) throws SQLException {

        String type = rs.getString("document_type");
        String code = rs.getString("document_code");
        String titre = rs.getString("document_titre");
        int annee = rs.getInt("document_annee");

        Document document;

        switch (type.toUpperCase()) {

            case "LIVRE":
                document = new Livre(
                        code,
                        titre,
                        annee,
                        rs.getInt("document_nb_exemplaires"),
                        rs.getString("document_auteur"),
                        rs.getString("document_isbn")
                );
                break;

            case "MEMOIRE":
                document = new Memoire(
                        code,
                        titre,
                        annee,
                        rs.getString("document_auteur"),
                        rs.getString("document_filiere")
                );
                break;

            case "REVUE":
                document = new Revue(
                        code,
                        titre,
                        annee,
                        rs.getInt("document_nb_exemplaires"),
                        rs.getInt("document_numero")
                );
                break;

            default:
                throw new SQLException("Type de document inconnu : " + type);
        }

        document.setExemplairesDisponibles(
                rs.getInt("document_exemplaires_disponibles")
        );

        return document;
    }

    private Emprunt versEmprunt(ResultSet rs) throws SQLException {

        Adherent adherent = versAdherent(rs);
        Document document = versDocument(rs);

        LocalDate dateEmprunt =
                rs.getDate("date_emprunt").toLocalDate();

        LocalDate dateRetourPrevue =
                rs.getDate("date_retour_prevue").toLocalDate();

        Emprunt emprunt = new Emprunt(
                adherent,
                document,
                dateEmprunt,
                dateRetourPrevue
        );

        // Restaurer la date de retour effective si elle existe
        java.sql.Date retour = rs.getDate("date_retour_effective");

        if (retour != null) {
            emprunt.marquerRetour(retour.toLocalDate());
        }

        emprunt.attribuerId(rs.getLong("emprunt_id"));

        return emprunt;
    }

    @Override
    public void enregistrerEmprunt(Emprunt emprunt) {

        Connection connexion = null;

        try {
            connexion = fournisseur.getConnexion();            connexion.setAutoCommit(false);

            // 1. Enregistrer l'emprunt
            try (PreparedStatement ps = connexion.prepareStatement(
                    SQL_AJOUTER,
                    Statement.RETURN_GENERATED_KEYS)) {

                ps.setString(1, emprunt.getAdherent().getMatricule());
                ps.setString(2, emprunt.getDocument().getCode());
                ps.setDate(3, Date.valueOf(emprunt.getDateEmprunt()));
                ps.setDate(4, Date.valueOf(emprunt.getDateRetourPrevue()));

                ps.executeUpdate();

                // 2. Récupérer l'identifiant généré
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (!rs.next()) {
                        throw new SQLException(
                                "Impossible de récupérer l'identifiant de l'emprunt."
                        );
                    }

                    long id = rs.getLong(1);

                    // 3. Diminuer le stock du document
                    try (PreparedStatement stock = connexion.prepareStatement(
                            SQL_SORTIR_EXEMPLAIRE)) {

                        stock.setString(1, emprunt.getDocument().getCode());

                        int lignesModifiees = stock.executeUpdate();

                        if (lignesModifiees == 0) {
                            throw new DaoException(
                                    "Aucun exemplaire disponible pour ce document."
                            );
                        }
                    }

                    // 4. Valider la transaction
                    connexion.commit();

                    // 5. Attribuer l'identifiant à l'objet Java
                    emprunt.attribuerId(id);
                }
            }

        } catch (SQLException | RuntimeException e) {

            if (connexion != null) {
                try {
                    connexion.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
            }

            if (e instanceof DaoException) {
                throw (DaoException) e;
            }

            throw new DaoException(
                    "Erreur lors de l'enregistrement de l'emprunt.",
                    e
            );

        } finally {

            if (connexion != null) {
                try {
                    connexion.setAutoCommit(true);
                    connexion.close();
                } catch (SQLException e) {
                    throw new DaoException(
                            "Erreur lors de la fermeture de la connexion.",
                            e
                    );
                }
            }
        }
    }

    @Override
    public void enregistrerRetour(Emprunt emprunt) {

        Connection connexion = null;

        try {
            connexion = fournisseur.getConnexion();
            connexion.setAutoCommit(false);

            // 1. Enregistrer la date du retour
            try (PreparedStatement ps = connexion.prepareStatement(
                    SQL_ENREGISTRER_RETOUR)) {

                ps.setDate(
                        1,
                        Date.valueOf(emprunt.getDateRetourEffective())
                );

                ps.setLong(2, emprunt.getId());

                int lignesModifiees = ps.executeUpdate();

                if (lignesModifiees == 0) {
                    throw new DaoException(
                            "Emprunt introuvable ou déjà retourné."
                    );
                }
            }

            // 2. Réintégrer le document dans le stock
            try (PreparedStatement ps = connexion.prepareStatement(
                    SQL_RENTRER_EXEMPLAIRE)) {

                ps.setString(1, emprunt.getDocument().getCode());

                int lignesModifiees = ps.executeUpdate();

                if (lignesModifiees == 0) {
                    throw new DaoException(
                            "Impossible de réintégrer cet exemplaire."
                    );
                }
            }

            // 3. Valider les deux opérations
            connexion.commit();

        } catch (SQLException | RuntimeException e) {

            if (connexion != null) {
                try {
                    connexion.rollback();
                } catch (SQLException rollbackException) {
                    e.addSuppressed(rollbackException);
                }
            }

            if (e instanceof DaoException) {
                throw (DaoException) e;
            }

            throw new DaoException(
                    "Erreur lors de l'enregistrement du retour.",
                    e
            );

        } finally {

            if (connexion != null) {
                try {
                    connexion.setAutoCommit(true);
                    connexion.close();
                } catch (SQLException e) {
                    throw new DaoException(
                            "Erreur lors de la fermeture de la connexion.",
                            e
                    );
                }
            }
        }
    }

    @Override
    public Optional<Emprunt> trouverParId(int id) {

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(
                     SQL_TROUVER_PAR_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(versEmprunt(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche de l'emprunt : " + id,
                    e
            );
        }
    }

    @Override
    public List<Emprunt> trouverEnCoursParAdherent(String matricule) {

        List<Emprunt> emprunts = new ArrayList<>();

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(
                     SQL_EN_COURS_PAR_ADHERENT)) {

            ps.setString(1, matricule);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    emprunts.add(versEmprunt(rs));
                }
            }

            return emprunts;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche des emprunts de l'adhérent : "
                            + matricule,
                    e
            );
        }
    }

    @Override
    public List<Emprunt> trouverEnCours() {

        List<Emprunt> emprunts = new ArrayList<>();

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(
                     SQL_EMPRUNTS_EN_COURS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                emprunts.add(versEmprunt(rs));
            }

            return emprunts;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des emprunts en cours.",
                    e
            );
        }
    }

    @Override
    public List<Emprunt> trouverTous() {

        List<Emprunt> emprunts = new ArrayList<>();

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement ps = connexion.prepareStatement(
                     SQL_TROUVER_TOUS);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                emprunts.add(versEmprunt(rs));
            }

            return emprunts;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération de tous les emprunts.",
                    e
            );
        }
    }


}