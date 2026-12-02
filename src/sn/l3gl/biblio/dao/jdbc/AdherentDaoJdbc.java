
package sn.l3gl.biblio.dao.jdbc;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.modele.Adherent;

import java.sql.Connection;

import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Enseignant;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.l3gl.biblio.exception.DaoException;
import java.sql.PreparedStatement;
import java.sql.Types;

public class AdherentDaoJdbc implements AdherentDao {

    private final FournisseurConnexion fournisseur;

    public AdherentDaoJdbc(FournisseurConnexion fournisseur) {
        this.fournisseur = fournisseur;
    }

    private Adherent versAdherent(ResultSet rs) throws SQLException {

        String type = rs.getString("type");

        if ("ETUDIANT".equalsIgnoreCase(type)) {
            return new Etudiant(
                    rs.getString("matricule"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("email"),
                    rs.getString("niveau")
            );
        }

        if ("ENSEIGNANT".equalsIgnoreCase(type)) {
            return new Enseignant(
                    rs.getString("matricule"),
                    rs.getString("nom"),
                    rs.getString("prenom"),
                    rs.getString("email"),
                    rs.getString("departement")
            );
        }

        throw new SQLException("Type d'adhérent inconnu : " + type);
    }


    @Override
    public void ajouter(Adherent entite) {

        String sql = """
            INSERT INTO adherent
            (matricule, type, nom, prenom, email, niveau, departement)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, entite.getMatricule());
            stmt.setString(3, entite.getNom());
            stmt.setString(4, entite.getPrenom());
            stmt.setString(5, entite.getEmail());

            if (entite instanceof Etudiant etudiant) {
                stmt.setString(2, "ETUDIANT");
                stmt.setString(6, etudiant.getNiveau());
                stmt.setNull(7, Types.VARCHAR);

            } else if (entite instanceof Enseignant enseignant) {
                stmt.setString(2, "ENSEIGNANT");
                stmt.setNull(6, Types.VARCHAR);
                stmt.setString(7, enseignant.getDepartement());

            } else {
                throw new DaoException("Type d'adhérent non reconnu.");
            }

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new DaoException("Erreur lors de l'ajout de l'adhérent.", e);
        }
    }



    @Override
    public Optional<Adherent> trouverParId(String matricule) {

        String sql = """
            SELECT matricule, type, nom, prenom, email, niveau, departement
            FROM adherent
            WHERE matricule = ?
            """;

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, matricule);

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {
                    return Optional.of(versAdherent(rs));
                }

                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la recherche de l'adhérent : " + matricule, e
            );
        }
    }

    @Override
    public List<Adherent> trouverTous() {

        String sql = """
            SELECT matricule, type, nom, prenom, email, niveau, departement
            FROM adherent
            ORDER BY nom ASC, prenom ASC
            """;

        List<Adherent> adherents = new java.util.ArrayList<>();

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                adherents.add(versAdherent(rs));
            }

            return adherents;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la récupération des adhérents.", e
            );
        }
    }

    @Override
    public boolean modifier(Adherent entite) {
        String sql = """
            UPDATE adherent
            SET nom = ?, prenom = ?, email = ?
            WHERE matricule = ?
            """;

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, entite.getNom());
            stmt.setString(2, entite.getPrenom());
            stmt.setString(3, entite.getEmail());
            stmt.setString(4, entite.getMatricule());

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la modification de l'adhérent.", e
            );
        }
    }

    @Override
    public boolean supprimer(String matricule) {
        String sql = "DELETE FROM adherent WHERE matricule = ?";

        try (Connection connexion = fournisseur.getConnexion();
             PreparedStatement stmt = connexion.prepareStatement(sql)) {

            stmt.setString(1, matricule);

            return stmt.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DaoException(
                    "Erreur lors de la suppression de l'adhérent.", e
            );
        }
    }

}
