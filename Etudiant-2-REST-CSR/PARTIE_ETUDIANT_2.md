# Partie Étudiant 2 — API REST et CSR

Cette copie contient l'ensemble du projet afin de rester exécutable indépendamment.

## Responsabilité principale
- Développer les contrôleurs REST et les DTO.
- Réaliser l'interface CSR et les appels HTTP avec JavaScript.
- Documenter les endpoints et les formats échangés.

## Fichiers principaux
- `src/main/java/com/exemple/gestionstages/stage/*RestController.java`
- `src/main/java/com/exemple/gestionstages/stage/*Dto.java`
- `src/main/java/com/exemple/gestionstages/stage/*Form.java`
- `src/main/resources/static/api-demo.html`

## Vérification

```powershell
mvn test
mvn spring-boot:run
```

- API : `http://localhost:8080/api/stages`
- Démonstration CSR : `http://localhost:8080/api-demo.html`
