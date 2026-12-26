# Rapport du mini-projet — Suivi des stages

> **Brouillon à compléter par l’équipe avant le dépôt.** Ce document décrit le code
> présent dans le projet. Remplacez les champs entre crochets par vos informations
> réelles. N’inventez pas les Pull Requests, les conflits résolus, les résultats ou les
> noms des membres. Le rapport demandé doit faire 15 à 20 pages hors annexes.

## Page de garde

- Université : [nom de l’université]
- Matière : Architectures logicielles évoluées — Framework Spring
- Projet : Gestion des stages et du suivi des étudiants
- Membres :
  - Ahmed Chakchouk — métier/persistance
  - Jawhar Choura — SSR
  - Amine Rekhis — REST/CSR
- Enseignant : [nom]
- Année universitaire : 2026–2027

## 1. Introduction et cahier des charges

### Contexte

Un établissement universitaire doit suivre les stages de ses étudiants. Les
informations sont partagées entre l’étudiant, l’enseignant encadrant et
l’administration pédagogique. Cette application rassemble les informations du
stage, son avancement, les observations et les réunions de suivi.

### Objectif

Le projet met en pratique Spring Boot, Spring MVC, Thymeleaf, une API REST,
Spring Data JPA, une base H2 et Docker Compose. Il sépare le code en couches
simples afin de faciliter sa lecture et sa modification.

### Acteurs et fonctions réalisées

| Acteur | Fonctions dans cette version |
|---|---|
| Administrateur pédagogique | Ajouter des étudiants, des enseignants, des entreprises et des stages; consulter les statistiques. Les référentiels peuvent aussi être modifiés et supprimés par l’API REST. |
| Enseignant encadrant | Consulter les stages qui lui sont affectés, ajouter des observations et recommandations, valider une étape et gérer les réunions. |
| Étudiant stagiaire | Consulter les informations du stage, déclarer l’avancement et ajouter un lien de livrable. |

Cette version est une démonstration pédagogique. Elle ne contient pas encore
d’authentification ni de gestion des rôles : les actions ne sont donc pas
réservées à un acteur connecté.

### Exigences non fonctionnelles

- Le code utilise des noms et des messages en français.
- Les données saisies sont validées.
- L’interface s’adapte aux petits écrans.
- L’API renvoie des erreurs HTTP explicites pour les données invalides ou absentes.
- H2 est utilisée pour démarrer facilement le projet; ses données sont en mémoire.

## 2. Architecture logicielle

Le projet utilise une architecture en couches dans une application Spring Boot
unique. Elle reste volontairement simple : les contrôleurs reçoivent les demandes,
les services appliquent les actions métier, et les repositories communiquent avec
la base de données.

```mermaid
flowchart LR
    Navigateur["Navigateur web"]
    MVC["StageController<br/>Thymeleaf / SSR"]
    CSR["api-demo.html<br/>JavaScript / CSR"]
    REST["Contrôleurs REST<br/>DTO"]
    Service["Services métier"]
    Repo["Repositories Spring Data"]
    DB[("Base H2")]

    Navigateur --> MVC
    Navigateur --> CSR
    CSR --> REST
    MVC --> Service
    REST --> Service
    Service --> Repo
    Repo --> DB
```

Le SSR convient aux formulaires HTML simples : le serveur prépare la page
Thymeleaf. La page CSR charge les données de l’API REST avec `fetch`. Les deux
interfaces utilisent les mêmes services et les mêmes données.

## 3. Conception UML

### Diagramme de paquetages

