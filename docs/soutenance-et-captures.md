# Guide des Livrables, Captures d'Écran & Soutenance Orale — KHIR BLADNA

Ce document récapitule tous les livrables exigés par le cahier des charges du module **SOA et Services Web** et vous guide étape par étape pour réaliser les captures d'écran et réussir la démonstration orale.

---

## 1. État de conformité des livrables attendus

| Livrable exigé | Emplacement dans le projet | Statut |
| :--- | :--- | :--- |
| Projet Spring Boot complet (`pom.xml`, couches `model`, `repository`, `service`, `controller`, `config`, `exception`) | `backend/` (`pom.xml`, `mvnw.cmd`, `src/main/java/com/khirbladna/api/`) | Prêt |
| Client Python fonctionnel (`requests`, CRUD + Basic Auth + erreurs) | `python-client/client_khir_bladna.py` | Prêt |
| Collection Postman exportée (18 scénarios de test) | `postman/KhirBladna.postman_collection.json` | Prêt |
| Documentation technique & scénarios de test | `docs/architecture.md`, `docs/scenarios-tests.md`, `README.md` | Prêt |
| Interface Web complémentaire React TypeScript | `frontend/` (`http://localhost:5173/`) | Prêt |
| Captures d'écran (CRUD, erreurs, Swagger UI, authentification) | À enregistrer dans `docs/captures/` *(voir checklist §2)* | À capturer |
| Démonstration orale & justification des choix de conception | Plan détaillé dans ce document *(§3 et §4)* | Prêt |

---

## 2. Checklist des captures d'écran à réaliser (`docs/captures/`)

Démarrez d'abord les deux serveurs :
- Backend : `cd backend` puis `$env:JAVA_HOME = "D:\jdk17"; .\mvnw.cmd spring-boot:run`
- Frontend : `cd frontend` puis `npm.cmd run dev`

### A. Captures Postman (importer `postman/KhirBladna.postman_collection.json`)
1. **`01-postman-crud-get-list.png`** : Requête `01 - Lister la liste initiale des produits` → code `200 OK` + tableau JSON des 16 produits.
2. **`02-postman-crud-post-create.png`** : Requête `05 - Créer un produit local` (onglet Authorization Basic Auth `producteur` / `khirbladna2026`, Body JSON) → code `201 Created` avec l'identifiant généré côté serveur et l'en-tête `Location`.
3. **`03-postman-crud-put-update.png`** : Requête `09 - Modifier le produit créé` → code `200 OK` avec les valeurs mises à jour.
4. **`04-postman-crud-delete.png`** : Requête `10 - Supprimer le produit créé` → code `204 No Content`.
5. **`05-postman-erreur-401-sans-auth.png`** : Requête `02 - Accès protégé sans identifiants` → code `401 Unauthorized` et corps JSON `NON_AUTORISE`.
6. **`06-postman-erreur-400-donnees-invalides.png`** : Requête `14 - Données invalides (prix négatif et nom vide)` (ou `13 - JSON mal formé`) → code `400 Bad Request` avec le détail JSON des erreurs.
7. **`07-postman-erreur-404-inexistant.png`** : Requête `15` ou `16` (sur `/api/produits/99999`) → code `404 Not Found` (`RESSOURCE_NON_TROUVEE`).
8. **`08-postman-accept-text-xml-406.png`** : Requête `18 - Négociation Accept: text/xml` → code `406 Not Acceptable`.

### B. Captures Swagger UI (`http://localhost:8080/swagger-ui/index.html`)
9. **`09-swagger-overview.png`** : Vue générale de Swagger UI montrant le titre **API Khir Bladna — Produits Locaux Tunisiens**, les endpoints `Produits Locaux` et `Authentification & Comptes`, et le bouton **Authorize** (accessible sans connexion).
10. **`10-swagger-try-it-out.png`** : Résultat d'un **Try it out** sur `GET /api/produits/{id}` (`200 OK`) et d'une création `POST /api/produits` (`201 Created`) après authentification via **Authorize**.

### C. Capture Client Python (`python-client/client_khir_bladna.py`)
11. **`11-python-client-execution.png`** : Capture du terminal PowerShell après exécution de `python client_khir_bladna.py` montrant les codes HTTP `200`, `401` (erreur gérée), `201`, `200`, `204` et `404`.

### D. Captures Interface Web (`http://localhost:5173/`)
12. **`12-web-accueil-catalogue.png`** : Page d'accueil ou catalogue avec recherche/filtres par région et catégorie.
13. **`13-web-connexion-dashboard.png`** : Page de connexion/inscription et tableau de bord producteur (ou supervision administrateur).

