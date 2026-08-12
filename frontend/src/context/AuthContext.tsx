import { createContext, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import type { DadosDoUsuarioLogado } from '../types';

interface AuthContextValue {
  user: DadosDoUsuarioLogado | null;
  token: string | null;
  login: (token: string, user: DadosDoUsuarioLogado) => void;
  logout: () => void;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => localStorage.getItem('pei_token'));
  const [user, setUser] = useState<DadosDoUsuarioLogado | null>(() => {
    const raw = localStorage.getItem('pei_user');
    return raw ? JSON.parse(raw) : null;
  });

  useEffect(() => {
    if (token) localStorage.setItem('pei_token', token);
    else localStorage.removeItem('pei_token');
  }, [token]);

  useEffect(() => {
    if (user) localStorage.setItem('pei_user', JSON.stringify(user));
    else localStorage.removeItem('pei_user');
  }, [user]);

  const login = (newToken: string, newUser: DadosDoUsuarioLogado) => {
    setToken(newToken);
    setUser(newUser);
  };

  const logout = () => {
    setToken(null);
    setUser(null);
  };

  const value = useMemo(() => ({ user, token, login, logout }), [user, token]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth deve ser usado dentro de AuthProvider');
  return ctx;
}
