import { API_ENDPOINTS } from '../config/api';
import { AuthSession, CompteProfil, InscriptionPayload } from '../types/produit';
import { apiFetch } from './apiClient';

const STORAGE_KEY = 'khir_bladna_session';

function encodeBasicToken(username: string, password: string): string {
  const bytes = new TextEncoder().encode(`${username}:${password}`);
  let binary = '';
  bytes.forEach((b) => {
    binary += String.fromCharCode(b);
  });
  return btoa(binary);
}

export const authService = {
  async login(username: string, password: string): Promise<AuthSession> {
    const token = encodeBasicToken(username.trim().toLowerCase(), password);
    const data = await apiFetch<CompteProfil>(
      API_ENDPOINTS.AUTH_ME,
      { method: 'GET' },
      token
    );

    const session: AuthSession = {
      username: data.username,
      nomProducteur: data.nomProducteur,
      region: data.region,
      contactProducteur: data.contactProducteur,
      roles: data.roles,
      token,
    };
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    return session;
  },

  async register(payload: InscriptionPayload): Promise<AuthSession> {
    await apiFetch<CompteProfil>(API_ENDPOINTS.AUTH_REGISTER, {
      method: 'POST',
      body: JSON.stringify(payload),
    });
    return this.login(payload.username, payload.password);
  },

  listerComptes(basicToken: string): Promise<CompteProfil[]> {
    return apiFetch<CompteProfil[]>(API_ENDPOINTS.AUTH_COMPTES, { method: 'GET' }, basicToken);
  },

  getStoredSession(): AuthSession | null {
    try {
      const raw = sessionStorage.getItem(STORAGE_KEY);
      if (!raw) return null;
      return JSON.parse(raw) as AuthSession;
    } catch {
      return null;
    }
  },

  logout(): void {
    sessionStorage.removeItem(STORAGE_KEY);
  },
};
