# Partie Étudiant 3 — métier, persistance et intégration

Cette copie contient l'ensemble du projet afin de rester exécutable indépendamment.

## Responsabilité principale
- Développer les services métier et les repositories.
- Modéliser les entités JPA et leurs relations.
- Préparer Docker, les tests de persistance et l'intégration.

## Fichiers principaux
- `src/main/java/com/exemple/gestionstages/stage/*Service.java`
- `src/main/java/com/exemple/gestionstages/stage/*Repository.java`
- `src/main/java/com/exemple/gestionstages/stage/*.java` (entités JPA)
- `Dockerfile`
- `compose.yaml`
- `src/test`

## Vérification

```powershell
mvn test
docker compose up --build
```

Avec Docker Compose, l'application est disponible sur `http://localhost:8081`.
