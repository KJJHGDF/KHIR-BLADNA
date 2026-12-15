import { ApiErrorBody } from '../types/produit';

export class ApiRequestError extends Error {
  status: number;
  code?: string;
  details?: string[];

  constructor(message: string, status: number, code?: string, details?: string[]) {
    super(message);
    this.name = 'ApiRequestError';
    this.status = status;
    this.code = code;
    this.details = details;
  }
}

export async function apiFetch<T>(
  url: string,
  options: RequestInit = {},
  basicToken?: string
): Promise<T> {
  const headers = new Headers(options.headers || {});
  if (!headers.has('Accept')) {
    headers.set('Accept', 'application/json');
  }
  if (options.body && !headers.has('Content-Type')) {
    headers.set('Content-Type', 'application/json');
  }
  if (basicToken) {
    headers.set('Authorization', `Basic ${basicToken}`);
  }

  let response: Response;
  try {
    response = await fetch(url, { ...options, headers });
  } catch {
    throw new ApiRequestError(
      "Le serveur backend Spring Boot est inaccessible (http://localhost:8080). Vérifiez que l'API est démarrée.",
      0,
      'SERVEUR_INDISPONIBLE'
    );
  }

  if (response.status === 204) {
    return undefined as T;
  }

  const contentType = response.headers.get('Content-Type') || '';
  const isJson = contentType.includes('application/json');

  if (!response.ok) {
    if (isJson) {
      const errorBody = (await response.json()) as ApiErrorBody;
      throw new ApiRequestError(
        errorBody.message || `Erreur HTTP ${response.status}`,
        response.status,
        errorBody.code,
        errorBody.details
      );
    }
    throw new ApiRequestError(
      `Le serveur a retourné une erreur HTTP ${response.status}.`,
      response.status
    );
  }

  if (isJson) {
    return (await response.json()) as T;
  }
  return undefined as T;
}
