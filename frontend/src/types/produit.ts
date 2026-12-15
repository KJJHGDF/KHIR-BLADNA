export type CategorieProduit = 'DATTES' | 'HUILE_OLIVE' | 'ARTISANAT' | 'AUTRE';

export type StatutProduit = 'PUBLIE' | 'INDISPONIBLE';

export interface ProduitLocal {
  id: number;
  nom: string;
  description: string;
  categorie: CategorieProduit;
  prix: number;
  unite: string;
  quantiteDisponible: number;
  region: string;
  nomProducteur: string;
  contactProducteur: string;
  imageUrl?: string | null;
  statut: StatutProduit;
  proprietaire?: string;
}

export interface InscriptionPayload {
  username: string;
  password: string;
  nomProducteur: string;
  region: string;
  contactProducteur: string;
}

export interface CompteProfil {
  username: string;
  nomProducteur: string;
  region: string;
  contactProducteur: string;
  roles: string[];
}

export interface ProduitPayload {
  nom: string;
  description: string;
  categorie: CategorieProduit;
  prix: number;
  unite: string;
  quantiteDisponible: number;
  region: string;
  nomProducteur: string;
  contactProducteur: string;
  imageUrl?: string;
  statut: StatutProduit;
}

export interface ApiErrorBody {
  timestamp?: string;
  status?: number;
  code?: string;
  message?: string;
  details?: string[];
}

export interface AuthSession {
  username: string;
  nomProducteur?: string;
  region?: string;
  contactProducteur?: string;
  roles: string[];
  token: string;
}

export const CATEGORIE_LABELS: Record<CategorieProduit, string> = {
  DATTES: 'Dattes & Oasis',
  HUILE_OLIVE: "Huile d'Olive",
  ARTISANAT: 'Artisanat du Sud',
  AUTRE: 'Saveurs & Terroir',
};

export const CATEGORIES_LIST: CategorieProduit[] = [
  'DATTES',
  'HUILE_OLIVE',
  'ARTISANAT',
  'AUTRE',
];

export const REGIONS_SUGGEREES = [
  'Gabès',
  'Kébili',
  'Tozeur',
  'Tataouine',
  'Médenine',
  'Gafsa',
  'Ariana',
  'Béja',
  'Ben Arous',
  'Bizerte',
  'Jendouba',
  'Kairouan',
  'Kasserine',
  'Kef',
  'Mahdia',
  'Manouba',
  'Monastir',
  'Nabeul',
  'Sfax',
  'Sidi Bouzid',
  'Siliana',
  'Sousse',
  'Tunis',
  'Zaghouan',
];

export function formatPrix(prix: number): string {
  return new Intl.NumberFormat('fr-TN', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  }).format(prix);
}
