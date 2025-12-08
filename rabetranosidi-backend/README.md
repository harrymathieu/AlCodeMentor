
# Projet Rabetrano Sidi - M1


## BUT DU PROJET

```
Le but du projet est de créer une plateforme où :

Acteur	Peut faire	Explication
Professeur	Créer un prompt (texte) → générer un exercice	Le LLM transforme la consigne en exercice + squelette de code + tests
Étudiant	Voir les exercices disponibles, soumettre du code	La soumission est testée automatiquement, renvoie un statut et un score
LLM local	Génère exercices / indices / corrections	Tourne dans le même serveur (pas d’API externe)
```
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


## Résumé des modifications (07/09/2025)

Aujourd'hui, nous avons travaillé sur la connexion entre le **frontend React** et le **backend Quarkus**, avec pour objectif d'afficher une liste d'étudiants.

---

### 1. Ajout du support CORS

Pour permettre au front (localhost:5173) de faire des requêtes HTTP vers le back (localhost:8080), nous avons dû activer CORS.

- Création d'un dossier `config` dans le package `fr.umlv.m1`.
- Ajout du fichier `CorsFilter.java` dans ce dossier 

-> **Cette classe permet à toutes les origines (front React) d’accéder à notre API sans bloquer les requêtes.**

### 2. Simulation de données pour test

Dans le service `EtudiantService.java` (dossier service), nous avons ajouté une methode: `onStart` pour créer deux étudiants au démarrage (pour tester la connexion front - back)

-> **Cela nous permet de vérifier immédiatement que la connexion front-back fonctionne, sans avoir besoin d'ajouter manuellement des étudiants via l'UI.**

### 3. Endpoints REST

Dans `EtudiantResource.java` (dossier rest), nous avons :

- Une méthode `GET /etudiants` qui renvoie la liste des étudiants.

- Une méthode `POST /etudiants` pour ajouter de nouveaux étudiants (non utilisée pour l'instant).

### 4. Résultat actuel

- Quand on lance le backend (```bash mvn quarkus:dev```) et qu’on accède à `http://localhost:8080/etudiants`, on voit la liste des étudiants créés automatiquement.

- Le frontend peut maintenant récupérer et afficher cette liste sans problème de CORS.


# Résumé complet et pas-à-pas pour tester lE flux "De la création à la soumission" directement dans Swagger.

## PHASE 1 : Le Professeur (Création de l'Exercice)

Avant qu'un étudiant puisse travailler, il faut un exercice.
1. Créer un Professeur (Si tu n'en as pas)
```bash
   Endpoint : POST /professors (ou via ton ProfessorResource si tu l'as créé, sinon injecte une donnée en base au démarrage).
```
   Action : Crée un prof pour avoir un ID (ex: 1).

2. Générer l'Exercice via IA
```
   Endpoint : POST /prompts

   JSON à envoyer :
   JSON

   {
   "textPrompt": "Génère un exercice Java demandant de créer une classe MathUtils avec une méthode carrre(int n) qui retourne le carré.",
   "professorId": 1
   }
```
   Résultat : Le backend va mettre quelques secondes. Il te renverra un objet Prompt.

   👀 Important : Note l'ID de l'exercice qui a été créé (souvent visible dans le JSON de réponse sous exercise -> id, disons 5).

3. (Optionnel) Corriger l'Exercice si l'IA a raté

   Si l'exercice généré contient des erreurs (imports manquants, etc.) :
```
   Endpoint : POST /prompts/{id}/correction (où {id} est l'ID du Prompt).

   JSON :
   JSON

   { "instruction": "Tu as oublié les imports JUnit, ajoute-les." }
```
   Résultat : L'IA régénère et met à jour l'exercice 5.

🧑‍🎓 PHASE 2 : L'Étudiant (Test & Soumission)

Maintenant, tu changes de casquette. Tu es l'étudiant.
4. Créer un Étudiant
```
   Endpoint : POST /students

   JSON :
   JSON

   { "lastname": "Dupont", "firstname": "Jean" }
```
   Résultat : Tu récupères l'ID de l'étudiant (ex: 100).

5. Tester le code "Au brouillon" (Sandbox)

   L'étudiant tape son code dans l'éditeur et clique sur "Lancer". Ça ne sauvegarde rien.
```
   Endpoint : POST /students/execute

   JSON (Essaie un code faux d'abord) :
   JSON

      {
      "exerciseId": 5,
      "studentCode": "public class MathUtils { public int carre(int n) { return 0; } }"
      }

Résultat attendu :
JSON

    {
      "compiled": true,
      "testsPassed": false,
      "testFailures": ["expected: <25> but was: <0>"]
    }
```
6. Soumettre le code (Officiel)

   L'étudiant a corrigé son code et clique sur "Soumettre".
```
   Endpoint : POST /students/100/submit (ID étudiant dans l'URL).

   JSON (Code juste) :
   JSON

      {
      "exerciseId": 5,
      "studentCode": "public class MathUtils { public int carre(int n) { return n * n; } }"
      }

   Résultat attendu :
   JSON

      {
         "compiled": true,
         "testsPassed": true,
         "testFailures": []
      }
```
 PHASE 3 : Vérification Finale

Pour être sûr que tout s'est bien passé en base de données.
7. Vérifier la soumission
```
   Endpoint : GET /submissions/students/100

   Résultat : Tu devrais voir une liste contenant ta soumission avec :

        status: "VALIDE" (si le test a réussi).

        codeSubmit: Le code que tu as envoyé.
```
🎉 Félicitations ! Tu as testé tout le cycle de vie de ton application : Génération IA -> Compilation -> Test Unitaire -> Sauvegarde BDD.
