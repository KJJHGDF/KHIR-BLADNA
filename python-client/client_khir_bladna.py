"""
Client Python d'interopérabilité pour l'API REST Khir Bladna (Spring Boot).
Démontre la consommation d'un service Web Java depuis Python avec Basic Authentication.
"""

import json
import os
from typing import Any, Dict, Optional
import requests
from requests.auth import HTTPBasicAuth

BASE_URL = os.getenv("KHIR_BLADNA_API_URL", "http://localhost:8080/api/produits")
AUTH_USER = os.getenv("KHIR_BLADNA_USER", "producteur")
AUTH_PASS = os.getenv("KHIR_BLADNA_PASS", "khirbladna2026")


def _headers_json() -> Dict[str, str]:
    return {
        "Accept": "application/json",
        "Content-Type": "application/json",
    }


def _afficher_reponse(etape: str, response: requests.Response) -> Any:
    print(f"\n[{etape}] {response.request.method} {response.url}")
    print(f"Code HTTP : {response.status_code} {response.reason}")

    if not response.content:
        print("Corps : (vide)")
        return None

    try:
        data = response.json()
        print("Réponse JSON :")
        print(json.dumps(data, ensure_ascii=False, indent=2))
        return data
    except ValueError:
        print(f"Réponse texte : {response.text}")
        return response.text


def lister_produits() -> Optional[list]:
    """Effectue un GET sur /api/produits."""
    try:
        response = requests.get(BASE_URL, headers={"Accept": "application/json"}, timeout=10)
        return _afficher_reponse("LISTER PRODUITS", response)
    except requests.RequestException as exc:
        print(f"[ERREUR RÉSEAU] Impossible de contacter l'API : {exc}")
        return None


def consulter_produit(produit_id: int) -> Optional[Dict[str, Any]]:
    """Effectue un GET sur /api/produits/{id}."""
    try:
        response = requests.get(
            f"{BASE_URL}/{produit_id}",
            headers={"Accept": "application/json"},
            timeout=10,
        )
        data = _afficher_reponse(f"CONSULTER PRODUIT #{produit_id}", response)
        if response.status_code == 404:
            print(f"-> Erreur métier gérée : produit #{produit_id} introuvable.")
        return data if response.ok else None
    except requests.RequestException as exc:
        print(f"[ERREUR RÉSEAU] Impossible de consulter le produit #{produit_id} : {exc}")
        return None


def creer_produit(donnees: Dict[str, Any], auth: Optional[HTTPBasicAuth] = None) -> Optional[Dict[str, Any]]:
    """Effectue un POST sur /api/produits avec Basic Authentication."""
    credentials = auth if auth is not None else HTTPBasicAuth(AUTH_USER, AUTH_PASS)
    try:
        response = requests.post(
            BASE_URL,
            json=donnees,
            headers=_headers_json(),
            auth=credentials,
            timeout=10,
        )
        data = _afficher_reponse("CRÉER PRODUIT", response)
        if response.status_code == 401:
            print("-> Accès refusé (401 Unauthorized) : identifiants absents ou invalides.")
        elif response.status_code == 400:
            print("-> Validation échouée (400 Bad Request).")
        return data if response.status_code == 201 else None
    except requests.RequestException as exc:
        print(f"[ERREUR RÉSEAU] Échec lors de la création : {exc}")
        return None


def modifier_produit(
    produit_id: int,
    donnees: Dict[str, Any],
    auth: Optional[HTTPBasicAuth] = None,
) -> Optional[Dict[str, Any]]:
    """Effectue un PUT sur /api/produits/{id} avec Basic Authentication."""
    credentials = auth if auth is not None else HTTPBasicAuth(AUTH_USER, AUTH_PASS)
    try:
        response = requests.put(
            f"{BASE_URL}/{produit_id}",
            json=donnees,
            headers=_headers_json(),
            auth=credentials,
            timeout=10,
        )
        data = _afficher_reponse(f"MODIFIER PRODUIT #{produit_id}", response)
        if response.status_code in (400, 401, 404):
            print(f"-> Erreur HTTP {response.status_code} lors de la modification.")
        return data if response.ok else None
    except requests.RequestException as exc:
        print(f"[ERREUR RÉSEAU] Échec lors de la modification : {exc}")
        return None


def supprimer_produit(produit_id: int, auth: Optional[HTTPBasicAuth] = None) -> bool:
    """Effectue un DELETE sur /api/produits/{id} avec Basic Authentication."""
    credentials = auth if auth is not None else HTTPBasicAuth(AUTH_USER, AUTH_PASS)
    try:
        response = requests.delete(
            f"{BASE_URL}/{produit_id}",
            headers={"Accept": "application/json"},
            auth=credentials,
            timeout=10,
        )
        _afficher_reponse(f"SUPPRIMER PRODUIT #{produit_id}", response)
        return response.status_code == 204
    except requests.RequestException as exc:
        print(f"[ERREUR RÉSEAU] Échec lors de la suppression : {exc}")
        return False


def main() -> None:
    print("=== DÉMONSTRATION CLIENT PYTHON — KHIR BLADNA ===")

    # 1. Lister les produits existants
    produits = lister_produits()
    if produits is None:
        print("\nArrêt : assurez-vous que le serveur Spring Boot tourne sur http://localhost:8080.")
        return
    print(f"Total initial de produits : {len(produits)}")

    # 2. Test d'erreur d'authentification (401 Unauthorized)
    print("\n--- Test d'erreur : création avec mauvais identifiants ---")
    nouveau = {
        "nom": "Eau de Rose de Gabès",
        "description": "Hydrolat distillé artisanalement à partir des roses de Gabès.",
        "categorie": "AUTRE",
        "prix": 15.00,
        "unite": "flacon 250ml",
        "quantiteDisponible": 20,
        "region": "Gabès",
        "nomProducteur": "Distillerie El Oasis",
        "contactProducteur": "+216 75 210 990",
        "imageUrl": "",
        "statut": "PUBLIE",
    }
    creer_produit(nouveau, auth=HTTPBasicAuth("producteur", "mauvais_mot_de_passe"))

    # 3. Création authentifiée (201 Created)
    cree = creer_produit(nouveau)
    if not cree or "id" not in cree:
        return
    id_cree = cree["id"]

    # 4. Consultation par ID (200 OK)
    consulter_produit(id_cree)

    # 5. Modification PUT (200 OK)
    donnees_maj = {**cree, "prix": 17.50, "quantiteDisponible": 15}
    donnees_maj.pop("id", None)
    modifier_produit(id_cree, donnees_maj)

    # 6. Suppression DELETE (204 No Content)
    supprime = supprimer_produit(id_cree)
    print(f"\nSuppression confirmée : {supprime}")

    # 7. Consultation d'un identifiant inexistant (404 Not Found)
    consulter_produit(99999)


if __name__ == "__main__":
    main()
