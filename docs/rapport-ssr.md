# Rapport simple — Partie SSR du suivi des stages

## 1. Objectif du rapport

Ce rapport explique la partie **SSR** de l’application de suivi des stages et le rôle
des fichiers qui la font fonctionner.

**SSR** signifie *Server-Side Rendering* (rendu côté serveur). Le navigateur demande
une page au serveur Spring Boot. Le serveur récupère les informations, les insère dans
un modèle HTML Thymeleaf, puis renvoie une page complète au navigateur.

Dans ce projet, la page SSR principale est disponible à l’adresse `/`. Les formulaires
envoient leurs données au serveur, qui les vérifie, les enregistre et renvoie ensuite
l’utilisateur vers la page d’accueil.

## 2. Comment fonctionne une demande SSR ?

Exemple : l’utilisateur ouvre la page d’accueil.

1. Le navigateur envoie une demande `GET /`.
2. `StageController.afficherStages` reçoit la demande.
3. Le contrôleur demande au service les stages, les réunions, les personnes et les
   statistiques à afficher.
4. Les services utilisent les repositories pour lire ou écrire les données H2.
5. Le contrôleur place les données dans le modèle Spring MVC.
6. Thymeleaf remplace les expressions du fichier `stages.html` par les valeurs du modèle.
7. Le serveur renvoie le HTML final au navigateur.

Pour un formulaire, le navigateur envoie une demande `POST`. Après validation et
enregistrement, le serveur répond par une redirection vers `/`. Cette façon de faire
évite de renvoyer le même formulaire lors d’un rafraîchissement de la page.

```text
Navigateur
   | GET / ou POST d'un formulaire
   v
StageController (Spring MVC)
   | demande les données ou une action
   v
StageService / ReferentielService (règles applicatives)
   | lecture et écriture
   v
Repositories Spring Data JPA
   | accès à la base
   v
Base H2

Réponse : données -> contrôleur -> Thymeleaf -> HTML -> navigateur
```

## 3. Fichiers principaux de la partie SSR

Les chemins ci-dessous sont relatifs à la racine du projet.

### 3.1 Démarrage et configuration

#### `src/main/java/com/exemple/gestionstages/GestionStagesApplication.java`

**Rôle :** démarrer Spring Boot et préparer des données d’exemple au premier lancement.

- `main(String[] args)` lance l’application Spring Boot.
- `ajouterExemple(...)` crée un étudiant, un enseignant, une entreprise, un stage et une
  réunion si aucun stage n’existe déjà. Cette méthode permet d’avoir des données visibles
  dès l’ouverture de la page.

#### `src/main/resources/application.properties`

**Rôle :** régler l’application et sa base de données.

- Configure H2 en mémoire avec l’URL `jdbc:h2:mem:stagesdb`.
- Demande à JPA/Hibernate de mettre à jour le schéma (`ddl-auto=update`).
- Désactive Open Session in View (`open-in-view=false`).
- Active la console H2 à `/h2-console`.
- Désactive la mise en cache des templates Thymeleaf pendant le développement.

Comme H2 est en mémoire, les données sont perdues quand l’application s’arrête; les
données d’exemple sont recréées au lancement suivant.

### 3.2 Contrôleur des pages et formulaires

#### `src/main/java/com/exemple/gestionstages/stage/StageController.java`

**Rôle :** relier les demandes du navigateur aux services, préparer le modèle et choisir
la page à afficher. L’annotation `@Controller` indique qu’il s’agit d’un contrôleur de
pages HTML, contrairement aux contrôleurs REST qui renvoient du JSON.

- `StageController(stageService, referentielService)` reçoit les services nécessaires.
- `afficherStages(model)` répond à `GET /`, prépare toutes les données de la page et
  demande à Spring d’afficher le template `stages`.
- `enregistrerStage(stage, result, model)` traite `POST /stages`. Il vérifie le formulaire;
  en cas d’erreurs il réaffiche la page avec les messages, sinon il crée le stage puis
  redirige vers `/`.
- `supprimerStage(id)` traite `POST /stages/{id}/supprimer`, supprime le stage et
  redirige vers `/`.
