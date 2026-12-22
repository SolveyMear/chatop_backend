# ChâTop — Backend

API REST du projet **ChâTop**, développée avec Java 21, Spring Boot et MySQL.

Ce backend permet notamment de gérer les utilisateurs, les locations et leurs images. L'authentification est assurée par des tokens JWT.

## 1. Prérequis

Avant de commencer, installer les outils suivants :

- **Java 21** : environnement d'exécution Java.
- **MySQL Server** : système de gestion de la base de données.
- **MySQL Workbench** (recommandé) : interface graphique permettant de gérer la base de données et d'exécuter des scripts SQL.
- **Git** : pour récupérer le dépôt.
- **PowerShell** : terminal utilisé pour les commandes sous Windows.

Le projet utilise Gradle via son wrapper (`gradlew.bat`). Il n'est donc pas nécessaire d'installer Gradle séparément.

## 2. Récupération du projet

1. Cloner le dépôt Git :

   ```powershell
   git clone <URL_DU_DEPOT>
   ```

2. Ouvrir un terminal PowerShell dans le dossier du backend, à la racine du projet, à côté des fichiers `build.gradle` et `gradlew.bat`.

## 3. Installation et configuration de la base de données

### 3.1. Démarrer MySQL

Vérifier que MySQL Server est installé et démarré sur votre machine.

Par défaut, le projet utilise une connexion locale sur le port `3306`.

### 3.2. Exécuter le script SQL

Le script d'initialisation de la base de données est disponible ici :

[`class-material/script-bdd.sql`](./class-material/script-bdd.sql)

Ce script permet de créer :

- La base de données `chatop_db`.
- Les tables nécessaires au fonctionnement de l'application.
- L'utilisateur MySQL `chatop_user` et ses droits d'accès.

Procédure :

1. Ouvrir MySQL Workbench.
2. Se connecter à MySQL avec un compte disposant des droits d'administration.
3. Ouvrir le fichier `class-material/script-bdd.sql`.
4. Dans le script, repérer la commande `CREATE USER` et remplacer les étoiles (*********) dans la commande CREATE USER par un mot de passe personnel. Ce mot de passe devra être conservé pour être renseigné ensuite dans le fichier .env.
5. Exécuter l'intégralité du script SQL.

La base de données est maintenant initialisée.

**Attention :** ce script est destiné à une première installation. Si la base de données ou l'utilisateur existent déjà, adapter le script avant de le réexécuter afin d'éviter les erreurs de création.

### 3.3. Configurer les variables d'environnement

À la racine du backend, créer un fichier `.env`.

Ce fichier contient les informations nécessaires à la connexion à la base de données et à la génération des tokens JWT.

Ajouter les variables suivantes :

```properties
DB_URL=jdbc:mysql://localhost:3306/chatop_db
DB_USERNAME=chatop_user
DB_PASSWORD=remplacer_par_le_mot_de_passe_mysql
JWT_SECRET=remplacer_par_une_cle_secrete_longue_et_aleatoire
```

Remplacer les valeurs par celles correspondant à votre installation :

| Variable      | Description                                      |
| ------------- | ------------------------------------------------ |
| `DB_URL`      | Adresse de connexion à la base de données MySQL. |
| `DB_USERNAME` | Nom de l'utilisateur MySQL créé précédemment.    |
| `DB_PASSWORD` | Mot de passe associé à cet utilisateur.          |
| `JWT_SECRET`  | Clé secrète utilisée pour signer les tokens JWT. |

**Important :**

- Le mot de passe doit correspondre à celui défini dans le script SQL.
- `JWT_SECRET` doit être une clé secrète longue et aléatoire, d'au moins 32 caractères.
- Ne jamais partager ces informations ni commiter le fichier `.env` dans le dépôt Git.

L'application utilise `spring.jpa.hibernate.ddl-auto=none` : Hibernate ne crée pas automatiquement les tables. L'exécution du script SQL est donc indispensable avant le premier démarrage.

## 4. Lancement de l'application

Une fois la base de données initialisée et le fichier `.env` configuré, démarrer l'application depuis la racine du backend :

```powershell
.\gradlew.bat bootRun
```

Gradle télécharge les dépendances nécessaires, compile le projet et démarre l'application Spring Boot.

Une fois le démarrage terminé, l'API est accessible à l'adresse :

[**http://localhost:8080**](http://localhost:8080)

Pour arrêter l'application, utiliser `Ctrl + C` dans le terminal.

### Exécution des tests

Pour exécuter les tests automatisés du projet :

```powershell
.\gradlew.bat test
```

Gradle compile et exécute les tests présents dans le projet.

## 5. Documentation de l'API — Swagger

La documentation interactive de l'API est accessible avec Swagger UI, une interface permettant de consulter les routes disponibles et de tester les requêtes HTTP.

**URL de Swagger UI :**

[http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

**URL du document OpenAPI (JSON) :**

[http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)

Ces deux adresses sont accessibles lorsque le backend est démarré.

### Authentification

La plupart des routes nécessitent une authentification par JWT (JSON Web Token).

Pour tester les routes protégées :

1. Ouvrir Swagger UI.
2. Utiliser la route d'inscription pour créer un compte, ou la route de connexion pour obtenir un token JWT.
3. Cliquer sur le bouton **Authorize** en haut de l'interface Swagger.
4. Saisir le token JWT obtenu lors de la connexion.
5. Valider l'authentification.

Les routes protégées peuvent maintenant être testées depuis Swagger.

Les routes d'inscription, de connexion et les routes de documentation Swagger sont publiques.

## 6. Gestion des images des locations

Les images envoyées lors de la création ou de la modification d'une location sont enregistrées localement dans le dossier `uploads/`.

La base de données conserve le chemin d'accès à chaque image, permettant à l'application de la retrouver.

Le dossier `uploads/` est ignoré par Git : les images enregistrées localement ne sont donc pas incluses dans le dépôt.

**À noter :** les images existantes ne sont pas fournies avec le projet. Elles seront générées au fur et à mesure des téléversements effectués sur l'application.
