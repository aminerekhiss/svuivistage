# Rapport : le rendu côté serveur (SSR)

## 1. Que signifie SSR dans ce projet ?

SSR signifie *Server-Side Rendering*, c’est-à-dire « rendu côté serveur ». Le navigateur demande une page à Spring Boot, le contrôleur prépare les données, puis Thymeleaf remplit un modèle HTML. Le serveur renvoie au navigateur la page HTML déjà construite.

Dans ce projet, les pages SSR principales sont :

- `/login`, affichée par le modèle `login.html` ;
- `/`, affichée par le modèle `stages.html`.

Il n’existe pas de dossier nommé `ssr` : cette partie est répartie entre les contrôleurs Spring MVC, les modèles Thymeleaf, les services, les données et la configuration.

## 2. Parcours d’une page

1. L’utilisateur ouvre une adresse, par exemple `/`.
2. Spring Security vérifie l’accès et l’identité de l’utilisateur.
3. `StageController.afficherStages` demande les informations nécessaires aux services.
4. Le contrôleur place ces informations dans un objet `Model`.
5. Thymeleaf utilise les données du modèle pour remplir `stages.html`.
6. Le navigateur reçoit et affiche le HTML. Les formulaires renvoient leurs données aux routes POST de Spring.

En cas de formulaire invalide, le contrôleur recharge les données de la page et renvoie le modèle avec les erreurs. En cas de succès, il redirige vers `/` afin de réafficher la page à jour.

## 3. Fichiers principaux des pages SSR

### Contrôleurs et sécurité

#### `StageController.java`

Contrôleur principal de la page de suivi. Il reçoit les requêtes des formulaires et choisit le modèle à afficher ou la redirection à effectuer.

- `afficherStages(model, authentication)` — répond à `GET /`, prépare les données et affiche `stages.html`.
- `enregistrerStage(...)` — traite `POST /stages`, vérifie le formulaire `StageForm`, crée le stage ou réaffiche les erreurs.
- `supprimerStage(id)` — traite `POST /stages/{id}/supprimer`, supprime le stage.
- `enregistrerSuiviEnseignant(...)` — traite `POST /stages/{id}/validation`, enregistre les observations, recommandations et état de validation.
- `enregistrerAvancementEtudiant(...)` — traite `POST /etudiants/{id}/avancement`, met à jour l’avancement et le lien du livrable.
- `ajouterReunion(...)` — traite `POST /reunions`, valide puis ajoute une réunion.
- `supprimerReunion(id)` — traite `POST /reunions/{id}/supprimer`.
- `ajouterEtudiant(...)`, `ajouterEnseignant(...)` et `ajouterEntreprise(...)` — traitent les formulaires de référentiel et enregistrent les données valides.
- `chargerPage(model)` — surcharge utilitaire qui appelle l’autre méthode sans authentification fournie.
- `chargerPage(model, authentication)` — rassemble les données de la page : stages, personnes, entreprises, réunions, statistiques et objets de formulaire. Elle définit aussi `roleTeacher` et `roleStudent`.

La liste affichée est filtrée pour les rôles enseignant et étudiant avec des noms fixés dans le code (`Mme Trabelsi` et `Amine Ben Ali`). Les formulaires et sections affichés dépendent également du rôle.

#### `AuthController.java`

- `login()` — répond à `GET /login` et demande à Spring MVC d’afficher `login.html`. Le contrôle du mot de passe est assuré par Spring Security, pas par cette méthode.

#### `SecurityConfig.java`

Configure l’accès aux pages et aux actions.

- `securityFilterChain(http)` — définit les routes accessibles, les rôles autorisés sur les formulaires, la page de connexion, la redirection après connexion et la déconnexion. Il permet aussi l’accès aux ressources nécessaires comme `/style.css`.
- `userDetailsService()` — fournit les trois comptes de démonstration en mémoire, avec les rôles administrateur, enseignant et étudiant.

Les contrôles `sec:authorize` dans les pages masquent ou affichent des éléments, mais la protection réelle des requêtes est faite par Spring Security dans cette configuration.

### Modèles HTML

#### `src/main/resources/templates/stages.html`

Modèle Thymeleaf de la page principale. Il affiche les statistiques, les observations, les stages, les formulaires et les réunions. Les expressions `th:text`, `th:each`, `th:if`, `th:action` et `th:field` insèrent des données, construisent des formulaires ou contrôlent les éléments visibles.

Les attributs `sec:authorize` limitent l’affichage selon le rôle. Par exemple, les formulaires de gestion sont destinés à l’administrateur, tandis que le suivi est accessible à l’enseignant ou à l’étudiant selon l’action.

Le modèle attend notamment `stages`, `reunions`, `etudiants`, `enseignants`, `entreprises`, `nombreStages`, `avancementMoyen`, `etapesValidees` et les objets associés aux formulaires.

#### `src/main/resources/templates/login.html`

Modèle de connexion. Il contient le formulaire envoyé à `/login` avec les champs `username` et `password`. Il affiche également un message si l’authentification échoue (`param.error`) ou après une déconnexion (`param.logout`).

### Style et réglages

#### `src/main/resources/static/style.css`

Feuille de style partagée par les pages : mise en forme des cartes, tableaux, formulaires, boutons et erreurs. La règle `@media` adapte la présentation aux petits écrans. Ce fichier est statique : il n’est pas construit par Thymeleaf.

#### `src/main/resources/application.properties`

Réglages applicatifs utiles à l’affichage et aux données : base H2 en mémoire, création/mise à jour des tables par JPA, console H2 et cache Thymeleaf désactivé. La base en mémoire signifie que les données ne sont pas conservées après l’arrêt de l’application.

## 4. Fichiers de traitement et de données utilisés par SSR

