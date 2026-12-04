
# Partie 2 — Exceptions

## Exercice 2.3 — Propagation des exceptions

### Cas 1 : a(5)

```text
finally de b
résultat = 2
fin de a(5)
```

### Cas 2 : a(-1)

```text
finally de b
a capture : x négatif
fin de a(-1)
```

### Cas 3 : a(0)

```text
finally de b
```

Une ArithmeticException est ensuite déclenchée et remonte jusqu'au programme principal.

`fin de a(0)` et `fin du main` ne sont pas affichés.

# BiblioCampus — Réponses aux questions de réflexion

## Partie 1 – Programmation orientée objet

### Q1. Pourquoi `Document` est-elle abstraite ? Qu'apporterait (ou que coûterait) une classe concrète ?

La classe `Document` est abstraite parce qu'elle représente un concept général de document et regroupe les attributs et comportements communs aux livres, mémoires et revues.

Elle contient des méthodes abstraites comme `getType()` et `getDescription()`, que chaque sous-classe doit implémenter selon sa nature.

Une classe concrète permettrait de créer directement des objets `Document`, mais cela pourrait conduire à créer des documents génériques dont les caractéristiques seraient incomplètes ou ambiguës.

Le caractère abstrait garantit donc que chaque document créé appartient à une catégorie précise.

### Q2. Pourquoi `Empruntable` est-elle une interface et non une classe abstraite placée entre `Document` et `Livre` ? Pensez à `AvecAuteur` et à l'héritage simple.

`Empruntable` représente une capacité et non une catégorie de documents. Elle définit un contrat que les classes capables d'être empruntées doivent respecter.

L'interface permet à `Livre` et `Memoire` d'être empruntables tout en héritant directement de `Document`.

Une classe Java ne peut hériter que d'une seule classe, mais elle peut implémenter plusieurs interfaces. Ainsi, les classes peuvent également implémenter `AvecAuteur` sans créer une hiérarchie d'héritage inutile.

De plus, `Revue` n'implémente pas `Empruntable`, car elle est uniquement consultable sur place.

### Q3. Les méthodes `setTitre` et `setAnnee` sont déclarées `final`. Quel danger y aurait-il à appeler une méthode redéfinissable depuis un constructeur ?

Appeler une méthode redéfinissable depuis un constructeur peut être dangereux, car Java peut exécuter la version redéfinie dans une sous-classe alors que celle-ci n'a pas encore terminé son initialisation.

La méthode pourrait alors accéder à des attributs qui ne sont pas encore initialisés, provoquant un comportement imprévisible ou une erreur.

Déclarer ces méthodes `final` empêche leur redéfinition et garantit que les règles de validation définies dans `Document` sont toujours appliquées.

### Q4. Pourquoi est-il important que `compareTo` soit cohérent avec `equals` ? Que se passerait-il dans un `TreeSet` si deux livres différents avaient le même titre et que l'on triait par titre seul ?

Il est important que `compareTo` soit cohérent avec `equals` afin que l'ordre naturel des objets respecte leur identité logique.

Dans notre projet, deux documents sont considérés égaux lorsque leurs codes sont identiques. `compareTo` doit donc également utiliser le code.

Si un `TreeSet` utilise uniquement le titre pour comparer deux livres différents ayant le même titre, la comparaison renverra zéro. Le `TreeSet` considérera alors les deux livres comme identiques et n'en conservera qu'un seul.

Cela entraînerait une perte de données. C'est pourquoi le code constitue un meilleur critère de comparaison dans notre projet.

## Partie 2 – Exceptions

### Q5. Justifiez le choix : `EmpruntImpossibleException` est checked, `DaoException` est unchecked.

`EmpruntImpossibleException` est une exception checked parce qu'elle représente une situation métier prévisible : un emprunt peut être refusé à cause d'un retard, d'un quota atteint ou d'un document indisponible.

L'application doit obliger le code appelant à prendre en compte cette situation.

En revanche, `DaoException` est unchecked parce qu'elle représente un problème technique d'accès aux données, par exemple une panne de connexion ou une erreur SQL. L'appelant ne peut généralement pas résoudre directement ce problème.

Ce choix permet de distinguer les erreurs métier des défaillances techniques.

### Q6. Que se passe-t-il à la compilation si l'on écrit un `catch (BiblioException e)` avant un `catch (EmpruntImpossibleException e)` dans le même `try` ? Pourquoi ?

Le compilateur signale une erreur, car `EmpruntImpossibleException` hérite de `BiblioException`.