- `enregistrerSuiviEnseignant(id, observations, recommandations, etapeValidee)` traite
  `POST /stages/{id}/validation` et enregistre les observations, les recommandations et
  l’état de validation de l’étape.
- `enregistrerAvancementEtudiant(id, avancement, lienLivrable)` traite
  `POST /etudiants/{id}/avancement` et enregistre l’avancement et le lien du livrable
  pour l’étudiant.
- `ajouterReunion(reunion, result, model)` traite `POST /reunions`. Il valide le
  formulaire; il réaffiche la page en cas d’erreurs ou ajoute la réunion puis redirige.
- `supprimerReunion(id)` traite `POST /reunions/{id}/supprimer`, supprime la réunion et
  redirige vers `/`.
- `ajouterEtudiant(etudiant, result, model)` traite `POST /etudiants`, vérifie et
  enregistre un étudiant.
- `ajouterEnseignant(enseignant, result, model)` traite `POST /enseignants`, vérifie et
  enregistre un enseignant.
- `ajouterEntreprise(entreprise, result, model)` traite `POST /entreprises`, vérifie et
  enregistre une entreprise.
- `chargerPage(model)` est une méthode privée utilisée pour remplir le modèle avec les
  stages, les listes de personnes et d’entreprises, les réunions et les statistiques.
  Elle prépare aussi les objets vides nécessaires aux formulaires, sans remplacer ceux
  qui sont déjà présents dans le modèle (par exemple après une erreur de validation).

`@ModelAttribute` associe les champs des formulaires aux objets Java, `@Valid` lance les
vérifications déclarées sur ces objets et `BindingResult` contient les erreurs de
validation.

### 3.3 Page HTML rendue par le serveur

#### `src/main/resources/templates/stages.html`

**Rôle :** définir le contenu de la page SSR. Thymeleaf reconnaît les attributs `th:*`
et les remplace côté serveur avant d’envoyer le HTML au navigateur.

La page contient :

- l’en-tête et le lien vers la page de démonstration REST/CSR;
- les statistiques : nombre de stages, avancement moyen et étapes validées;
- les formulaires d’ajout d’étudiants, d’enseignants et d’entreprises;
- les listes d’étudiants, d’enseignants et d’entreprises;
- le formulaire de création d’un stage, avec affichage des erreurs;
- le tableau des stages, des observations, recommandations et liens de livrable;
- les formulaires de mise à jour de l’avancement et du suivi de l’enseignant;
- l’action de suppression d’un stage;
- le formulaire de création et la liste des réunions, avec leur action de suppression.

Quelques attributs Thymeleaf importants :

- `th:text` affiche une valeur en échappant le texte;
- `th:each` répète un élément pour chaque valeur d’une liste;
- `th:if` et `th:unless` affichent un élément selon une condition;
- `th:field` relie un champ HTML à une propriété de l’objet formulaire;
- `th:action` construit l’adresse à laquelle le formulaire sera envoyé;
- `th:errors` affiche les erreurs de validation d’un champ.

La page ne contient pas de logique JavaScript pour charger ses stages : les informations
sont déjà présentes quand le serveur renvoie le HTML. C’est ce qui la distingue de la
page CSR.

### 3.4 Feuille de style

#### `src/main/resources/static/style.css`

**Rôle :** définir l’apparence de la page SSR : couleurs, cartes, tableaux, boutons,
formulaires, messages d’erreur et espacement. Cette feuille est servie comme ressource
statique et chargée par `stages.html`.

La règle `@media (max-width: 680px)` adapte l’en-tête, les formulaires et les blocs de
statistiques aux petits écrans. Ce fichier ne contient pas de méthode Java.

## 4. Fichiers partagés qui alimentent la page SSR

Ces fichiers ne construisent pas directement le HTML. Ils sont utilisés par le
contrôleur SSR pour valider les entrées, appliquer les actions et accéder aux données.
Ils sont aussi utilisés par l’API REST du projet.

### 4.1 Services

#### `src/main/java/com/exemple/gestionstages/stage/StageService.java`

**Rôle :** regrouper les opérations liées aux stages et aux réunions. Il vérifie certaines
règles, prépare les entités puis appelle les repositories.

- `trouverTous()` retourne les stages, du plus récent identifiant au plus ancien.
- `trouverParId(id)` cherche un stage par identifiant; si le stage n’existe pas, la
  méthode signale une erreur HTTP 404.
