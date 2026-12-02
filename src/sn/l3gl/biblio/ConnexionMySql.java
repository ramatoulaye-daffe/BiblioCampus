
package sn.l3gl.biblio;

import sn.l3gl.biblio.exception.DaoException;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConnexionMySql {

    public static Properties depuisFichier() {

        Properties proprietes = new Properties();

        try (InputStream fichier =
                     ConnexionMySql.class.getClassLoader()
                             .getResourceAsStream("db.properties")) {

            if (fichier == null) {
                throw new DaoException(
                        "Fichier db.properties introuvable."
                );
            }

            proprietes.load(fichier);

        } catch (IOException e) {

            throw new DaoException(
                    "Impossible de lire le fichier de configuration.",
                    e
            );
        }

        return proprietes;
    }

}
