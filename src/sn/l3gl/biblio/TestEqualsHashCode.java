
package sn.l3gl.biblio;

import sn.l3gl.biblio.modele.Document;
import sn.l3gl.biblio.modele.Livre;

import java.util.HashSet;
import java.util.Set;

public class TestEqualsHashCode {

    public static void main(String[] args) {

        Set<Document> ensemble = new HashSet<>();

        ensemble.add(new Livre(
                "L001", "Clean Code", 2008, 3,
                "Robert C. Martin", "9780132350884"
        ));

        ensemble.add(new Livre(
                "L001", "Clean Code", 2008, 3,
                "Robert C. Martin", "9780132350884"
        ));

        System.out.println(ensemble.size());

        System.out.println(ensemble.contains(
                new Livre(
                        "L001", "Clean Code", 2008, 3,
                        "Robert C. Martin", "9780132350884"
                )
        ));
    }
}
