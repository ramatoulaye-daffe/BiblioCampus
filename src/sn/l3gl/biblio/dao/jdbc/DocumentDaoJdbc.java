package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.DocumentDao;
import sn.l3gl.biblio.exception.DaoException;
import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Livre;
import sn.l3gl.biblio.modele.Memoire;
import sn.l3gl.biblio.modele.Revue;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DocumentDaoJdbc implements DocumentDao {

    private final FournisseurConnexion fournisseur;

    public DocumentDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    private Document versDocument(ResultSet rs) throws SQLException {

        String type = rs.getString("type");

        String code = rs.getString("code");
        String titre = rs.getString("titre");
        int annee = rs.getInt("annee");
        int nbExemplaires = rs.getInt("nb_exemplaires");
        int disponibles = rs.getInt("exemplaires_disponibles");

        Document document;

        switch (type.toUpperCase()) {

            case "LIVRE":
                document = new Livre(
                        code,
                        titre,
                        annee,
                        nbExemplaires,
                        rs.getString("auteur"),
                        rs.getString("isbn")
                );
                break;

            case "MEMOIRE":
                document = new Memoire(
                        code,
                        titre,
                        annee,
                        rs.getString("auteur"),
                        rs.getString("filiere")
                );
                break;

            case "REVUE":
                document = new Revue(
                        code,
                        titre,
                        annee,
                        nbExemplaires,
                        rs.getInt("numero")
                );
                break;

            default:
                throw new SQLException("Type de document inconnu : " + type);
        }

        document.setExemplairesDisponibles(disponibles);

        return document;
    }

    @Override
    public List<Document> rechercherParTitre(String motCle) {

        String sql = """
            SELECT code, type, titre, annee,
                   nb_exemplaires, exemplaires_disponibles,
                   auteur, isbn, filiere, numero
            FROM document
            WHERE LOWER(titre) LIKE LOWER(?)
            ORDER BY titre ASC
            """;

        List<Document> documents = new ArrayList<>();

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, "%" + motCle + "%");

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    documents.add(versDocument(rs));
                }
            }

            return documents;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche par titre : " + motCle, e
            );
        }
    }

    @Override
    public void ajouter(Document entite) {

        String sql = """
            INSERT INTO document
            (code, type, titre, annee, nb_exemplaires,
             exemplaires_disponibles, auteur, isbn, filiere, numero)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, entite.getCode());
            stmt.setString(3, entite.getTitre());
            stmt.setInt(4, entite.getAnnee());
            stmt.setInt(5, entite.getNbExemplaires());
            stmt.setInt(6, entite.getExemplairesDisponibles());

            if (entite instanceof Livre livre) {

                stmt.setString(2, "LIVRE");
                stmt.setString(7, livre.getAuteur());
                stmt.setString(8, livre.getIsbn());
                stmt.setNull(9, Types.VARCHAR);
                stmt.setNull(10, Types.INTEGER);

            } else if (entite instanceof Memoire memoire) {

                stmt.setString(2, "MEMOIRE");
                stmt.setString(7, memoire.getAuteur());
                stmt.setNull(8, Types.VARCHAR);
                stmt.setString(9, memoire.getFiliere());
                stmt.setNull(10, Types.INTEGER);

            } else if (entite instanceof Revue revue) {

                stmt.setString(2, "REVUE");
                stmt.setNull(7, Types.VARCHAR);
                stmt.setNull(8, Types.VARCHAR);
                stmt.setNull(9, Types.VARCHAR);
                stmt.setInt(10, revue.getNumero());

            } else {
                throw new DaoException("Type de document non reconnu.");
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout du document.", e);
        }
    }

    @Override
    public Optional<Document> trouverParId(String code) {

        String sql = """
            SELECT code, type, titre, annee,
                   nb_exemplaires, exemplaires_disponibles,
                   auteur, isbn, filiere, numero
            FROM document
            WHERE code = ?
            """;

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, code);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(versDocument(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche du document : " + code, e
            );
        }
    }

    @Override
    public List<Document> trouverTous() {

        String sql = """
            SELECT code, type, titre, annee,
                   nb_exemplaires, exemplaires_disponibles,
                   auteur, isbn, filiere, numero
            FROM document
            ORDER BY titre ASC
            """;

        List<Document> documents = new ArrayList<>();

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                documents.add(versDocument(rs));
            }

            return documents;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des documents.", e
            );
        }
    }

    @Override
    public boolean modifier(Document entite) {

        String sql = """
            UPDATE document
            SET titre = ?,
                annee = ?,
                nb_exemplaires = ?,
                exemplaires_disponibles = ?,
                auteur = ?,
                isbn = ?,
                filiere = ?,
                numero = ?
            WHERE code = ?
            """;

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, entite.getTitre());
            stmt.setInt(2, entite.getAnnee());
            stmt.setInt(3, entite.getNbExemplaires());
            stmt.setInt(4, entite.getExemplairesDisponibles());

            if (entite instanceof Livre livre) {
                stmt.setString(5, livre.getAuteur());
                stmt.setString(6, livre.getIsbn());
                stmt.setNull(7, Types.VARCHAR);
                stmt.setNull(8, Types.INTEGER);

            } else if (entite instanceof Memoire memoire) {
                stmt.setString(5, memoire.getAuteur());
                stmt.setNull(6, Types.VARCHAR);
                stmt.setString(7, memoire.getFiliere());
                stmt.setNull(8, Types.INTEGER);

            } else if (entite instanceof Revue revue) {
                stmt.setNull(5, Types.VARCHAR);
                stmt.setNull(6, Types.VARCHAR);
                stmt.setNull(7, Types.VARCHAR);
                stmt.setInt(8, revue.getNumero());

            } else {
                throw new DaoException("Type de document non reconnu.");
            }

            stmt.setString(9, entite.getCode());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la modification du document.", e
            );
        }
    }

    @Override
    public boolean supprimer(String code) {

        String sql = "DELETE FROM document WHERE code = ?";

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, code);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la suppression du document : " + code, e
            );
        }
    }

}