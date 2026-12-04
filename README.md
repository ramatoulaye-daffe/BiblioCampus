# BiblioCampus

## Présentation

BiblioCampus est une application Java de gestion de bibliothèque universitaire. Elle permet de gérer les adhérents, les documents et les emprunts tout en appliquant des règles de gestion et des principes de conception orientée objet.

## Fonctionnalités

- Gestion des adhérents et des documents.
- Gestion des emprunts et des retours.
- Vérification des règles d'emprunt.
- Calcul et plafonnement des pénalités de retard.
- Gestion des documents disponibles et indisponibles.
- Consultation des emprunts en retard.
- Statistiques sur les emprunts.
- Persistance avec MySQL ou utilisation de DAO en mémoire.

## Technologies utilisées

- Java — OpenJDK 27
- JDBC
- MySQL
- MySQL Connector/J 8.0.31
- JUnit 5
- IntelliJ IDEA 2025.3.2

## Architecture du projet

- `src/` : code source de l'application.
- `test/` : tests unitaires JUnit 5.
- `lib/` : bibliothèques externes.
- `sql/` : scripts SQL.
- `README.md` : documentation du projet.
- `REPONSES.md` : réponses aux questions de réflexion du TP.

## Exécution

L'application propose deux modes de fonctionnement.

### Mode mémoire

Pour exécuter le scénario avec les DAO en mémoire, utiliser les arguments suivants dans IntelliJ IDEA :

```text
--memoire --date=2026-11-27
```

### Mode MySQL

Pour exécuter le scénario avec les DAO JDBC, utiliser :

```text
--date=2026-11-27
```

Ce mode utilise MySQL pour enregistrer les emprunts et les retours. Le scénario a été exécuté avec succès et la persistance des données a été vérifiée dans phpMyAdmin.

La date d'exécution peut être fixée grâce à l'argument `--date` afin d'obtenir des résultats reproductibles.

## Tests

Les tests unitaires sont réalisés avec JUnit 5 depuis IntelliJ IDEA.

La classe `EmpruntServiceTest` contient actuellement cinq tests unitaires qui valident notamment :

- Le refus d'un emprunt en cas de retard.
- Le calcul des pénalités lors d'un retour.
- Le plafonnement des pénalités.
- L'autorisation d'un emprunt lorsque les conditions sont respectées.
- Le refus d'un document indisponible.

Les cinq tests sont exécutés avec succès.

## Configuration

La connexion à MySQL est configurée dans un fichier `db.properties`, placé dans le dossier `src/`.

Un fichier `db.properties.exemple` présente les paramètres attendus :

```properties
db.url=jdbc:mysql://localhost:3306/biblio_campus_test
db.user=root
db.password=VOTRE_MOT_DE_PASSE
```

Il faut créer son propre fichier `db.properties` à partir de cet exemple et renseigner les informations de connexion locales.

Le fichier `db.properties` est ignoré par Git et ne doit pas être envoyé sur GitHub afin de protéger les informations de connexion.

Le script SQL fourni crée et utilise une base de test distincte, `biblio_campus_test`, sans supprimer la base originale `biblio_campus`.

## Auteur

Projet réalisé dans le cadre de la Licence 3 Génie Logiciel.