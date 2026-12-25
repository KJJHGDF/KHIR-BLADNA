# KHIR BLADNA — Plateforme de Valorisation des Produits Locaux Tunisiens

> *« Le meilleur de notre terre, directement de ceux qui la cultivent. »*

**Khir Bladna** est une plateforme web full-stack réalisée dans le cadre du module **SOA et Services Web**. Elle associe un **service Web RESTful Spring Boot** sécurisé et documenté à une **vitrine éditoriale React TypeScript**, un **client Python d'interopérabilité** et une **collection Postman** complète.

---

## 1. Architecture du projet

```text
tpsoaproject/
├── backend/            # API REST Spring Boot 3.4 (Java 17+, Maven + Maven Wrapper)
├── frontend/           # Application web React 19 + TypeScript + Vite
├── python-client/      # Client Python 3 (requests) consommant l'API avec Basic Auth
├── postman/            # Collection Postman exportée (18 scénarios CRUD, sécurité & erreurs)
├── docs/               # Architecture technique et scénarios de tests détaillés
└── README.md
```

### Couches du Backend (`backend/src/main/java/com/khirbladna/api/`)
- `model/` : `ProduitLocal`, `CategorieProduit` (`DATTES`, `HUILE_OLIVE`, `ARTISANAT`, `AUTRE`), `StatutProduit` (`PUBLIE`, `INDISPONIBLE`).
- `repository/` : `ProduitRepository` (stockage en mémoire thread-safe pré-peuplé avec 8 produits authentiques du Sud tunisien).
- `service/` : `ProduitService` (logique métier, génération d'ID côté serveur, recherche et filtres).
- `controller/` : `ProduitController` (`/api/produits`) et `AuthController` (`/api/auth/me`) annotés OpenAPI (`@Operation`, `@ApiResponses`).
- `config/` : `SecurityConfig` (HTTP Basic Auth + CORS) et `OpenApiConfig` (Swagger / OpenAPI).
- `exception/` : `GlobalExceptionHandler`, `ResourceNotFoundException`, `ErrorResponse`.

---

## 2. Technologies utilisées

- **Backend** : Java 17+, Maven, Spring Boot 3.4.3, Spring Web, Spring Validation, Spring Security, Springdoc OpenAPI 2.8.5.
- **Frontend** : React 19, TypeScript, Vite, React Router, Lucide Icons, CSS moderne sur mesure.
- **Interopérabilité & Tests** : Python 3 + `requests`, Postman Collection v2.1, JUnit 5 + `MockMvc`.

---

## 3. Installation & Démarrage

### Prérequis
- **Java JDK 17+** (`JAVA_HOME` configuré vers le JDK 17+)
- **Node.js 18+** et **npm**
- **Python 3.10+** et **pip**

### A. Démarrer le Backend (port `8080`)
Depuis le dossier `backend/` :

```powershell
# Sous Windows PowerShell (si JAVA_HOME pointe vers Java 8, le définir vers JDK 17)
$env:JAVA_HOME = "D:\jdk17"
.\mvnw.cmd spring-boot:run
```

Exécuter les tests d'intégration backend :
```powershell
.\mvnw.cmd test
```

### B. Démarrer le Frontend (port `5173`)
Depuis le dossier `frontend/` :

```powershell
npm.cmd install
npm.cmd run dev
```

L'application est accessible sur `http://localhost:5173`.
*(La configuration centralisée de l'URL backend se trouve dans `frontend/src/config/api.ts`, surchargeable via `VITE_API_BASE_URL`.)*

---

## 4. Authentification & Sécurité

Le backend utilise **Spring Security (HTTP Basic Authentication)** en mode stateless :
- **Routes publiques (`permitAll`)** :
  - `GET /api/produits` et `GET /api/produits/**` (permet la navigation visiteur sans exposer de mot de passe dans le frontend).
  - `/v3/api-docs/**`, `/swagger-ui/**`, `/swagger-ui.html`.
- **Routes protégées (`401 Unauthorized` si absent/invalide)** :
  - `POST /api/produits`
  - `PUT /api/produits/{id}`
  - `DELETE /api/produits/{id}`
  - `GET /api/auth/me`

### Comptes de test & Inscription
| Rôle | Identifiant | Mot de passe | Région | Périmètre |
| :--- | :--- | :--- | :--- | :--- |
| Producteur | `producteur` | `khirbladna2026` | Gabès | Gère ses produits à Gabès |
| Producteur | `oasis_kebili` | `kebili2026` | Kébili | Gère ses produits à Kébili |
| Producteur | `palmeraie_tozeur` | `tozeur2026` | Tozeur | Gère ses produits à Tozeur |
| Producteur | `artisan_tataouine` | `tataouine2026` | Tataouine | Gère ses produits à Tataouine |
| Producteur | `poterie_djerba` | `djerba2026` | Médenine | Gère ses produits à Médenine |
| Producteur | `moulin_gafsa` | `gafsa2026` | Gafsa | Gère ses produits à Gafsa |
| Producteur | `terroir_nabeul` | `nabeul2026` | Nabeul | Gère ses produits à Nabeul |
| Producteur | `rucher_zaghouan` | `zaghouan2026` | Zaghouan | Gère ses produits à Zaghouan |
| Producteur | `huilerie_sfax` | `sfax2026` | Sfax | Gère ses produits à Sfax |
| Producteur | `tissage_kairouan` | `kairouan2026` | Kairouan | Gère ses produits à Kairouan |
| Administrateur | `admin` | `admin2026` | Toutes | Supervise toutes les annonces et les comptes |

Un nouveau producteur peut également créer son propre compte directement depuis `/inscription` (ou l'onglet **Créer un compte** sur `/connexion`), qui appelle `POST /api/auth/register`.

> Liste détaillée et guide de test complet des 11 comptes disponibles dans [`COMPTES_TEST.md`](COMPTES_TEST.md).

> **Note pédagogique** : ces identifiants de démonstration sont configurés dans `SecurityConfig.java` avec `BCryptPasswordEncoder` pour les tests locaux du module. En production, ils seraient gérés en base de données derrière HTTPS.

---

## 5. Endpoints de l'API REST

| Méthode | Endpoint | Description | Codes HTTP |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/produits` | Lister tous les produits | `200` |
| `GET` | `/api/produits/{id}` | Consulter un produit | `200`, `404` |
| `POST` | `/api/produits` | Créer un produit *(Auth)* | `201`, `400`, `401` |
| `PUT` | `/api/produits/{id}` | Modifier un produit *(Auth)* | `200`, `400`, `401`, `404` |
| `DELETE` | `/api/produits/{id}` | Supprimer un produit *(Auth)* | `204`, `401`, `404` |
| `GET` | `/api/produits/recherche?nom=` | Rechercher par nom | `200` |
| `GET` | `/api/produits/region/{region}` | Filtrer par région | `200`, `400` |
| `GET` | `/api/produits/categorie/{categorie}` | Filtrer par catégorie | `200`, `400` |
| `GET` | `/api/produits/mes-produits` | Lister ses annonces (ou toutes si Admin) *(Auth)* | `200`, `401` |
| `GET` | `/api/auth/me` | Vérifier la session *(Auth)* | `200`, `401` |
| `POST` | `/api/auth/register` | Créer un nouveau compte producteur | `201`, `400` |
| `GET` | `/api/auth/comptes` | Lister les comptes inscrits *(Admin)* | `200`, `401`, `403` |

### Documentation Swagger / OpenAPI
- Interface Swagger UI : `http://localhost:8080/swagger-ui/index.html`
- Spécification OpenAPI JSON : `http://localhost:8080/v3/api-docs`

---

## 6. Exécution du Client Python

Depuis le dossier `python-client/` :

```powershell
python -m pip install -r requirements.txt
python client_khir_bladna.py
```

Le script implémente `lister_produits()`, `consulter_produit(id)`, `creer_produit(donnees)`, `modifier_produit(id, donnees)` et `supprimer_produit(id)`, affiche les codes HTTP et réponses JSON, utilise HTTP Basic Auth et démontre la gestion des erreurs (`401` et `404`).

---

## 7. Tests avec Postman

1. Importer [`postman/KhirBladna.postman_collection.json`](postman/KhirBladna.postman_collection.json) dans Postman.
2. Vérifier que le backend tourne sur `http://localhost:8080`.
3. Exécuter les 18 requêtes (ou via **Collection Runner**) pour valider :
   - Le cycle CRUD complet (avec capture automatique de `{{createdId}}`).
   - Les cas d'erreur (`400` corps vide, JSON mal formé, prix/quantité négatifs ; `404` sur `PUT`/`DELETE` inexistant ; `401` sans/mauvais identifiants).
   - La négociation de contenu (`Accept: application/json` → `200` vs `Accept: text/xml` → `406 Not Acceptable`).

Voir le détail complet dans [`docs/scenarios-tests.md`](docs/scenarios-tests.md) et [`docs/architecture.md`](docs/architecture.md).
