# Architecture & Décisions Techniques — KHIR BLADNA

## 1. Vue d'ensemble SOA

**KHIR BLADNA** repose sur une architecture orientée services (SOA) découplant totalement le service Web RESTful métier (Java / Spring Boot) de ses consommateurs multiples :

1. **Frontend Web (`frontend/`)** : application SPA React + TypeScript + Vite communiquant exclusivement via HTTP/JSON (`fetch`).
2. **Client d'interopérabilité (`python-client/`)** : script Python 3 (`requests`) démontrant la consommation multi-langage.
3. **Clients d'exploration et de test** : Swagger UI (`/swagger-ui/index.html`) et Postman (`postman/KhirBladna.postman_collection.json`).

---

## 2. Organisation en couches du Backend (`backend/`)

```text
com.khirbladna.api
├── KhirBladnaApplication.java
├── model/          # Entité ProduitLocal + enums CategorieProduit, StatutProduit + Bean Validation
├── repository/     # Stockage en mémoire thread-safe (ConcurrentHashMap + AtomicLong) et jeu initial
├── service/        # Règles métier, filtrage, gestion des identifiants et exceptions
├── controller/     # Endpoints REST (/api/produits, /api/auth) documentés OpenAPI (@Operation, @ApiResponse)
├── config/         # SecurityConfig (HTTP Basic + CORS) et OpenApiConfig
└── exception/      # GlobalExceptionHandler, ResourceNotFoundException, ErrorResponse JSON
```

### Choix techniques clés

- **Stockage en mémoire thread-safe** : `ConcurrentHashMap<Long, ProduitLocal>` associé à un compteur atomique `AtomicLong` garantit l'unicité des identifiants générés côté serveur tout en restant conforme au cahier des charges académique (aucune base de données requise). Les copies défensives dans `ProduitRepository` évitent toute mutation accidentelle hors de la couche service.
- **Validation stricte et erreurs JSON unifiées** :
  - Jakarta Bean Validation (`@NotBlank`, `@NotNull`, `@DecimalMin`, `@Min`, `@Size`) sur `ProduitLocal`.
  - `GlobalExceptionHandler` (`@RestControllerAdvice`) intercepte `ResourceNotFoundException` (`404`), `MethodArgumentNotValidException` (`400`), `HttpMessageNotReadableException` (`400` pour corps vide, JSON mal formé ou valeur d'énumération invalide), `IllegalArgumentException` (`400`), et `HttpMediaTypeNotAcceptableException` (`406 Not Acceptable` lorsque `Accept: text/xml` est demandé).

---

## 3. Décision de sécurité : Option A (Vitrine publique + Mutations protégées)

Conformément à la validation du projet et au scénario de démonstration :

| Ressource / Route | Méthode HTTP | Accès | Justification |
| :--- | :--- | :--- | :--- |
| `/api/produits`, `/api/produits/**` | `GET` | **Public** (`permitAll`) | Permet aux visiteurs de consulter l'accueil, le catalogue et les fiches produits sans exposer de mot de passe dans le code frontend ni recourir à des données simulées. |
| `/api/produits`, `/api/produits/**` | `POST`, `PUT`, `DELETE` | **Protégé** (HTTP Basic Auth) | Seul un producteur authentifié peut créer, modifier ou supprimer une annonce. Sans identifiants ou avec identifiants incorrects, le serveur renvoie `401 Unauthorized` en JSON. |
| `/api/auth/me` | `GET` | **Protégé** (HTTP Basic Auth) | Permet au formulaire de connexion React de vérifier les identifiants auprès de Spring Security sans jamais stocker de mot de passe côté client. |
| `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html` | `GET` | **Public** (`permitAll`) | Exigence du cahier des charges : documentation OpenAPI / Swagger UI accessible sans authentification. |

- **Stateless & CORS** : `SessionCreationPolicy.STATELESS` est activé ; les requêtes `OPTIONS` préflight sont autorisées et CORS autorise `http://localhost:5173` (Vite dev), `http://localhost:4173` (Vite preview) et `http://localhost:3000`.
- **Hachage des mots de passe** : les comptes en mémoire (`InMemoryUserDetailsManager`) utilisent `BCryptPasswordEncoder`. *(Dans un environnement de production réel, les comptes seraient stockés en base avec HTTPS obligatoire.)*

---

## 4. Direction artistique & Frontend (`frontend/`)

- **Identité visuelle** : palette éditoriale inspirée du Sud tunisien — vert olive profond (`#344B38`), crème (`#F8F5EF`), terracotta (`#B96F4D`), beige sable (`#E8DDCA`) et charbon (`#292B27`).
- **Typographie** : `Cormorant Garamond` pour les titres éditoriaux et `Plus Jakarta Sans` pour la lisibilité des données et formulaires.
- **Zéro fausse donnée** : toutes les pages consomment l'API Spring Boot configurée dans `src/config/api.ts`. En cas d'arrêt du backend, un message explicite informe l'utilisateur.
