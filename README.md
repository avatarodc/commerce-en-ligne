# Commerce en ligne — API Spring Boot

API REST de gestion d'une boutique en ligne (produits, utilisateurs, achats et ventes), construite avec Java 17 et Spring Boot 3.

*E-commerce REST API built with Java 17 and Spring Boot 3: products, users, purchases and sales.*

## Technologies

- **Langage :** Java 17
- **Framework :** Spring Boot 3.2 (Web, Data JPA, Validation)
- **Base de données :** MySQL 8 en exécution, H2 pour les tests
- **Mapping :** MapStruct et Lombok
- **Tests :** JUnit 5, Mockito, AssertJ
- **Qualité :** SonarQube et JaCoCo (couverture)
- **Conteneurisation :** Docker et Docker Compose

## Structure

```
com.groupeisi.company
├── entities/   Utilisateurs, Produits, Achats, Ventes
├── dto/        Objets de transfert
├── mapper/     Interfaces MapStruct
├── repository/ Accès aux données (Spring Data JPA)
├── service/    Logique métier
└── controller/ Points d'entrée REST
```

## Lancer le projet

Avec Docker et Docker Compose :

```bash
git clone https://github.com/avatarodc/commerce-en-ligne.git
cd commerce-en-ligne
docker compose up --build
```

Les identifiants présents dans `docker-compose.yml` servent uniquement au développement local (base MySQL locale).

Sans Docker, il faut Java 17, Maven et une base MySQL, puis :

```bash
./mvnw spring-boot:run
```

## Tests

```bash
./mvnw test
```
