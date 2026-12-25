# Comptes Utilisateurs de Test — KHIR BLADNA

Ce fichier regroupe l'ensemble des comptes configurés en mémoire dans Spring Security ([`SecurityConfig.java`](backend/src/main/java/com/khirbladna/api/config/SecurityConfig.java) et [`CompteService.java`](backend/src/main/java/com/khirbladna/api/service/CompteService.java)) afin de faciliter les tests de l'application (Interface Web, Swagger UI, Postman et Client Python).

> **Note pédagogique** : ces identifiants simplifiés en mémoire sont réservés à l'évaluation locale du module SOA et Services Web (mots de passe chiffrés via `BCryptPasswordEncoder` au démarrage).

---

## 1. Comptes Producteurs (`ROLE_PRODUCTEUR`)

Chaque producteur est rattaché à **une seule région** : il consulte et gère uniquement ses propres produits, et ne peut publier/modifier des articles que pour sa région d'appartenance (une tentative sur une autre région renvoie `400 Bad Request`).

| Identifiant (`username`) | Mot de passe | Rôle | Nom du producteur / coopérative | Région | Contact |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `producteur` | `khirbladna2026` | `PRODUCTEUR` | Coopérative Oasis de Gabès | **Gabès** | `+216 75 240 315` |
| `oasis_kebili` | `kebili2026` | `PRODUCTEUR` | Coopérative Oasis El Jemna | **Kébili** | `+216 75 490 120` |
| `palmeraie_tozeur` | `tozeur2026` | `PRODUCTEUR` | Palmeraie Dar El Jérid | **Tozeur** | `+216 76 452 780` |
| `artisan_tataouine` | `tataouine2026` | `PRODUCTEUR` | Atelier Ksar Ouled Soltane | **Tataouine** | `+216 75 861 904` |
| `poterie_djerba` | `djerba2026` | `PRODUCTEUR` | Atelier Guellala Djerba | **Médenine** | `+216 75 654 218` |
| `moulin_gafsa` | `gafsa2026` | `PRODUCTEUR` | Moulin El Oued Gafsa | **Gafsa** | `+216 76 218 530` |
| `terroir_nabeul` | `nabeul2026` | `PRODUCTEUR` | Domaine Cap Bon Nabeul | **Nabeul** | `+216 72 285 410` |
| `rucher_zaghouan` | `zaghouan2026` | `PRODUCTEUR` | Rucher Djebel Zaghouan | **Zaghouan** | `+216 72 675 309` |
| `huilerie_sfax` | `sfax2026` | `PRODUCTEUR` | Huilerie Domaine El Hencha | **Sfax** | `+216 74 830 220` |
| `tissage_kairouan` | `kairouan2026` | `PRODUCTEUR` | Coopérative Tisseuses de Kairouan | **Kairouan** | `+216 77 231 540` |

---

## 2. Compte Administrateur (`ROLE_ADMIN`)

L'administrateur possède **uniquement** le rôle `ADMIN` (il ne crée pas ses propres produits : `POST /api/produits` lui est refusé en `403`). Il supervise l'ensemble des annonces de la plateforme et consulte la liste des comptes inscrits.

| Identifiant (`username`) | Mot de passe | Rôle | Périmètre |
| :--- | :--- | :--- | :--- |
| `admin` | `admin2026` | `ADMIN` | Modération de toutes les annonces (`GET /api/produits/mes-produits`, `PUT`, `DELETE`) et consultation des comptes (`GET /api/auth/comptes`) |

---

## 3. Créer un nouveau compte producteur (Inscription dynamique)

Il est également possible de créer un nouveau compte producteur à la volée :
- **Via l'interface web** : `http://localhost:5173/inscription` (ou bouton **Devenir producteur** sur l'accueil).
- **Via l'API REST / Swagger** : `POST http://localhost:8080/api/auth/register`

Exemple de corps JSON pour `POST /api/auth/register` :
```json
{
  "username": "ferme_matmata",
  "password": "secret2026",
  "nomProducteur": "Ferme Jbel Matmata",
  "region": "Gabès",
  "contactProducteur": "+216 75 244 000"
}
```

---

## 4. Rappel rapide pour les tests API

- **Client Python & Collection Postman** : configurés par défaut avec `producteur` / `khirbladna2026` (région **Gabès**).
- **Swagger UI (`http://localhost:8080/swagger-ui/index.html`)** :
  - Cliquez sur **Authorize** en haut à droite avant de tester `POST`, `PUT`, `DELETE` ou `/api/auth/me`.
  - Pour tester `POST /api/produits` avec l'exemple JSON par défaut (région `Kébili`), connectez-vous avec `oasis_kebili` / `kebili2026` (ou utilisez `producteur` / `khirbladna2026` en mettant `"region": "Gabès"`).
- **Test de refus d'accès (`403 Forbidden`)** :
  - Connecté en tant que `producteur`, appelez `GET /api/auth/comptes` → `403`.
  - Connecté en tant que `oasis_kebili`, tentez de modifier/supprimer le produit `#1` (qui appartient à `producteur`) → `403`.