```mermaid
flowchart TB
    subgraph presentation["Présentation — paquetage stage"]
        MVC["StageController"]
        REST["StageRestController"]
        RefREST["ReferentielRestController"]
        ReunionREST["ReunionRestController"]
        Pages["Thymeleaf et page JavaScript"]
    end
    subgraph metier["Métier — paquetage stage"]
        StageService["StageService"]
        RefService["ReferentielService"]
    end
    subgraph persistence["Persistance — paquetage stage"]
        StageRepo["StageRepository"]
        RefRepos["Repositories étudiants,<br/>enseignants, entreprises"]
        ReunionRepo["ReunionRepository"]
        Entites["Entités JPA"]
    end
    Pages --> MVC
    Pages --> REST
    MVC --> StageService
    MVC --> RefService
    REST --> StageService
    RefREST --> RefService
    ReunionREST --> StageService
    StageService --> StageRepo
    StageService --> ReunionRepo
    RefService --> RefRepos
    StageRepo --> Entites
    ReunionRepo --> Entites
```

Les classes sont regroupées dans le paquetage `stage` pour garder le projet
accessible à un débutant. Les couches sont distinguées par leurs responsabilités
et leurs types : contrôleurs, services, repositories et entités.

### Diagramme de classes métier et persistance

```mermaid
classDiagram
    class Etudiant {
        +Long id
        +String nom
        +String email
    }
    class Enseignant {
        +Long id
        +String nom
        +String email
    }
    class Entreprise {
        +Long id
        +String nom
        +String domaine
    }
    class Stage {
        +Long id
        +String sujet
        +Integer avancement
        +String observations
        +String recommandations
        +String lienLivrable
        +boolean etapeValidee
    }
    class Reunion {
        +Long id
        +LocalDateTime date
        +String compteRendu
        +String recommandations
    }
    Etudiant "1" --> "0..*" Stage : effectue
    Enseignant "1" --> "0..*" Stage : encadre
    Entreprise "1" --> "0..*" Stage : accueille
    Stage "1" --> "0..*" Reunion : suivi
```

Les relations `ManyToOne` indiquent qu’un stage possède un étudiant, une entreprise
et un enseignant encadrant. Un stage peut avoir plusieurs réunions. Le diagramme
représente les relations JPA réellement utilisées par l’application.

### Diagramme de déploiement

```mermaid
flowchart LR
    User["Utilisateur"]
    Browser["Navigateur<br/>HTML, CSS, JavaScript"]
    Docker["Docker Compose"]
    App["Conteneur Spring Boot<br/>port interne 8080"]
    H2[("H2 en mémoire<br/>dans l’application")]
    User --> Browser
    Browser -->|"http://localhost:8081"| Docker
    Docker -->|"8081 vers 8080"| App
    App --> H2
```

Le port hôte `8081` évite le conflit avec un autre programme utilisant le port
`8080`. La base H2 en mémoire est dans le conteneur : les données de démonstration
sont recréées au redémarrage.

### Séquence SSR — afficher les stages

```mermaid
sequenceDiagram
    actor Utilisateur
    participant Navigateur
    participant MVC as StageController
    participant Service as StageService
    participant Repository as StageRepository
    participant Base as H2
    Utilisateur->>Navigateur: Ouvre la page d’accueil
    Navigateur->>MVC: GET /
    MVC->>Service: trouverTous()
    Service->>Repository: findAll()
    Repository->>Base: Lire les stages
    Base-->>Repository: Liste des stages
    Repository-->>Service: Liste des stages
    Service-->>MVC: Liste des stages
    MVC-->>Navigateur: HTML Thymeleaf
    Navigateur-->>Utilisateur: Page affichée
```

### Séquence CSR — charger la liste via REST

```mermaid
sequenceDiagram
    actor Utilisateur
    participant Navigateur
    participant JavaScript as api-demo.html
    participant REST as StageRestController
    participant Service as StageService
    participant Repository as StageRepository
    JavaScript->>REST: GET /api/stages avec fetch
    REST->>Service: trouverTous()
    Service->>Repository: findAll()
    Repository-->>Service: Liste des stages
    Service-->>REST: Liste des stages
    REST-->>JavaScript: JSON (StageDto)
    JavaScript-->>Navigateur: Afficher la liste
```

## 4. Réalisation technique