- `trouverParEtudiant(etudiantId)` cherche le stage d’un étudiant ou signale une erreur
  HTTP 404. La page utilise cette méthode lors de la déclaration d’avancement.
- `trouverStageParEtudiant(etudiantId)` effectue la même recherche mais retourne un
  `Optional`, pour permettre à l’appelant de gérer lui-même l’absence de résultat.
- `trouverParEnseignant(enseignantId)` retourne les stages encadrés par l’enseignant;
  elle sert aux fonctionnalités de recherche, notamment côté API.
- `creer(StageForm form)` crée un stage depuis le formulaire HTML. Les identifiants reçus
  sont transformés en objets étudiant, entreprise et enseignant avant l’enregistrement.
- `creer(StageDto dto)` crée un stage à partir d’un DTO; cette variante est utilisée par
  l’API REST.
- `modifier(id, dto)` recherche le stage, remplace ses informations et l’enregistre;
  elle est utilisée par l’API REST.
- `declarerAvancement(etudiantId, avancement, lienLivrable)` vérifie que l’avancement
  est compris entre 0 et 100, puis met à jour le stage de l’étudiant. Le contrôleur SSR
  l’utilise pour le formulaire de l’étudiant.
- `mettreAJourAvancement(stageId, avancement, lienLivrable)` met à jour l’avancement en
  ciblant directement le stage; cette variante est utilisée par l’API REST.
- `mettreAJourSuivi(id, observations, recommandations, etapeValidee)` met à jour les
  informations de suivi saisies par l’enseignant. Le contrôleur SSR l’utilise.
- `trouverReunions()` retourne les réunions triées par date décroissante.
- `ajouterReunion(ReunionForm form)` crée une réunion depuis le formulaire SSR et
  l’associe au stage choisi.
- `ajouterReunion(ReunionDto dto)` crée une réunion à partir d’un DTO pour l’API REST.
- `modifierReunion(id, dto)` met à jour une réunion existante; cette variante sert à
  l’API REST.
- `supprimerReunion(id)` vérifie que la réunion existe, puis la supprime.
- `compterEtapesValidees()` retourne le nombre de stages dont l’étape est validée; le
  contrôleur l’utilise pour la statistique affichée.
- `supprimer(id)` trouve le stage, supprime d’abord ses réunions, puis supprime le stage.

Les méthodes `creer`, `modifier`, `mettreAJourAvancement`, `ajouterReunion` et
`modifierReunion` qui prennent un DTO sont principalement liées à l’API REST; elles ne
sont pas appelées directement par les formulaires SSR.

#### `src/main/java/com/exemple/gestionstages/stage/ReferentielService.java`

**Rôle :** gérer les étudiants, les enseignants et les entreprises (les données de
référence utilisées pour composer un stage).

- `trouverEtudiants()`, `trouverEnseignants()` et `trouverEntreprises()` renvoient les
  listes nécessaires aux menus et aux listes de la page.
- `trouverEtudiant(id)`, `trouverEnseignant(id)` et `trouverEntreprise(id)` cherchent un
  élément par identifiant; une absence provoque une erreur HTTP 404.
- `enregistrerEtudiant(etudiant)`, `enregistrerEnseignant(enseignant)` et
  `enregistrerEntreprise(entreprise)` enregistrent les objets envoyés par les formulaires
  SSR.
- `modifierEtudiant(id, nouvellesDonnees)`, `modifierEnseignant(id, nouvellesDonnees)`
  et `modifierEntreprise(id, nouvellesDonnees)` modifient les informations existantes;
  ces méthodes sont surtout destinées à l’API REST.
- `supprimerEtudiant(id)`, `supprimerEnseignant(id)` et `supprimerEntreprise(id)`
  suppriment un élément seulement s’il n’est pas déjà lié à un stage. Sinon, elles
  signalent un conflit HTTP 409. Ces méthodes sont surtout destinées à l’API REST.

### 4.2 Objets de formulaire

#### `src/main/java/com/exemple/gestionstages/stage/StageForm.java`

