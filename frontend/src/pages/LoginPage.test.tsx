import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '../test/testUtils';
import userEvent from '@testing-library/user-event';
import LoginPage from './LoginPage';
import { AuthApi } from '../api/endpoints';
import type { RespostaDeLogin } from '../types';

vi.mock('../api/endpoints', () => ({
  AuthApi: {
    login: vi.fn(),
  },
}));

const mockNavigate = vi.fn();
vi.mock('react-router-dom', async () => {
  const actual = await vi.importActual('react-router-dom');
  return {
    ...actual,
    useNavigate: () => mockNavigate,
    useLocation: () => ({ state: null }),
  };
});

describe('LoginPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    localStorage.clear();
  });

  it('deve renderizar o formulário de login', () => {
    render(<LoginPage />);

    expect(screen.getByRole('heading', { name: /entrar/i })).toBeInTheDocument();
    expect(screen.getByPlaceholderText('voce@email.com')).toBeInTheDocument();
    expect(screen.getByPlaceholderText('••••••••')).toBeInTheDocument();
    expect(screen.getByRole('button', { name: /entrar/i })).toBeInTheDocument();
  });

  it('deve mostrar contas de teste (seed)', () => {
    render(<LoginPage />);

    expect(screen.getByText(/Contas de teste/i)).toBeInTheDocument();
    expect(screen.getByText(/organizer@desafio.local/i)).toBeInTheDocument();
    expect(screen.getByText(/cliente1@desafio.local/i)).toBeInTheDocument();
    expect(screen.getByText(/gate@desafio.local/i)).toBeInTheDocument();
  });

  it('deve fazer login com sucesso e navegar para home', async () => {
    const user = userEvent.setup();
    const mockResponse: RespostaDeLogin = {
      token: 'fake-token-123',
      user: {
        id: '1',
        nome: 'João Silva',
        email: 'joao@example.com',
        papel: 'CUSTOMER',
      },
    };

    vi.mocked(AuthApi.login).mockResolvedValueOnce(mockResponse);

    render(<LoginPage />);

    await user.type(screen.getByPlaceholderText('voce@email.com'), 'joao@example.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'senha123');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    await waitFor(() => {
      expect(AuthApi.login).toHaveBeenCalledWith('joao@example.com', 'senha123');
      expect(mockNavigate).toHaveBeenCalledWith('/', { replace: true });
    });
  });

  it('deve exibir erro quando login falha', async () => {
    const user = userEvent.setup();
    vi.mocked(AuthApi.login).mockRejectedValueOnce({
      response: { data: { message: 'Credenciais inválidas' } },
    });

    render(<LoginPage />);

    await user.type(screen.getByPlaceholderText('voce@email.com'), 'wrong@example.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'wrongpass');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    await waitFor(() => {
      expect(screen.getByText('Credenciais inválidas')).toBeInTheDocument();
    });
  });

  it('deve mostrar estado de carregamento durante login', async () => {
    const user = userEvent.setup();
    vi.mocked(AuthApi.login).mockImplementation(
      () => new Promise((resolve) => setTimeout(resolve, 100))
    );

    render(<LoginPage />);

    await user.type(screen.getByPlaceholderText('voce@email.com'), 'test@example.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'password');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    expect(screen.getByRole('button', { name: /entrando/i })).toBeDisabled();
  });

  it('deve ter link para página de cadastro', () => {
    render(<LoginPage />);

    const linkCadastro = screen.getByText(/Cadastre-se como cliente/i);
    expect(linkCadastro).toBeInTheDocument();
    expect(linkCadastro.closest('a')).toHaveAttribute('href', '/register');
  });

  it('deve validar campos obrigatórios (HTML5)', () => {
    render(<LoginPage />);

    const emailInput = screen.getByPlaceholderText('voce@email.com');
    const senhaInput = screen.getByPlaceholderText('••••••••');

    expect(emailInput).toHaveAttribute('required');
    expect(emailInput).toHaveAttribute('type', 'email');
    expect(senhaInput).toHaveAttribute('required');
    expect(senhaInput).toHaveAttribute('type', 'password');
  });

  it('deve limpar erro ao tentar novo login', async () => {
    const user = userEvent.setup();

    // Primeiro login falha
    vi.mocked(AuthApi.login).mockRejectedValueOnce({
      response: { data: { message: 'Erro na primeira tentativa' } },
    });

    render(<LoginPage />);

    await user.type(screen.getByPlaceholderText('voce@email.com'), 'test@example.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'wrong');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    await waitFor(() => {
      expect(screen.getByText('Erro na primeira tentativa')).toBeInTheDocument();
    });

    // Segundo login bem-sucedido
    vi.mocked(AuthApi.login).mockResolvedValueOnce({
      token: 'new-token',
      user: {
        id: '2',
        nome: 'Maria',
        email: 'maria@example.com',
        papel: 'CUSTOMER',
      },
    });

    await user.clear(screen.getByPlaceholderText('voce@email.com'));
    await user.clear(screen.getByPlaceholderText('••••••••'));
    await user.type(screen.getByPlaceholderText('voce@email.com'), 'maria@example.com');
    await user.type(screen.getByPlaceholderText('••••••••'), 'correct');
    await user.click(screen.getByRole('button', { name: /entrar/i }));

    await waitFor(() => {
      expect(screen.queryByText('Erro na primeira tentativa')).not.toBeInTheDocument();
    });
  });
});
