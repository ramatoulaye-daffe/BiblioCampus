
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.modele.Adherent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

public class AdherentDaoMemoire implements AdherentDao {

    // TreeMap conserve les adhérents dans l'ordre des matricules
    private final Map<String, Adherent> adherents = new TreeMap<>();

    @Override
    public void ajouter(Adherent adherent) {
        adherents.put(adherent.getMatricule(), adherent);
    }

    @Override
    public Optional<Adherent> trouverParId(String matricule) {
        return Optional.ofNullable(adherents.get(matricule));
    }

    @Override
    public List<Adherent> trouverTous() {
        return new ArrayList<>(adherents.values());
    }

    @Override
    public boolean modifier(Adherent adherent) {
        String matricule = adherent.getMatricule();

        if (!adherents.containsKey(matricule)) {
            return false;
        }

        adherents.put(matricule, adherent);
        return true;
    }

    @Override
    public boolean supprimer(String matricule) {
        return adherents.remove(matricule) != null;
    }
}
