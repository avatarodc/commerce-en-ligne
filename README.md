# Commerce En Ligne - Spring Boot

## Stack technique
- Java 17 + Spring Boot 3.2
- MySQL 8 / H2 (tests)
- MapStruct + Lombok
- JUnit 5 + Mockito + AssertJ
- Docker + Docker Compose
- SonarQube + JaCoCo

## Structure des packages

```
com.groupeisi.company
├── entities/          → Entités JPA (Produit, Achat, Vente)
├── dto/               → Data Transfer Objects
├── dao/               → Repositories Spring Data JPA
├── mapper/            → Mappers MapStruct (entity ↔ dto)
├── service/
│   ├── IProduitService.java   → Interface
│   ├── IAchatService.java     → Interface
│   ├── IVenteService.java     → Interface
│   └── impl/
│       ├── ProduitServiceImpl.java
│       ├── AchatServiceImpl.java
│       └── VenteServiceImpl.java
└── exception/         → Exceptions métier
```

---

## Lancer avec Docker

### Démarrer toute la stack (App + MySQL + SonarQube)
```bash
docker-compose up -d
```

### Vérifier les logs de l'application
```bash
docker-compose logs -f app
```

### Arrêter la stack
```bash
docker-compose down
```

### Arrêter et supprimer les volumes (reset complet)
```bash
docker-compose down -v
```

### Rebuild de l'image après modification du code
```bash
docker-compose up -d --build app
```

---

## Lancer les tests

```bash
# Tests unitaires seulement
mvn test

# Tests + rapport JaCoCo
mvn verify

# Le rapport HTML est généré dans :
# target/site/jacoco/index.html
```

---

## Analyse SonarQube

### 1. Démarrer SonarQube
```bash
docker-compose up -d sonarqube
# Attendre ~2 min, puis accéder à : http://localhost:9000
# Login par défaut : admin / admin
```

> **Prérequis système** : SonarQube nécessite `vm.max_map_count >= 524288`
> ```bash
> sudo sysctl -w vm.max_map_count=524288
> ```

### 2. Créer un token dans SonarQube
- Aller dans **My Account → Security → Generate Token**
- Copier le token généré

### 3. Lancer l'analyse
```bash
mvn clean verify sonar:sonar \
  -Dsonar.host.url=http://localhost:9000 \
  -Dsonar.token=<VOTRE_TOKEN>
```

### 4. Voir les résultats
Accéder à : **http://localhost:9000/projects**

---

## Accès aux services

| Service     | URL                        | Identifiants          |
|-------------|----------------------------|-----------------------|
| Application | http://localhost:8080      | -                     |
| SonarQube   | http://localhost:9000      | admin / admin         |
| MySQL       | localhost:3307             | commerce_user / commerce_pass |
