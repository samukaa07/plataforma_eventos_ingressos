import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import Navbar from './Navbar';
import { AuthProvider } from '../context/AuthContext';
import { MemoryRouter } from 'react-router-dom';
import type { DadosDoUsuarioLogado } from '../types';

const mockNavigate = vi.fn();
vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
  };
});

describe('Navbar', () => {
  beforeEach(() => {
    localStorage.clear();
    mockNavigate.mockClear();
  });

  it('deve renderizar o logo e link para eventos', () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText(/ingressoSP/i)).toBeInTheDocument();
    expect(screen.getByText('Eventos')).toBeInTheDocument();
  });

  it('deve mostrar botões de login e criar conta quando não está autenticado', () => {
    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Entrar')).toBeInTheDocument();
    expect(screen.getByText('Criar conta')).toBeInTheDocument();
  });

  it('deve mostrar nome do usuário e botão sair quando autenticado', () => {
    const user: DadosDoUsuarioLogado = {
      id: '1',
      nome: 'João Silva',
      email: 'joao@example.com',
      papel: 'CUSTOMER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText(/João/i)).toBeInTheDocument();
    expect(screen.getByText('Sair')).toBeInTheDocument();
  });

  it('deve mostrar link "Meus ingressos" para usuário CUSTOMER', () => {
    const user: DadosDoUsuarioLogado = {
      id: '1',
      nome: 'Cliente Teste',
      email: 'cliente@example.com',
      papel: 'CUSTOMER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Meus ingressos')).toBeInTheDocument();
  });

  it('deve mostrar link "Painel do organizador" para usuário ORGANIZER', () => {
    const user: DadosDoUsuarioLogado = {
      id: '2',
      nome: 'Organizador Teste',
      email: 'org@example.com',
      papel: 'ORGANIZER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Painel do organizador')).toBeInTheDocument();
  });

  it('deve mostrar link "Portaria" para usuário GATE', () => {
    const user: DadosDoUsuarioLogado = {
      id: '3',
      nome: 'Portaria Teste',
      email: 'gate@example.com',
      papel: 'GATE',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    expect(screen.getByText('Portaria')).toBeInTheDocument();
  });

  it('deve fazer logout e navegar para home ao clicar em Sair', async () => {
    const user: DadosDoUsuarioLogado = {
      id: '1',
      nome: 'João Silva',
      email: 'joao@example.com',
      papel: 'CUSTOMER',
    };

    localStorage.setItem('pei_token', 'fake-token');
    localStorage.setItem('pei_user', JSON.stringify(user));

    render(
      <MemoryRouter>
        <AuthProvider>
          <Navbar />
        </AuthProvider>
      </MemoryRouter>
    );

    const sairButton = screen.getByText('Sair');
    await userEvent.click(sairButton);

    expect(mockNavigate).toHaveBeenCalledWith('/');
    expect(localStorage.getItem('pei_token')).toBeNull();
    expect(localStorage.getItem('pei_user')).toBeNull();
  });
});
