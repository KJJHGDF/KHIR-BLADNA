import React, { createContext, useContext, useState } from 'react';
import { authService } from '../services/authService';
import { AuthSession, InscriptionPayload } from '../types/produit';

interface AuthContextValue {
  session: AuthSession | null;
  isAuthenticated: boolean;
  isAdmin: boolean;
  login: (username: string, password: string) => Promise<AuthSession>;
  register: (payload: InscriptionPayload) => Promise<AuthSession>;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export const AuthProvider: React.FC<{ children: React.ReactNode }> = ({ children }) => {
  const [session, setSession] = useState<AuthSession | null>(() => authService.getStoredSession());

  const login = async (username: string, password: string) => {
    const nextSession = await authService.login(username, password);
    setSession(nextSession);
    return nextSession;
  };

  const register = async (payload: InscriptionPayload) => {
    const nextSession = await authService.register(payload);
    setSession(nextSession);
    return nextSession;
  };

  const logout = () => {
    authService.logout();
    setSession(null);
  };

  const isAdmin = Boolean(session?.roles?.includes('ROLE_ADMIN'));

  return (
    <AuthContext.Provider
      value={{
        session,
        isAuthenticated: Boolean(session?.token),
        isAdmin,
        login,
        register,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
};

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth doit être utilisé à l’intérieur d’un AuthProvider.');
  }
  return ctx;
}
