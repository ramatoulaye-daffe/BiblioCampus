package sn.l3gl.biblio;

import sn.l3gl.biblio.modele.Adherent;
import sn.l3gl.biblio.modele.Etudiant;
import sn.l3gl.biblio.modele.Enseignant;

    public class Main {

        public static void main(String[] args) {

            Adherent etudiant = new Etudiant(
                    "E001", "Diop", "Awa",
                    "awa.diop@example.com", "L3"
            );

            Adherent enseignant = new Enseignant(
                    "P001", "Fall", "Mamadou",
                    "mamadou.fall@example.com", "Informatique"
            );

            System.out.println("=== ADHERENTS ===");

            System.out.println(etudiant.getNomComplet());
            System.out.println("Type : " + etudiant.getType());
            System.out.println("Quota : " + etudiant.getQuota());

            System.out.println();

            System.out.println(enseignant.getNomComplet());
            System.out.println("Type : " + enseignant.getType());
            System.out.println("Quota : " + enseignant.getQuota());
        }
    }

