import { describe, it, expect, beforeEach } from 'vitest';
import { renderHook, act } from '@testing-library/react';
import { AuthProvider, useAuth } from './AuthContext';
import type { DadosDoUsuarioLogado } from '../types';

describe('AuthContext', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('deve inicializar sem usuário e sem token', () => {
    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider,
    });

    expect(result.current.user).toBeNull();
    expect(result.current.token).toBeNull();
  });

  it('deve carregar usuário e token do localStorage na inicialização', () => {
    const user: DadosDoUsuarioLogado = {
      id: '1',
      nome: 'João Silva',
      email: 'joao@example.com',
      papel: 'CUSTOMER',
    };

    localStorage.setItem('pei_token', 'fake-token-123');
    localStorage.setItem('pei_user', JSON.stringify(user));

    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider,
    });

    expect(result.current.token).toBe('fake-token-123');
    expect(result.current.user).toEqual(user);
  });

  it('deve fazer login e salvar no localStorage', () => {
    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider,
    });

    const user: DadosDoUsuarioLogado = {
      id: '2',
      nome: 'Maria Santos',
      email: 'maria@example.com',
      papel: 'ORGANIZER',
    };

    act(() => {
      result.current.login('new-token-456', user);
    });

    expect(result.current.token).toBe('new-token-456');
    expect(result.current.user).toEqual(user);
    expect(localStorage.getItem('pei_token')).toBe('new-token-456');
    expect(localStorage.getItem('pei_user')).toBe(JSON.stringify(user));
  });

  it('deve fazer logout e limpar localStorage', () => {
    const user: DadosDoUsuarioLogado = {
      id: '3',
      nome: 'Pedro Oliveira',
      email: 'pedro@example.com',
      papel: 'GATE',
    };

    localStorage.setItem('pei_token', 'token-to-clear');
    localStorage.setItem('pei_user', JSON.stringify(user));

    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider,
    });

    expect(result.current.token).toBe('token-to-clear');
    expect(result.current.user).toEqual(user);

    act(() => {
      result.current.logout();
    });

    expect(result.current.token).toBeNull();
    expect(result.current.user).toBeNull();
    expect(localStorage.getItem('pei_token')).toBeNull();
    expect(localStorage.getItem('pei_user')).toBeNull();
  });

  it('deve atualizar localStorage quando token muda', () => {
    const { result } = renderHook(() => useAuth(), {
      wrapper: AuthProvider,
    });

    const user: DadosDoUsuarioLogado = {
      id: '4',
      nome: 'Ana Costa',
      email: 'ana@example.com',
      papel: 'CUSTOMER',
    };

    act(() => {
      result.current.login('first-token', user);
    });

    expect(localStorage.getItem('pei_token')).toBe('first-token');

    act(() => {
      result.current.login('second-token', user);
    });

    expect(localStorage.getItem('pei_token')).toBe('second-token');
  });

  it('deve lançar erro quando useAuth é usado fora do AuthProvider', () => {
    expect(() => {
      renderHook(() => useAuth());
    }).toThrow('useAuth deve ser usado dentro de AuthProvider');
  });

  it('deve persistir dados entre re-renderizações', () => {
    const user: DadosDoUsuarioLogado = {
      id: '5',
      nome: 'Carlos Lima',
      email: 'carlos@example.com',
      papel: 'ORGANIZER',
    };

    const { result, rerender } = renderHook(() => useAuth(), {
      wrapper: AuthProvider,
    });

    act(() => {
      result.current.login('persistent-token', user);
    });

    rerender();

    expect(result.current.token).toBe('persistent-token');
    expect(result.current.user).toEqual(user);
  });

  it('deve lidar com dados corrompidos no localStorage', () => {
    localStorage.setItem('pei_token', 'valid-token');
    localStorage.setItem('pei_user', 'invalid-json-{');

    expect(() => {
      renderHook(() => useAuth(), {
        wrapper: AuthProvider,
      });
    }).toThrow();
  });
});