Le premier bloc `catch` capture déjà toutes les exceptions de type `BiblioException`, y compris ses sous-classes. Le second bloc devient donc inaccessible.

Il faut placer les exceptions les plus spécifiques avant les exceptions les plus générales.

### Q7. Pourquoi le bloc `catch (Exception e) { e.printStackTrace(); }`, très répandu, est-il une mauvaise pratique dans une application ?

Ce bloc capture toutes les exceptions sans distinguer leur nature.

Il peut masquer les erreurs, rendre le diagnostic difficile et empêcher l'application de réagir correctement selon le type de problème rencontré.

Il est préférable de capturer les exceptions appropriées, de fournir un message compréhensible et de conserver la cause technique lorsqu'une exception est encapsulée.

Dans BiblioCampus, les exceptions métier et les exceptions DAO sont distinguées afin de faciliter leur traitement.

### Q8. Dans un `try-with-resources`, dans quel ordre les ressources sont-elles fermées ? Que devient une exception levée par `close()` alors qu'une autre exception est déjà en cours de propagation ?

Les ressources sont fermées dans l'ordre inverse de leur déclaration.

Ainsi, pour :

- `Connection`
- `PreparedStatement`
- `ResultSet`

l'ordre de fermeture est :

1. `ResultSet`
2. `PreparedStatement`
3. `Connection`

Si une exception principale est déjà en cours de propagation et qu'une autre exception survient pendant la fermeture d'une ressource, cette dernière est ajoutée comme exception supprimée (*suppressed exception*).

L'exception principale continue d'être propagée. Cela permet de ne pas perdre l'erreur initiale.

## Partie 3 – Collections et streams

### Q9. Expliquez les trois résultats de l'exercice 3.1 à partir du fonctionnement interne d'une table de hachage.

Les résultats s'expliquent par le contrat entre `equals()` et `hashCode()`.

- **Sans redéfinir les deux méthodes :** Java utilise les comportements hérités de `Object`. Deux objets distincts sont généralement considérés comme différents, même s'ils possèdent les mêmes données.
- **Avec `equals()` uniquement :** deux objets peuvent être considérés comme égaux, mais leurs codes de hachage peuvent être différents. Cela viole le contrat de Java et peut empêcher un `HashSet` de détecter correctement les doublons.
- **Avec `equals()` et `hashCode()` :** les deux méthodes utilisent le même critère d'identité. Deux documents possédant le même code sont considérés comme identiques et le `HashSet` ne conserve qu'un seul exemplaire.

Dans notre projet, l'identité d'un document repose uniquement sur son code.

### Q10. Pourquoi `tous()` renvoie-t-elle `List.copyOf(...)` ? Quelle différence avec `Collections.unmodifiableList(...)` ?

`List.copyOf()` permet de renvoyer une copie non modifiable de la collection.

Cela protège la structure interne du catalogue contre les modifications extérieures.

La différence est que `Collections.unmodifiableList()` crée une vue non modifiable de la liste d'origine : si la liste d'origine change, la vue reflète ces changements.

En revanche, `List.copyOf()` crée une copie indépendante de la structure de la liste. Les modifications ultérieures de la collection d'origine ne sont pas reflétées dans cette copie.

Les deux empêchent les modifications via la liste retournée, mais `List.copyOf()` garantit une copie non modifiable.

### Q11. Pourquoi une `LinkedHashMap` pour le stockage interne ? Dans quel cas choisiriez-vous plutôt `HashMap` ou `TreeMap` ?

`LinkedHashMap` conserve l'ordre d'insertion des éléments. Elle permet donc de parcourir le catalogue dans un ordre prévisible.

`HashMap` serait préférable si l'ordre de parcours n'avait aucune importance et que l'on recherchait une structure simple pour accéder rapidement aux éléments par clé.

`TreeMap` serait préférable si l'on souhaitait conserver les clés automatiquement triées selon leur ordre naturel ou un comparateur.

Le choix dépend donc du besoin : ordre d'insertion, absence d'ordre garanti ou ordre trié.

### Q12. Pourquoi ne faut-il jamais modifier un attribut utilisé par `hashCode` d'un objet déjà rangé dans un `HashSet` ? Comment notre conception empêche-t-elle ce problème ?

Un `HashSet` utilise le code de hachage d'un objet pour déterminer son emplacement interne.

Si un attribut utilisé dans `hashCode()` est modifié après l'insertion, l'objet peut se retrouver dans un emplacement différent de celui où il avait été enregistré.

