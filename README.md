<<<<<<< HEAD
# Suivi des stages

Une petite application Spring Boot pour garder les informations de base sur les stages.
Elle est volontairement simple pour pouvoir être comprise et modifiée par un débutant.

## Ce que l’application permet de faire

- Ajouter et gérer les étudiants, les enseignants et les entreprises.
- Créer un stage en choisissant l’étudiant, l’entreprise et l’enseignant.
- Déclarer l’avancement du stage et ajouter un lien vers un livrable.
- Ajouter les observations et recommandations de l’enseignant, puis valider une étape.
- Ajouter et supprimer des réunions de suivi.
- Consulter le nombre de stages, leur avancement moyen et les étapes validées.
- Voir les stages sur une page Thymeleaf (SSR).
- Voir les stages chargés par JavaScript depuis l’API REST (CSR).
- Supprimer un stage.

## Technologies

- Java 21 et Spring Boot
- Spring MVC et Thymeleaf pour la page web
- Spring Data JPA et H2 pour les données
- API REST pour la page JavaScript

## Lancer l’application

Il faut avoir Java 21 et Maven installés. Dans un terminal ouvert dans le dossier du projet, lancer :

```powershell
mvn spring-boot:run
```

Ouvrir ensuite <http://localhost:8080>.

La page REST de démonstration est disponible sur <http://localhost:8080/api-demo.html>.
L’API stages est disponible sur <http://localhost:8080/api/stages>. Les API de gestion
des étudiants, enseignants, entreprises et réunions utilisent `/api/etudiants`,
`/api/enseignants`, `/api/entreprises` et `/api/reunions`.

## Tester

```powershell
mvn test
```

## Lancer avec Docker

Si Docker Desktop est installé :

```powershell
docker compose up --build
```

Puis ouvrir <http://localhost:8081>.

## Organisation du code

- `stage/Stage.java` : les informations enregistrées pour un stage.
- `stage/Etudiant.java`, `stage/Enseignant.java` et `stage/Entreprise.java` : les acteurs et l’entreprise.
- `stage/Reunion.java` : une réunion et son lien vers un stage.
- `stage/*Repository.java` : la lecture et l’écriture dans la base.
- `stage/StageService.java` et `stage/ReferentielService.java` : les actions métier.
- `stage/StageController.java` : les pages HTML.
- `stage/*RestController.java` : les adresses de l’API REST.
- `stage/StageDto.java` : les données échangées pour les stages, séparées des entités JPA.

La base H2 est en mémoire : les données de démonstration sont recréées au redémarrage.
Cette version est un point de départ pédagogique, sans connexion utilisateur ni rôles.

## Rapport et diagrammes

Un brouillon de rapport en français et des diagrammes Mermaid sont dans [docs/rapport.md](docs/rapport.md).
Complétez-le avec les informations réelles de votre équipe, les résultats des tests et les
preuves GitHub. Le sujet demande un rapport final de 15 à 20 pages ainsi qu’une vidéo.
=======
# svuivistage
>>>>>>> ec6f15d55e16f9e927a9b95d2eb3035b2c2ee527
