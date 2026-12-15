import { API_ENDPOINTS } from '../config/api';
import { CategorieProduit, ProduitLocal, ProduitPayload } from '../types/produit';
import { apiFetch } from './apiClient';

export const produitService = {
  listerTous(): Promise<ProduitLocal[]> {
    return apiFetch<ProduitLocal[]>(API_ENDPOINTS.PRODUITS);
  },

  listerMesProduits(basicToken: string): Promise<ProduitLocal[]> {
    return apiFetch<ProduitLocal[]>(API_ENDPOINTS.MES_PRODUITS, { method: 'GET' }, basicToken);
  },

  consulterParId(id: number | string): Promise<ProduitLocal> {
    return apiFetch<ProduitLocal>(`${API_ENDPOINTS.PRODUITS}/${id}`);
  },

  rechercherParNom(nom: string): Promise<ProduitLocal[]> {
    const query = encodeURIComponent(nom.trim());
    return apiFetch<ProduitLocal[]>(`${API_ENDPOINTS.PRODUITS}/recherche?nom=${query}`);
  },

  filtrerParRegion(region: string): Promise<ProduitLocal[]> {
    return apiFetch<ProduitLocal[]>(
      `${API_ENDPOINTS.PRODUITS}/region/${encodeURIComponent(region)}`
    );
  },

  filtrerParCategorie(categorie: CategorieProduit): Promise<ProduitLocal[]> {
    return apiFetch<ProduitLocal[]>(
      `${API_ENDPOINTS.PRODUITS}/categorie/${encodeURIComponent(categorie)}`
    );
  },

  creer(payload: ProduitPayload, basicToken: string): Promise<ProduitLocal> {
    return apiFetch<ProduitLocal>(
      API_ENDPOINTS.PRODUITS,
      {
        method: 'POST',
        body: JSON.stringify(payload),
      },
      basicToken
    );
  },

  modifier(id: number, payload: ProduitPayload, basicToken: string): Promise<ProduitLocal> {
    return apiFetch<ProduitLocal>(
      `${API_ENDPOINTS.PRODUITS}/${id}`,
      {
        method: 'PUT',
        body: JSON.stringify(payload),
      },
      basicToken
    );
  },

  supprimer(id: number, basicToken: string): Promise<void> {
    return apiFetch<void>(
      `${API_ENDPOINTS.PRODUITS}/${id}`,
      {
        method: 'DELETE',
      },
      basicToken
    );
  },
};
