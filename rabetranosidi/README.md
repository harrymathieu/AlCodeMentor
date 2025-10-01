
# Projet Rabetrano Sidi - M1

##  Étape 1 : Création du projet Quarkus

J’ai initialisé un projet Maven avec Quarkus.  
Voici les principales dépendances que j’ai ajoutées dans le `pom.xml` :

- **Quarkus REST** → pour créer des endpoints REST (`quarkus-rest`)
- **Quarkus Jackson** → pour la sérialisation JSON (`quarkus-jackson`)
- **Quarkus SmallRye OpenAPI** → pour générer automatiquement la documentation et Swagger UI (`quarkus-smallrye-openapi`)
- **Tests** :
    - JUnit 5.13.4
    - Quarkus JUnit 5
    - Rest-Assured 5.5.6 (tests d’API REST)
- **Jackson 2.20.0** (core, databind, annotations) → demandé par le sujet

##  Lancer le serveur

En mode développement (avec live reload) :

```bash
mvn quarkus:dev
```