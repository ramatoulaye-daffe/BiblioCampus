
package sn.l3gl.biblio.service;

import sn.l3gl.biblio.dao.EmpruntDao;
import sn.l3gl.biblio.modele.Emprunt;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatistiquesService {

    private final EmpruntDao empruntDao;

    public StatistiquesService(EmpruntDao empruntDao) {
        this.empruntDao = empruntDao;
    }


    public List<Map.Entry<String, Long>> topDocuments() {

        return empruntDao.trouverTous().stream()
                .collect(Collectors.groupingBy(
                        emprunt -> emprunt.getDocument().getTitre(),
                        Collectors.counting()
                ))
                .entrySet()
                .stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(3)
                .toList();
    }

    public Map<String, Long> empruntsParTypeAdherent() {

        return empruntDao.trouverTous().stream()
                .collect(Collectors.groupingBy(
                        emprunt -> emprunt.getAdherent().getType(),
                        Collectors.counting()
                ));
    }

    public long nombreAdherentsEnRetard(java.time.LocalDate date) {

        return empruntDao.trouverEnCours().stream()
                .filter(emprunt -> emprunt.estEnRetard(date))
                .map(emprunt -> emprunt.getAdherent().getMatricule())
                .distinct()
                .count();
    }


    public double tauxRetourALHeure() {

        List<Emprunt> retours = empruntDao.trouverTous().stream()
                .filter(emprunt -> emprunt.getDateRetourEffective() != null)
                .toList();

        if (retours.isEmpty()) {
            return 0.0;
        }

        long retoursALHeure = retours.stream()
                .filter(emprunt ->
                        !emprunt.getDateRetourEffective()
                                .isAfter(emprunt.getDateRetourPrevue()))
                .count();

        return retoursALHeure * 100.0 / retours.size();
    }

}