Le `HashSet` risque alors de ne plus retrouver correctement cet objet lors d'une recherche ou d'une suppression.

Dans BiblioCampus, l'identité d'un document repose sur son code, déclaré `final` et sans setter. Cela empêche sa modification après la création de l'objet.

## Partie 4 – JDBC et pattern DAO

### Q13. Quelle requête serait réellement exécutée si l'on concaténait `x' OR '1'='1` dans la requête de l'encadré « Injection SQL » ? Expliquez pourquoi un `PreparedStatement` rend cette attaque impossible.

Si la valeur est concaténée directement dans une requête SQL, la partie `OR '1'='1` peut être interprétée comme une condition SQL toujours vraie.

Par exemple, pour une requête de recherche par code :

```sql
SELECT * FROM document WHERE code = 'x' OR '1'='1';
```

La condition devient vraie pour toutes les lignes de la table.

Avec `PreparedStatement`, les valeurs sont transmises séparément de la structure SQL grâce aux paramètres `?`.

La valeur fournie est donc traitée comme une simple donnée et non comme une partie du code SQL. Cela empêche cette forme d'injection SQL.

### Q14. Le service vérifiera déjà qu'un exemplaire est disponible avant d'appeler `enregistrerEmprunt`. Pourquoi garder la condition `AND exemplaires_disponibles > 0` dans l'UPDATE ?

Il est important de conserver cette condition pour garantir la sécurité des données, même si le service effectue déjà une vérification.

Entre la vérification du service et l'exécution de la requête, un autre utilisateur pourrait emprunter le dernier exemplaire disponible.

La condition SQL constitue donc une seconde protection au niveau de la base de données.

Elle évite également de rendre le stock négatif et permet de vérifier si la mise à jour a réellement modifié une ligne.

### Q15. Décrivez l'état de la base si le second UPDATE échoue alors que l'on est resté en mode auto-commit. Quelle règle de gestion est violée ?

En mode auto-commit, chaque requête SQL est validée indépendamment.

Si l'insertion de l'emprunt réussit mais que la mise à jour du stock échoue, l'emprunt reste enregistré alors que le nombre d'exemplaires disponibles n'a pas été diminué.

La base de données se retrouve dans un état incohérent.

La règle RG9 est alors violée : l'enregistrement d'un emprunt et la diminution du stock doivent réussir ensemble ou être annulés ensemble.

L'utilisation d'une transaction avec `setAutoCommit(false)`, `commit()` et `rollback()` permet de garantir cette atomicité.

### Q16. Donnez deux avantages et deux inconvénients de la stratégie « une table par hiérarchie » par rapport à « une table par classe concrète ».

**Avantages :**

1. La structure est plus simple, car tous les objets d'une même hiérarchie sont stockés dans une seule table.
2. Les recherches portant sur toute la hiérarchie sont plus faciles et ne nécessitent pas de combiner plusieurs tables avec des jointures.

**Inconvénients :**

1. La table contient plusieurs colonnes qui peuvent être `NULL` selon le type de l'objet.
2. La structure peut devenir moins lisible et plus difficile à maintenir lorsque les sous-classes possèdent beaucoup d'attributs spécifiques.

Cette stratégie est adaptée à BiblioCampus, car les classes d'une même hiérarchie partagent de nombreux attributs.


### **Q17. Au lieu d'une jointure, on aurait pu appeler&#x20;**`adherentDao.trouverParId(…)`**&#x20;et&#x20;**`documentDao.trouverParId(…)`**&#x20;pour chaque ligne d'emprunt. Combien de requêtes cela ferait-il pour 500 emprunts ? Comment s'appelle ce problème ?**

Pour 500 emprunts, on aurait besoin de :

- 1 requête pour récupérer les 500 emprunts ;
- 500 requêtes pour retrouver les adhérents ;
- 500 requêtes pour retrouver les documents.

Soit un total de **1 001 requêtes SQL**.

Ce problème s'appelle le **problème N+1**. Il se produit lorsqu'une première requête récupère une liste d'éléments, puis qu'une ou plusieurs requêtes supplémentaires sont exécutées pour chaque élément de cette liste.

L'utilisation d'une jointure SQL permet de récupérer les emprunts, les adhérents et les documents en une seule requête, ce qui réduit considérablement le nombre d'accès à la base de données et améliore les performances.


## Partie 5 – Principes SOLID

