# Scénarios de Tests API (Postman, Swagger UI & Client Python)

URL de base : `http://localhost:8080`
Compte de test producteur : `producteur` / `khirbladna2026` (HTTP Basic Authentication)

---

## 1. Tableau récapitulatif des scénarios Postman

La collection exportée se trouve dans [`postman/KhirBladna.postman_collection.json`](../postman/KhirBladna.postman_collection.json).

| # | Scénario | Méthode & URL | En-têtes clés | Corps éventuel | Code HTTP | Interprétation |
| :-: | :--- | :--- | :--- | :--- | :-: | :--- |
| 01 | Lister la liste initiale | `GET /api/produits` | `Accept: application/json` | — | `200 OK` | Retourne les 8 produits initiaux du terroir tunisien en JSON. |
| 02 | Accès protégé sans identifiants | `POST /api/produits` | `Content-Type: application/json` (sans `Authorization`) | JSON produit valide | `401 Unauthorized` | Spring Security bloque l'opération d'écriture et renvoie un JSON `NON_AUTORISE`. |
| 03 | Accès avec identifiants incorrects | `GET /api/auth/me` | `Authorization: Basic` (mauvais mot de passe) | — | `401 Unauthorized` | Refus d'accès avec identifiants invalides. |
| 04 | Accès avec identifiants valides | `GET /api/auth/me` | `Authorization: Basic` (`producteur:khirbladna2026`) | — | `200 OK` | Authentification confirmée, retourne `username` et `roles`. |
| 05 | Créer un produit | `POST /api/produits` | `Authorization: Basic`, `Content-Type: application/json` | JSON `Grenades de Gabès Bio` | `201 Created` | Ressource créée avec identifiant généré côté serveur (`id`) et en-tête `Location`. |
| 06 | Vérifier la présence dans la liste | `GET /api/produits` | `Accept: application/json` | — | `200 OK` | Le produit créé (`{{createdId}}`) apparaît bien dans le catalogue. |
| 07 | Consulter par identifiant | `GET /api/produits/{{createdId}}` | `Accept: application/json` | — | `200 OK` | Retourne la fiche complète du produit créé. |
| 08 | Rechercher / filtrer | `GET /api/produits/recherche?nom=dattes` | `Accept: application/json` | — | `200 OK` | Retourne uniquement les produits correspondants. |
| 09 | Modifier le produit créé | `PUT /api/produits/{{createdId}}` | `Authorization: Basic`, `Content-Type: application/json` | JSON mis à jour | `200 OK` | Mise à jour persistée et retournée dans le corps JSON. |
| 10 | Supprimer le produit créé | `DELETE /api/produits/{{createdId}}` | `Authorization: Basic` | — | `204 No Content` | Suppression réussie sans corps de réponse. |
| 11 | Vérifier la disparition | `GET /api/produits/{{createdId}}` | `Accept: application/json` | — | `404 Not Found` | Confirme que le produit supprimé n'existe plus (`RESSOURCE_NON_TROUVEE`). |
| 12 | Envoyer un corps vide | `POST /api/produits` | `Authorization: Basic`, `Content-Type: application/json` | *(vide)* | `400 Bad Request` | `HttpMessageNotReadableException` interceptée (`REQUETE_MAL_FORMEE`). |
| 13 | Envoyer un JSON mal formé | `POST /api/produits` | `Authorization: Basic`, `Content-Type: application/json` | `{ "nom": "JSON cassé", ` | `400 Bad Request` | Syntaxe JSON invalide rejetée proprement en JSON. |
| 14 | Envoyer des données invalides | `POST /api/produits` | `Authorization: Basic`, `Content-Type: application/json` | `nom: ""`, `prix: -12`, `quantiteDisponible: -3` | `400 Bad Request` | Bean Validation rejette les contraintes métier (`DONNEES_INVALIDES`) avec le détail des champs. |
| 15 | Modifier un ID inexistant | `PUT /api/produits/99999` | `Authorization: Basic`, `Content-Type: application/json` | JSON produit valide | `404 Not Found` | `ResourceNotFoundException` retournée pour identifiant inexistant. |
| 16 | Supprimer un ID inexistant | `DELETE /api/produits/99999` | `Authorization: Basic` | — | `404 Not Found` | Identifiant introuvable signalé proprement. |
| 17 | Négociation `Accept: application/json` | `GET /api/produits` | `Accept: application/json` | — | `200 OK` | Le format JSON est le format natif supporté par l'API. |
| 18 | Négociation `Accept: text/xml` | `GET /api/produits` | `Accept: text/xml` | — | `406 Not Acceptable` | L'API n'embarque pas de sérialiseur XML (`produces = application/json`), donc Spring rejette `text/xml` avec `406`. |

---

## 2. Vérification Swagger / OpenAPI

1. Ouvrir `http://localhost:8080/swagger-ui/index.html` (sans authentification).
2. Vérifier le titre **API Khir Bladna — Produits Locaux Tunisiens** et la spécification brute sur `http://localhost:8080/v3/api-docs`.
3. Tester une consultation (`GET /api/produits`) directement avec **Try it out**.
4. Cliquer sur **Authorize**, saisir `producteur` / `khirbladna2026`, puis tester une création (`POST /api/produits`) avec **Try it out**.

---

## 3. Déroulement conseillé de la démonstration orale

1. Présenter la problématique de visibilité des producteurs du Sud tunisien (Gabès, Kébili, Matmata, Tataouine).
2. Montrer l'accueil, le catalogue et les filtres dynamiques sur `http://localhost:5173`.
3. Se connecter dans l'espace producteur (`/connexion`), ajouter un produit, modifier son prix/statut puis le supprimer.
4. Exécuter les scénarios Postman (CRUD + `400` + `401` + `404` + `406`).
5. Présenter Swagger UI (`/swagger-ui/index.html`) et exécuter **Try it out**.
6. Lancer `python python-client/client_khir_bladna.py` pour démontrer l'interopérabilité Java ↔ Python.
