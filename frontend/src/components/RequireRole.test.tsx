import { describe, it, expect, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import RequireRole from './RequireRole';
import { AuthProvider } from '../context/AuthContext';
import { MemoryRouter, Route, Routes } from 'react-router-dom';
import type { DadosDoUsuarioLogado } from '../types';

describe('RequireRole', () => {
  beforeEach(() => {
    localStorage.clear();
  });

  it('deve redirecionar para login quando não há usuário autenticado', () => {
    render(
      <MemoryRouter initialEntries={['/protected']}>
        <AuthProvider>
          <Routes>
            <Route path="/login" element={<div>Login Page</div>} />
            <Route
              path="/protected"
              element={
                <RequireRole role="CUSTOMER">
                  <div>Protected Content</div>
                </RequireRole>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Login Page')).toBeInTheDocument();
    expect(screen.queryByText('Protected Content')).not.toBeInTheDocument();
  });

  it('deve renderizar o conteúdo quando usuário tem o papel correto', () => {
    const user: DadosDoUsuarioLogado = {
      id: '1',
      nome: 'Cliente Teste',
      email: 'cliente@example.com',
      papel: 'CUSTOMER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter initialEntries={['/customer-area']}>
        <AuthProvider>
          <Routes>
            <Route path="/" element={<div>Home</div>} />
            <Route
              path="/customer-area"
              element={
                <RequireRole role="CUSTOMER">
                  <div>Customer Area Content</div>
                </RequireRole>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Customer Area Content')).toBeInTheDocument();
  });

  it('deve redirecionar para home quando usuário tem papel diferente', () => {
    const user: DadosDoUsuarioLogado = {
      id: '2',
      nome: 'Organizador Teste',
      email: 'org@example.com',
      papel: 'ORGANIZER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter initialEntries={['/customer-area']}>
        <AuthProvider>
          <Routes>
            <Route path="/" element={<div>Home Page</div>} />
            <Route
              path="/customer-area"
              element={
                <RequireRole role="CUSTOMER">
                  <div>Customer Area Content</div>
                </RequireRole>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Home Page')).toBeInTheDocument();
    expect(screen.queryByText('Customer Area Content')).not.toBeInTheDocument();
  });

  it('deve permitir acesso de ORGANIZER a área de organizador', () => {
    const user: DadosDoUsuarioLogado = {
      id: '2',
      nome: 'Organizador Teste',
      email: 'org@example.com',
      papel: 'ORGANIZER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter initialEntries={['/organizer']}>
        <AuthProvider>
          <Routes>
            <Route path="/" element={<div>Home</div>} />
            <Route
              path="/organizer"
              element={
                <RequireRole role="ORGANIZER">
                  <div>Organizer Dashboard</div>
                </RequireRole>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Organizer Dashboard')).toBeInTheDocument();
  });

  it('deve permitir acesso de GATE a área da portaria', () => {
    const user: DadosDoUsuarioLogado = {
      id: '3',
      nome: 'Portaria Teste',
      email: 'gate@example.com',
      papel: 'GATE',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter initialEntries={['/gate']}>
        <AuthProvider>
          <Routes>
            <Route path="/" element={<div>Home</div>} />
            <Route
              path="/gate"
              element={
                <RequireRole role="GATE">
                  <div>Gate Validation</div>
                </RequireRole>
              }
            />
          </Routes>
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Gate Validation')).toBeInTheDocument();
  });
});