---

## 3. Trame de démonstration orale (6 minutes)

1. **Contexte & Problématique (45 s)**
   - Présenter **Khir Bladna** : centraliser l'offre des petits producteurs et artisans tunisiens (dattes de Kébili/Tozeur, huile d'olive de Matmata/Sfax, artisanat de Tataouine/Guellala/Kairouan, henné et grenades de Gabès) et faciliter leur visibilité.
2. **Architecture SOA en couches (1 min)**
   - Expliquer le découplage : Backend RESTful Spring Boot (port `8080`) consommé indépendamment par trois clients (React TypeScript, Python `requests`, Postman/Swagger).
   - Montrer les packages : `model`, `repository`, `service`, `controller`, `config`, `exception`.
3. **Démonstration Interface Web (1 min 30)**
   - Ouvrir `http://localhost:5173/` → montrer la vitrine, filtrer le catalogue par région (`Gabès`) ou catégorie (`DATTES`), ouvrir une fiche produit.
   - Se connecter en tant que `producteur` (`khirbladna2026`), créer un produit (en montrant que la région est rattachée à son gouvernorat), le modifier puis le supprimer.
   - Montrer brièvement l'espace `admin` (`admin2026`) qui supervise toutes les annonces et consulte les comptes inscrits sans être lui-même producteur.
4. **Swagger UI & OpenAPI (1 min)**
   - Ouvrir `http://localhost:8080/swagger-ui/index.html` et `/v3/api-docs` sans authentification.
   - Exécuter **Try it out** sur `GET /api/produits` (`200`), puis s'authentifier via **Authorize** pour exécuter `POST /api/produits` (`201`).
5. **Tests Postman — Cas nominaux & cas d'erreur (1 min)**
   - Montrer `401` sans identifiants, `400` sur prix négatif ou JSON mal formé, `404` sur ID inexistant, et `406 Not Acceptable` avec `Accept: text/xml`.
6. **Client Python — Interopérabilité (45 s)**
   - Exécuter `python python-client/client_khir_bladna.py` dans le terminal pour démontrer la consommation du service Java depuis Python avec `requests` et `HTTPBasicAuth`.

---

## 4. Réponses clés pour les questions du jury / professeur

- **Pourquoi avoir choisi `ConcurrentHashMap` et `AtomicLong` pour le stockage en mémoire ?**
  - Conformément au cahier des charges, aucune base de données n'est imposée ; `ConcurrentHashMap` + `AtomicLong` assurent la sécurité face aux accès concurrents et la génération d'identifiants uniques côté serveur, tout en isolant l'accès dans la couche `repository/` pour pouvoir migrer vers JPA/PostgreSQL sans modifier les contrôleurs.
- **Pourquoi l'Option A dans Spring Security (`GET` catalogue public, `POST/PUT/DELETE` et `/api/auth/me` protégés) ?**
  - Cela permet au visiteur public de consulter la vitrine React sans jamais embarquer ou exposer de mot de passe dans le code frontend, tout en protégeant strictement toutes les mutations et la gestion des comptes par HTTP Basic (`401 Unauthorized` si absent/invalide, `403 Forbidden` si un producteur tente de modifier le produit d'un autre ou d'accéder à la liste admin).
- **Pourquoi `Accept: text/xml` renvoie-t-il `406 Not Acceptable` ?**
  - Nos contrôleurs déclarent `produces = MediaType.APPLICATION_JSON_VALUE` et le projet n'inclut pas `jackson-dataformat-xml`. Lors de la négociation de contenu HTTP, Spring Boot indique proprement au client que le format XML demandé n'est pas supporté (`406`).
- **Quelle est la différence entre `401 Unauthorized` et `403 Forbidden` dans votre API ?**
  - `401` signifie que le client n'est pas authentifié (en-tête `Authorization` absent ou mot de passe faux). `403` signifie que le client est bien authentifié, mais qu'il n'a pas les droits pour cette action (ex. un `PRODUCTEUR` qui appelle `GET /api/auth/comptes` réservé à `ADMIN`, ou tente de modifier le produit d'un autre producteur).
- **Pourquoi un producteur ne peut-il créer des articles que dans sa propre région ?**
  - Chaque compte producteur représente une exploitation ou coopérative située dans un gouvernorat précis (`CompteProducteur.region`). La couche `ProduitService` vérifie cette cohérence (`400 Bad Request` en cas d'écart), tandis que l'administrateur supervise globalement toutes les régions.
