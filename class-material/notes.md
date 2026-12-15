# Projet 3

## Exercice 1 - Prenez en main le projet et définissez l'interface front-back avec une API

### Etape 1 - Installer l'env et découvrez le projet.

#### Grandes fonctionnalités et interactions avec Mokoon :
- On peut afficher toutes les locations, son compte, la page d'erreur et la page de login.
- On peut modifier les locations sur mokoon et voir ls changements sur le site.
- Il existe des routes sur mokoon sans l'endpoint sur l'appli.

### Étape 2 - Analysez lʼAPI existante dans l'environnement Mockoon

#### Endpoints à implémenter :
   | URL | méthode | description | param(path/query) | BODY | status | exemple de réponse |
   |----|----|----|----|----|----|----|
   | /api/rentals/:id | GET | Récupérer le détail d'une location | Path : `id` | — | 200, 401 | `{"id":1,"name":"dream house","surface":24,"price":30,"picture":["https://…"],"description":"…","owner_id":1,"created_at":"2012/12/02","updated_at":"2014/12/02"}` |
   | /api/rentals | POST | Créer une location | — | `multipart/form-data` : `name`, `surface`, `price`, `picture`, `description` | 200, 401 | `{"message":"Rental created !"}` |
   | /api/rentals/:id | PUT | Modifier une location | Path : `id` | `multipart/form-data` : `name`, `surface`, `price`, `description` | 200, 401 | `{"message":"Rental updated !"}` |
   | /api/auth/register | POST | Créer un compte | — | `{"email":"…","name":"…","password":"…"}` | 200, 400 | `{"token":"jwt"}` ; erreur : `{}` |
   | /api/auth/login | POST | Se connecter | — | `{"email":"test@test.com","password":"test!31"}` | 200, 401 | Succès : `{"token":"jwt"}` ; erreur : `{"message":"error"}` |
   | /api/messages | POST | Envoyer un message au propriétaire | — | `{"rental_id":1,"user_id":1,"message":"…"}` | 200, 400, 401 | `{"message":"Message send with success"}` |
   | /api/auth/me | GET | Récupérer le compte connecté | Header : `Authorization: Bearer jwt` | — | 200, 401 | `{"id":1,"name":"Test TEST","email":"test@test.com","created_at":"2022/02/02","updated_at":"2022/08/02"}` |
   | /api/user/:id | GET | Récupérer un utilisateur (propriétaire) | Path : `id` | — | 200, 401 | `{"id":2,"name":"Owner Name","email":"test@test.com","created_at":"2022/02/02","updated_at":"2022/08/02"}` |

> Incohérences dans le code : </br>
> - `POST "/api/auth/login"` --> pour la réponse 401 mockoon vérifie "login" plutot que "email" comme défini dans l'interface.
> - `GET "/rentals/:id"` --> "picture" attend un tableau alors que dans `rental.interface.ts`, "picture" attend un `string`.


#### Entités métiers à manipuler :
- User
- Rental
- Message

#### Dépendances SpringBoot dont j'aurais besoin :
- Spring Security - protéger les routes et leur accès.
- Spring Data JPA - gérer les entités et la persistance.
- MySQL Driver - connecter l'appli à la BDD.
- Spring Boot Test - tester l'appli.
- Spring Web - Créer les endpoint REST.
- Validation - valider les données reçues dans les requêtes.

#### Modèle de Base de Donnée :

Entité User --> relation one to many : un utilisateur peut posséder plusieurs locations.

Entité Rental --> relation many to one : une location peuvent être possédées par un utilisateur.

Entité Message --> relation many to many entre utilisateur et location :

    Entité User — one-to-many avec Message : un utilisateur peut envoyer plusieurs messages.
    Entité Message — many-to-one avec User : chaque message a un seul auteur.

    Entité Rental — one-to-many avec Message : une location peut recevoir plusieurs messages.
    Entité Message — many-to-one avec Rental : chaque message concerne une seule location.

#### Création d'un utilisateur limité :

![user limits in MySQL Shell](./sql-show-user-limits.png)

#### Mot de passe hashé en base, aucun mdp en clair dans le code : 

![hashed password in database test](hashed-password-test.png)

## Exercice 2 - Prenez en main le projet et définissez l'interface front-back avec une API

### Etape 1 - Implémentez les routes `register` et `login`

#### Les routes “register” et “login” sont fonctionnelles et testées avec Angular.

1. Register (attendu : 200 et un token) </br>

Test : 

```
curl.exe -i -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"email\":\"anna@test.com\",\"name\":\"Anna\",\"password\":\"motdepasse123\"}"
```
Résultat : 
```
HTTP/1.1 200
(...)
{"token":"..."}
```

2. Register avec un champ manquant (attendu : 400 et {})

Test : 

```
curl.exe -i -X POST http://localhost:8080/api/auth/register -H "Content-Type: application/json" -d "{\"email\":\"anna2@test.com\"}"
```
Résultat : 
```
HTTP/1.1 400
(...)
{"message":"Invalid request"}
```

3. Login avec un mauvais mot de passe (attendu : 401 et {"message":"error"})

Test : 
```
curl.exe -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"email\":\"anna@test.com\",\"password\":\"faux\"}"
```
Résultat : 
```
HTTP/1.1 401
(...)
{"message":"error"}
```

4. Login correct (attendu : 200 et un token)

Test : 
```
curl.exe -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d "{\"email\":\"anna@test.com\",\"name\":\"Anna\",\"password\":\"motdepasse123\"}"
```
Résultat : 
```
HTTP/1.1 200
(...)
{"token":"..."}
```

#### Les routes renvoient un token JWT opérationnelle : 

Création de la route /me pour tester le token :

Résultat : 
```
HTTP/1.1 200
(...)
```


#### Une configuration de sécurité a été mise en place pour toutes les routes sauf pour :
- la création de compte (“register”),
- la connexion (“login”),
- l’URL Swagger (pour l'étape 3).

```
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        (...)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register", "/api/auth/login", "/error").permitAll()
                .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                .anyRequest().authenticated())
        (...)
    }
```

#### J'ai crypté le mot de passe en bdd :

![password hash in database](image.png)