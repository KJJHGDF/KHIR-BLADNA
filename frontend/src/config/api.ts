export const API_BASE_URL =
  import.meta.env.VITE_API_BASE_URL?.replace(/\/+$/, '') || 'http://localhost:8080';

export const API_ENDPOINTS = {
  PRODUITS: `${API_BASE_URL}/api/produits`,
  MES_PRODUITS: `${API_BASE_URL}/api/produits/mes-produits`,
  AUTH_ME: `${API_BASE_URL}/api/auth/me`,
  AUTH_REGISTER: `${API_BASE_URL}/api/auth/register`,
  AUTH_COMPTES: `${API_BASE_URL}/api/auth/comptes`,
  SWAGGER_UI: `${API_BASE_URL}/swagger-ui/index.html`,
  OPENAPI_DOCS: `${API_BASE_URL}/v3/api-docs`,
};