**Rôle :** recevoir les champs du formulaire HTML de création d’un stage. Cet objet
transporte les identifiants sélectionnés (`etudiantId`, `entrepriseId`,
`encadrantId`) ainsi que le sujet, l’avancement, les observations, recommandations et
le lien du livrable.

- Les annotations de validation exigent un étudiant, une entreprise, un enseignant, un
  sujet et un avancement compris entre 0 et 100.
- Les méthodes `get...()` permettent de lire chaque champ; les méthodes `set...()`
  permettent à Spring d’y placer les valeurs envoyées par le formulaire.

Il s’agit d’un objet de transport de formulaire, pas d’une entité enregistrée en base.
Le service utilise ses identifiants pour retrouver les entités correspondantes.

#### `src/main/java/com/exemple/gestionstages/stage/ReunionForm.java`

**Rôle :** recevoir les valeurs du formulaire d’ajout de réunion : l’identifiant du
stage, la date et l’heure, le compte rendu et les recommandations.

- Les validations exigent un stage, une date et un compte rendu.
- `@DateTimeFormat` indique le format ISO de date et heure attendu dans le champ HTML.
- Les méthodes `get...()` et `set...()` permettent à Spring de lire et remplir les champs.

### 4.3 Entités et repositories

Les classes annotées `@Entity` décrivent les informations stockées en base. Leurs
constructeurs sans argument (protégés) sont utilisés par JPA. Les constructeurs avec
arguments facilitent la création depuis le code. Les getters lisent les propriétés et
les setters les modifient.

#### `src/main/java/com/exemple/gestionstages/stage/Stage.java`

**Rôle :** représenter un stage enregistré.

- `getId()` / `setId(...)` lisent ou définissent l’identifiant.
- `getEtudiant()` / `setEtudiant(...)`, `getEntreprise()` / `setEntreprise(...)` et
  `getEncadrant()` / `setEncadrant(...)` lisent ou changent les relations vers les
  personnes et l’entreprise.
- `getSujet()` / `setSujet(...)`, `getAvancement()` / `setAvancement(...)`,
  `getObservations()` / `setObservations(...)`, `getRecommandations()` /
  `setRecommandations(...)` et `getLienLivrable()` / `setLienLivrable(...)` lisent ou
  modifient les informations du stage.
- `isEtapeValidee()` / `setEtapeValidee(...)` lisent ou changent l’état de validation.
- Les contraintes interdisent un étudiant, une entreprise, un encadrant ou un sujet
  manquant, et limitent l’avancement à 0–100.

#### `Etudiant.java`, `Enseignant.java` et `Entreprise.java`

**Rôle :** représenter respectivement un étudiant, un enseignant et une entreprise.

- `Etudiant` et `Enseignant` contiennent un identifiant, un nom et un e-mail.
- `Entreprise` contient un identifiant, un nom et un domaine.
- Les constructeurs avec arguments initialisent le nom et les autres informations.
- Les getters et setters lisent ou modifient chaque propriété.
- Les contraintes imposent un nom non vide; l’e-mail est vérifié lorsqu’il est fourni.

#### `Reunion.java`

**Rôle :** représenter une réunion de suivi rattachée à un stage.

- `getId()` lit l’identifiant.
- `getStage()` / `setStage(...)`, `getDate()` / `setDate(...)`,
  `getCompteRendu()` / `setCompteRendu(...)` et `getRecommandations()` /
  `setRecommandations(...)` lisent ou modifient les données de réunion.
- La date et le compte rendu sont obligatoires.

#### Repositories

Les repositories sont les interfaces entre les services et la base de données. Ils
étendent `JpaRepository`, qui fournit déjà les opérations courantes (`save`, `findAll`,
`findById`, `deleteById`, `count`, etc.). Spring Data crée leur implémentation.

- `StageRepository.java` gère les stages. Ses méthodes personnalisées sont
  `countByEtapeValideeTrue()` (compte les étapes validées),
  `findFirstByEtudiantId(etudiantId)` (cherche un stage d’après l’étudiant),
  `findAllByEncadrantId(enseignantId)` (liste les stages d’un encadrant),
  `existsByEtudiantId(...)`, `existsByEncadrantId(...)` et
  `existsByEntrepriseId(...)` (vérifient si une relation existe avant une suppression).
