## 🖥️ Frontend — React + Vite + TypeScript

Ce dossier contient la partie **front-end** de l’application, développée avec **React 19**, **Vite** et **TypeScript**.  
Le but est de fournir une interface web légère permettant d’interagir avec le backend Quarkus.

---

### ⚙️ Installation et mise en route

> 💡 Ces commandes sont à exécuter dans le dossier `rabetranosidi-frontend`

1. **Installer les dépendances :**
   ```bash
   npm install
    ``` 
2. **Lancer le serveur de développement :**
```bash
  npm run dev
```
3. **Construire la version de production (build)**


## Structure visé:
```bash
    rabetranosidi-frontend/
├── src/
│   ├── components/                # ➜ Composants React (interface)
│   │   ├── EtudiantTable.tsx      # Affiche la liste des étudiants
│   │   └── EtudiantForm.tsx       # Formulaire d’ajout / modification
│   │
│   ├── services/                  # ➜ Communication avec le backend Quarkus
│   │   └── api.ts                 # Contient les appels API (fetch/axios)
│   │
│   ├── App.tsx                    # Composant principal de l'application
│   ├── main.tsx                   # Point d'entrée de React (montage du DOM)
│   ├── index.css                  # Styles globaux
│   └── assets/                    # Images, icônes, etc.
│
├── public/                        # Fichiers statiques
├── package.json                   # Dépendances npm
├── tsconfig.json                  # Configuration TypeScript
└── vite.config.ts                 # Configuration du bundler Vite

```
### Notes techniques

- **Framework JS** : React 19 (TypeScript)

- **Outil de build** : Vite

- **Librairie UI prévue** : React UI (pour les composants graphiques)

- **Style CSS** : Tailwind CSS (ou Bootstrap, selon choix final)

- **Backend** : API REST Quarkus (servie sur le même serveur au déploiement)


### Lien avec le backend

Le backend (Quarkus + JPA + DuckDB) sera configuré pour **servir les fichiers statiques du build React lors du déploiement final.**
Ainsi, **aucun serveur Node.js** ne sera utilisé en production — seulement pour le développement et le build.

Les appels API côté front se feront vers le même domaine, par exemple :
```ts
fetch("/api/etudiants")
```


### 📄 À faire (prochaines étapes)

- Créer les composants **EtudiantTable** et **EtudiantForm**

- Intégrer **React UI** pour le design

- Relier l’API du backend Quarkus au front via **api.ts**

- Gérer les erreurs et la validation des formulaires

- Faire le build et tester le déploiement



## Résumé des modifications (07/09/2025)

Aujourd'hui, nous avons connecté le front React au backend Quarkus pour afficher la liste des étudiants.

### Résultat actuel

- La page principale affiche maintenant la liste des étudiants fournie par le backend.

- On peut tester l’affichage même sans ajouter de nouveaux étudiants depuis le front, grâce aux données créées automatiquement côté backend.
---