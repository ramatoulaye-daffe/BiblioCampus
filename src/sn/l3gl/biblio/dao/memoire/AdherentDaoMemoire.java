
package sn.l3gl.biblio.dao.memoire;

import sn.l3gl.biblio.dao.AdherentDao;
import sn.l3gl.biblio.modele.Adherent;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;

import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Enseignant;

public class AdherentDaoMemoire implements AdherentDao {

    // TreeMap conserve les adhérents dans l'ordre des matricules
    private final Map<String, Adherent> adherents = new TreeMap<>();

    public AdherentDaoMemoire() {

        ajouter(new Etudiant(
                "E001", "Diop", "Awa",
                "awa.diop@etu.campus.sn", "L3"
        ));

        ajouter(new Etudiant(
                "E002", "Ndiaye", "Moussa",
                "moussa.ndiaye@etu.campus.sn", "L3"
        ));

        ajouter(new Etudiant(
                "E003", "Fall", "Fatou",
                "fatou.fall@etu.campus.sn", "M1"
        ));

        ajouter(new Etudiant(
                "E004", "Sow", "Ibrahima",
                "ibrahima.sow@etu.campus.sn", "L2"
        ));

        ajouter(new Enseignant(
                "P001", "Sarr", "Mamadou",
                "mamadou.sarr@campus.sn", "Génie Logiciel"
        ));

        ajouter(new Enseignant(
                "P002", "Ba", "Aïssatou",
                "aissatou.ba@campus.sn", "Réseaux et Télécoms"
        ));
    }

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
