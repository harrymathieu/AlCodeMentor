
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

# PARTIE TECHNIQUE ARCHITECTURE

##  Description
Le projet est une application composée de deux parties distinctes :
- **Backend (Quarkus + Maven + DuckDB)** : expose une API REST.
- **Frontend (React)** : consomme l’API et affiche les données.

---

## 🏗 Architecture du projet
```
Java-Avance/
├── rabetranosidi-backend/ → projet Maven (Quarkus)
│ ├── pom.xml
│ └── src/...
│
└── rabetranosidi-frontend/ → projet React (Vite)
├── package.json
└── src/...
```

**Backend** :
- Framework : Quarkus 3.28.1
- Base de données : DuckDB (via JPA/Hibernate)
- Endpoints REST disponibles sur **http://localhost:8080**
- Documentation API : Swagger UI (**http://localhost:8080/q/swagger-ui/**)

- **Frontend** :
    - Framework : React (avec Vite)
    - Démarre sur **http://localhost:5173**
    - Consomme l’API REST exposée par le backend.



### Archi
```
rabetranosidi-backend/
 ├── pom.xml
 └── src/
     ├── main/
     │   ├── java/
     │   │   └── fr/umlv/m1/rabetranosidi/
     │   │        ├── model/        → tes classes @Entity (JPA)
     │   │        ├── repository/   → classes qui accèdent à la DB
     │   │        ├── service/      → logique métier
     │   │        └── rest/         → endpoints REST exposés
     │   └── resources/
     │       └── application.properties  → config Quarkus (DB, Swagger…)
     └── test/
         └── java/fr/umlv/m1/rabetranosidi/
             └── … tests unitaires
```
### Connexion DuckDB + Hibernate 

````

Il n’existe pas encore de version officielle de hibernate-community-dialects qui intègre org.hibernate.community.dialect.DuckDBDialect.

Le support grand public pour DuckDB comme dialecte Hibernate n’est pas encore fourni dans Quarkus .

La voie la plus fiable pour toi est de créer un dialecte personnalisé et l’indiquer via quarkus.hibernate-orm.dialect=...
````

### AJOUT DE CONNEXION DE BASE DONNE 

- Exemple de fonctionnement apres le lancement de la base 
```bash
mvn quarkus:dev
````

- On peut acceder à l'application quarkus via l'utl suivant 
```bash
http://localhost:8080
```
- Pour acceder au methodes POST ET GET qui sont les swagger qui sont present à l'interface graphique
```bash 
http://localhost:8080/etudiants
```
Là on peut accer à l'ensemble de la liste des etudiants via l'url ci-dessus

- Pour ajouter via curl on fait
1. Via linux
```bash
curl -X 'POST' \
  'http://localhost:8080/etudiants' \
  -H 'accept: application/json' \
  -H 'Content-Type: application/json' \
  -d '{
  "id": 0,
  "nom": "SIDI",
  "prenom": "Mouayad"
}'
```

2. Via Windows PowerShell
```bash
 Invoke-WebRequest -Uri "http://localhost:8080/etudiants" ` 
>>   -Method POST `
>>   -Headers @{ "Accept" = "application/json"; "Content-Type" = "application/json" } `
>>   -Body '{"id":0,"nom":"Mathieu","prenom":"Rabetrano"}'
```



curl.exe -X POST "http://localhost:8080/etudiants" -H "Content-Type: application/json" -d "{""nom"":""Dupont"",""prenom"":""Alice""}" 