| Technologie | Utilisation |
|---|---|
| Java 21, Spring Boot | Application et injection de dépendances |
| Spring MVC, Thymeleaf | Pages web rendues par le serveur |
| JavaScript, Fetch API | Chargement des stages dans l’interface CSR |
| Spring Web | API REST |
| Spring Data JPA, Hibernate | Accès aux données |
| H2 | Base de données de démonstration |
| Maven | Dépendances, tests et lancement |
| Docker, Docker Compose | Construction et lancement du conteneur |

### Endpoints REST

| Méthode | Adresse | Utilisation |
|---|---|---|
| GET | `/api/stages` | Lister les stages |
| GET | `/api/stages/{id}` | Lire un stage |
| GET | `/api/stages/etudiant/{id}` | Lire le stage d’un étudiant |
| GET | `/api/stages/enseignant/{id}` | Lister les stages d’un enseignant |
| POST | `/api/stages` | Créer un stage |
| PUT | `/api/stages/{id}` | Modifier un stage |
| PATCH | `/api/stages/{id}/avancement` | Déclarer l’avancement et le lien du livrable |
| PATCH | `/api/stages/{id}/validation?validee=true` | Mettre à jour le suivi et valider une étape |
| DELETE | `/api/stages/{id}` | Supprimer un stage et ses réunions |
| GET / POST / PUT / DELETE | `/api/etudiants`, `/api/enseignants`, `/api/entreprises` | Gérer les référentiels |
| GET / POST / PUT / DELETE | `/api/reunions` | Gérer les réunions |

L’API échange des `StageDto` plutôt que des entités JPA. Les contraintes de
validation contrôlent les champs obligatoires et l’avancement entre 0 et 100.
Les erreurs de validation retournent un statut HTTP 400 avec les champs concernés.

## 5. Collaboration et intégration

Répartition proposée par le sujet :

| Membre | Responsabilité | À compléter par l’équipe |
|---|---|---|
| Jawhar Choura | Partie SSR : pages Thymeleaf, contrôleurs MVC, formulaires et navigation | [liens des Pull Requests] |
| Amine Rekhis | Partie REST/CSR : API REST, DTO, interface CSR et appels HTTP | [liens des Pull Requests] |
| Ahmed Chakchouk | Partie métier/persistance : services, repositories, entités JPA, Docker et tests | [liens des Pull Requests] |

Exemple de workflow : chaque membre crée une branche `feature/...`, committe
ses changements, ouvre une Pull Request vers `main`, demande une relecture et
intègre les changements après validation.

À compléter avec les faits de votre équipe :

- Dépôt GitHub : [URL]
- Branches utilisées : [noms]
- Pull Requests fusionnées : [liens]
- Conflits rencontrés et résolution : [description réelle]
- Membres et tâches effectivement réalisées : [noms et tâches]

## 6. Tests et déploiement

### Tests

Lancer les tests avec :

```powershell
mvn test
```

Les tests vérifient la conversion de l’entité en DTO, la persistance JPA,
l’affichage de la page Thymeleaf et la disponibilité de l’API et de la page CSR.

Résultats à noter après votre dernière exécution :

- Commande : `mvn test`
- Tests réussis / échoués : [copier le résultat Maven]
- Date de la vérification : [date]

### Installation locale

Avec Java 21 et Maven :

```powershell
mvn spring-boot:run
```

Ouvrir `http://localhost:8080`.

### Installation avec Docker Compose

Avec Docker Desktop :

```powershell
docker compose up --build
```

Ouvrir `http://localhost:8081`. Arrêter avec `Ctrl+C`, puis, si nécessaire,
exécuter `docker compose down`.

## Conclusion

Le projet propose un parcours simple entre pages SSR et CSR, API REST, services,
repositories et base relationnelle. Les principales améliorations possibles sont
l’authentification et les rôles, une base persistante hors mémoire, ainsi que des
fonctions de recherche et de filtrage.

## Annexes à préparer

- Captures d’écran de l’application.
- Sortie réelle de `mvn test`.
- Captures ou liens des Pull Requests du dépôt d’équipe.
- Courte vidéo montrant l’ajout d’un stage, la mise à jour de son avancement, une
  réunion, la page CSR et le lancement Docker.