### Q18. Dans notre conception, la transaction est ouverte dans le DAO. Pourquoi serait-il préférable, dans une application plus grande, qu'elle soit pilotée par la couche service ? Donnez un exemple de cas d'utilisation qui toucherait plusieurs DAO.

Dans notre conception, le DAO gère les opérations SQL et leurs transactions.

Dans une application plus grande, il serait préférable que la couche service pilote la transaction, car elle connaît l'ensemble des opérations métier à réaliser.

Par exemple, lors d'un emprunt, le service doit enregistrer l'emprunt dans `EmpruntDao` et diminuer le stock dans `DocumentDao`.

La transaction doit englober les deux opérations. Si l'une échoue, toutes les modifications doivent être annulées.

Cela permet de garantir la cohérence des données et de centraliser la gestion des transactions au niveau métier.

### Q19. Pourquoi injecter `java.time.Clock` plutôt que d'appeler `LocalDate.now()` ?

Injecter `Clock` permet de contrôler la date utilisée par l'application.

Si une méthode appelle directement `LocalDate.now()`, son résultat dépend de la date réelle du système. Les tests peuvent alors produire des résultats différents selon le jour où ils sont exécutés.

Avec `Clock`, on peut utiliser une horloge fixe grâce à `Clock.fixed()`.

Dans BiblioCampus, cela permet de tester les retards, les retours et les pénalités avec une date de référence constante.

### Q20. L'ordre des règles dans `Regles.standard()` a-t-il une importance ? Illustrez avec Moussa Ndiaye (E002) qui demande Refactoring.

Oui, l'ordre des règles est important, car le service applique les règles successivement et s'arrête dès qu'une règle refuse l'emprunt.

Moussa Ndiaye (E002) possède déjà un emprunt en retard et demande le livre Refactoring (L005), qui est indisponible.

Si la règle de retard est exécutée en premier, l'emprunt est refusé avec le motif `RETARD_NON_REGLE`.

Si la règle de disponibilité est exécutée en premier, le refus sera associé au motif `INDISPONIBLE`.

L'ordre détermine donc le premier motif de refus communiqué à l'utilisateur. Il doit être choisi de manière cohérente avec les priorités métier.

### Q21. En quoi `PenalitePlafonnee` illustre-t-elle à la fois l'OCP et le patron Décorateur ?

`PenalitePlafonnee` illustre le principe OCP (*Open/Closed Principle*) parce qu'elle permet d'ajouter une limite maximale à une politique de pénalité sans modifier la classe de calcul de base.

Elle illustre également le patron Décorateur parce qu'elle enveloppe une autre politique de pénalité et enrichit son comportement en appliquant un plafond.

Ainsi, on peut ajouter ou modifier le comportement de calcul sans modifier la logique initiale.

### Q22. `Main` contient des `new DocumentDaoJdbc(…)`. Est-ce une violation du DIP ? Justifiez.

Non, ce n'est pas nécessairement une violation du principe d'inversion des dépendances (DIP).

`Main` joue le rôle de racine de composition (*Composition Root*). Son rôle est de créer les objets concrets et de les assembler.

La couche service, en revanche, dépend des interfaces DAO (`DocumentDao`, `AdherentDao`, `EmpruntDao`) et non directement des implémentations JDBC.

Cela permet de remplacer les DAO JDBC par les DAO en mémoire sans modifier la logique métier.

## Partie 6 – Intégration et tests

### Q23. Les tests sur les DAO en mémoire passent. Cela prouve-t-il que l'application fonctionne avec MySQL ? Que faudrait-il tester en plus, et comment ?

Non. Les tests sur les DAO en mémoire vérifient principalement le fonctionnement de la logique métier et des implémentations en mémoire. Ils ne prouvent pas que les DAO JDBC fonctionnent correctement avec MySQL.

Il faut réaliser des tests d'intégration avec une véritable base MySQL de test.

Ces tests doivent notamment vérifier :

- La connexion à la base de données.
- Les opérations CRUD.
- La lecture et l'enregistrement des données.
- La gestion des valeurs `NULL`.
- Les transactions et le rollback.
- La cohérence entre les données en mémoire et celles stockées dans MySQL.

Il est également nécessaire d'exécuter le scénario de référence dans les deux modes et de comparer les résultats obtenus.

Dans notre projet, les cinq tests JUnit réalisés valident les règles métier avec les DAO en mémoire. Des tests d'intégration JDBC restent nécessaires pour confirmer le bon fonctionnement avec MySQL.