- `EtudiantRepository.java` fournit les opérations JPA de base pour les étudiants.
- `EnseignantRepository.java` fournit les opérations JPA de base pour les enseignants.
- `EntrepriseRepository.java` fournit les opérations JPA de base pour les entreprises.
- `ReunionRepository.java` fournit les opérations JPA de base pour les réunions et
  `findAllByStageId(stageId)` liste les réunions associées à un stage.

## 5. Fichiers de tests liés au SSR

#### `src/test/java/com/exemple/gestionstages/stage/ApplicationWebTest.java`

**Rôle :** vérifier le fonctionnement web de l’application dans un vrai contexte Spring
de test.

- `afficheLaPageThymeleafEtLesStagesDeLApi()` vérifie que `/` renvoie une page contenant
  le titre et la section des réunions; le test contrôle également l’API des stages.
- `sertLaPageJavaScript()` vérifie la page `/api-demo.html`, qui est CSR et non SSR.
- `refuseUnAvancementHorsLimitesDansLApi()` vérifie une règle de validation de l’API.

Le premier test couvre directement le chargement de la page SSR. Les deux autres tests
couvrent la partie REST/CSR et ne testent pas le rendu SSR lui-même.

#### `src/test/java/com/exemple/gestionstages/stage/StageRepositoryTest.java`

**Rôle :** vérifier que JPA peut enregistrer un stage avec ses relations et le retrouver
dans la base de test. Ce test vérifie la persistance utilisée indirectement par la page.

- `enregistreEtRetrouveUnStage()` crée les personnes et l’entreprise, enregistre un
  stage puis vérifie son identifiant et le nom de l’étudiant associé.

#### `src/test/java/com/exemple/gestionstages/stage/StageDtoTest.java`

**Rôle :** vérifier la conversion d’une entité Stage en DTO. Ce test concerne surtout
l’API REST et la page CSR, et non le rendu Thymeleaf SSR.

- `convertitUnStageEnDtoSansExposerLEntiteJpa()` vérifie notamment l’identifiant, les
  noms des personnes et l’avancement dans le DTO.

## 6. Fichiers de projet utiles, mais non spécifiques au SSR

- `pom.xml` liste les dépendances et outils Maven : Spring Web/MVC, Thymeleaf, JPA,
  validation, H2 et tests. Il définit Java 21 et Spring Boot 3.4.5.
- `Dockerfile` décrit la construction de l’application dans une image Java.
- `compose.yaml` décrit le lancement du conteneur et le lien entre le port local `8081`
  et le port applicatif `8080`.
- `.gitignore` indique à Git les fichiers générés ou locaux à ne pas versionner.

Ces fichiers aident à construire, lancer ou tester l’ensemble de l’application, mais
ne réalisent pas le rendu SSR eux-mêmes.

## 7. Ce qui n’est pas SSR dans ce projet

La page `src/main/resources/static/api-demo.html` est une page **CSR** (*Client-Side
Rendering*) : son JavaScript appelle `/api/stages` avec `fetch` puis construit l’affichage
dans le navigateur. Les fichiers `StageRestController.java`,
`ReferentielRestController.java`, `ReunionRestController.java`, les DTO et
`ApiErreurHandler.java` concernent principalement l’API REST/JSON. Ils partagent des
services et des entités avec la page SSR, mais ne génèrent pas son HTML.

## 8. Résumé simple

| Besoin | Fichier ou groupe de fichiers |
|---|---|
| Démarrer l’application et préparer des exemples | `GestionStagesApplication.java` |
| Recevoir les demandes HTML et préparer les données | `StageController.java` |
| Afficher la page côté serveur | `templates/stages.html` |
| Présenter la page et l’adapter au téléphone | `static/style.css` |
| Appliquer les actions et règles métier | `StageService.java`, `ReferentielService.java` |
| Décrire et valider les champs des formulaires | `StageForm.java`, `ReunionForm.java`, entités |
| Lire et enregistrer les données | Repositories Spring Data JPA |
| Configurer la base et Thymeleaf | `application.properties` |
| Vérifier le chargement web | `ApplicationWebTest.java` |

En une phrase : **le contrôleur prépare les données, les services organisent les actions,
les repositories communiquent avec la base, puis Thymeleaf fabrique la page HTML reçue
par le navigateur.**