Ces fichiers ne produisent pas eux-mêmes le HTML, mais ils fournissent ou enregistrent les informations affichées par la page. Certains sont aussi utilisés par l’API REST.

### Services

#### `StageService.java`

Applique les opérations métier sur les stages et réunions.

- Lecture : `trouverTous`, `trouverParId`, `trouverParEtudiant`, `trouverStageParEtudiant`, `trouverParEnseignant`, `trouverReunions`, `compterEtapesValidees`.
- Stages : `creer(StageForm)` construit un stage à partir du formulaire SSR ; `creer(StageDto)` et `modifier` sont aussi utilisés par l’API ; `declarerAvancement` met à jour l’avancement d’un étudiant ; `mettreAJourAvancement` est une variante par identifiant de stage ; `mettreAJourSuivi` enregistre les observations, recommandations et validation ; `supprimer` retire un stage et ses réunions.
- Réunions : `ajouterReunion(ReunionForm)` ajoute une réunion depuis la page SSR ; la surcharge `ajouterReunion(ReunionDto)` et `modifierReunion` servent également aux opérations API ; `supprimerReunion` retire une réunion.

#### `ReferentielService.java`

Gère les étudiants, enseignants et entreprises utilisés dans les listes et formulaires SSR.

- `trouverEtudiants`, `trouverEnseignants`, `trouverEntreprises` chargent les listes.
- `trouverEtudiant`, `trouverEnseignant`, `trouverEntreprise` recherchent une personne ou entreprise par identifiant.
- `enregistrerEtudiant`, `enregistrerEnseignant`, `enregistrerEntreprise` enregistrent les formulaires.
- `modifierEtudiant`, `modifierEnseignant`, `modifierEntreprise` mettent à jour ces données.
- `supprimerEtudiant`, `supprimerEnseignant`, `supprimerEntreprise` suppriment une donnée si elle n’est pas déjà utilisée par un stage.

### Formulaires

#### `StageForm.java`

Objet qui reçoit les valeurs du formulaire « Ajouter un stage » : identifiants de l’étudiant, de l’entreprise et de l’encadrant, sujet, avancement, observations, recommandations et lien du livrable. Les annotations de validation imposent les sélections et le sujet, et limitent l’avancement de 0 à 100. Les getters et setters permettent à Spring de lire et remplir les champs.

#### `ReunionForm.java`

Objet qui reçoit le formulaire de réunion : stage, date, compte rendu et recommandations. Il vérifie que le stage et la date sont renseignés, que le compte rendu n’est pas vide, et convertit la date et l’heure du formulaire HTML.

### Entités et accès aux données

#### `Stage.java`

Entité JPA représentant un stage et ses relations avec l’étudiant, l’entreprise et l’enseignant. Elle porte aussi le sujet, l’avancement, les observations, les recommandations, le lien du livrable et l’état de validation. Son constructeur, ses getters et ses setters permettent au service et au modèle Thymeleaf de créer et lire les données.

#### `Reunion.java`

Entité JPA représentant une réunion associée à un stage, avec sa date, son compte rendu et ses recommandations. Son constructeur et ses accesseurs sont utilisés par le service et la page.

#### `Etudiant.java`, `Enseignant.java`, `Entreprise.java`

Entités JPA des données de référence. Elles contiennent les champs affichés ou saisis dans les formulaires, ainsi que des validations (nom obligatoire, format d’e-mail pour les personnes). Leurs getters fournissent les valeurs aux modèles et leurs setters reçoivent les données enregistrées.

#### `StageRepository.java`

Accès JPA aux stages. `JpaRepository` fournit les opérations courantes (recherche, sauvegarde et suppression). Les méthodes déclarées ajoutent le comptage des étapes validées (`countByEtapeValideeTrue`), la recherche de stages par étudiant ou encadrant, et la vérification de relations avant suppression.

#### `ReunionRepository.java`

Accès JPA aux réunions. `JpaRepository` fournit les opérations courantes ; `findAllByStageId` retrouve les réunions associées à un stage, notamment lors de sa suppression.

#### `EtudiantRepository.java`, `EnseignantRepository.java`, `EntrepriseRepository.java`

Repositories JPA des trois référentiels. Ils héritent les opérations de recherche, sauvegarde et suppression de `JpaRepository`, sans méthode personnalisée.

#### `GestionStagesApplication.java`

Point d’entrée Spring Boot.

- `main(args)` démarre l’application.
- `ajouterExemple(...)` crée un exemple de stage, ses données associées et une réunion au démarrage si aucun stage n’existe. Cet exemple alimente la page pour faciliter la démonstration.

## 5. Vérification et périmètre

#### `src/test/java/com/exemple/gestionstages/stage/ApplicationWebTest.java`

Test d’intégration de l’application web. `afficheLaPageThymeleafEtLesStagesDeLApi` vérifie que la page Thymeleaf `/` et l’API répondent ; `sertLaPageJavaScript` vérifie une page de démonstration statique ; `refuseUnAvancementHorsLimitesDansLApi` vérifie le rejet d’un avancement invalide côté API.

Le fichier `src/main/resources/static/api-demo.html` est une page statique qui utilise JavaScript et `fetch` pour appeler l’API. Il ne fait pas partie du rendu SSR décrit ici. Les contrôleurs REST et les DTO concernent principalement l’API, même si les services et entités qu’ils utilisent sont partagés avec la page SSR.

## 6. Résumé simple

- **Le contrôleur** reçoit les demandes et prépare les données.
- **Le service** applique les règles et effectue les opérations.
- **Le repository et les entités** lisent et enregistrent les données.
- **Le modèle Thymeleaf** transforme les données en HTML.
- **Spring Security** protège les pages et les actions selon le rôle.
- **Le navigateur** affiche le HTML reçu et renvoie les formulaires au serveur.
