
package sn.l3gl.biblio.dao.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConnexionMySql implements FournisseurConnexion {

    private final String url;
    private final String utilisateur;
    private final String motDePasse;

    public ConnexionMySql(String url, String utilisateur, String motDePasse) {
        this.url = url;
        this.utilisateur = utilisateur;
        this.motDePasse = motDePasse;
    }

    @Override
    public Connection getConnexion() throws SQLException {
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    public static ConnexionMySql depuisFichier() {
        Properties config = sn.l3gl.biblio.ConnexionMySql.depuisFichier();

        return new ConnexionMySql(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password")
        );
    }

}
