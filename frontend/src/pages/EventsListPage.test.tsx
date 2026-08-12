import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, waitFor } from '../test/testUtils';
import userEvent from '@testing-library/user-event';
import EventsListPage from './EventsListPage';
import { EventosApi } from '../api/endpoints';
import type { RespostaDeEvento } from '../types';

vi.mock('../api/endpoints', () => ({
  EventosApi: {
    listarPublicados: vi.fn(),
  },
}));

describe('EventsListPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  const mockEventos: RespostaDeEvento[] = [
    {
      id: '1',
      titulo: 'Show de Rock',
      descricao: 'Banda incrível',
      imagemUrl: 'https://example.com/rock.jpg',
      local: 'Estádio ABC',
      dataHora: '2026-12-31T20:00:00',
      capacidade: 5000,
      ingressosDisponiveis: 1500,
      precoIngresso: 150.0,
      status: 'PUBLISHED',
      organizadorId: 'org-1',
    },
    {
      id: '2',
      titulo: 'Cinema: Duna 3',
      descricao: null,
      imagemUrl: null,
      local: 'Shopping XYZ',
      dataHora: '2027-01-15T19:30:00',
      capacidade: 200,
      ingressosDisponiveis: 0,
      precoIngresso: 40.0,
      status: 'PUBLISHED',
      organizadorId: 'org-2',
    },
  ];

  it('deve renderizar título e descrição da página', () => {
    vi.mocked(EventosApi.listarPublicados).mockResolvedValueOnce({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 0,
      size: 24,
    });

    render(<EventsListPage />);

    expect(screen.getByText('Encontre seu próximo evento')).toBeInTheDocument();
    expect(
      screen.getByText(/Shows e sessões de cinema com ingresso digital/i)
    ).toBeInTheDocument();
  });

  it('deve carregar e exibir lista de eventos', async () => {
    vi.mocked(EventosApi.listarPublicados).mockResolvedValueOnce({
      content: mockEventos,
      totalElements: 2,
      totalPages: 1,
      number: 0,
      size: 24,
    });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText('Show de Rock')).toBeInTheDocument();
      expect(screen.getByText('Cinema: Duna 3')).toBeInTheDocument();
    });

    expect(screen.getByText('Estádio ABC')).toBeInTheDocument();
    expect(screen.getByText('Shopping XYZ')).toBeInTheDocument();
    expect(screen.getByText('1500 disponíveis')).toBeInTheDocument();
    expect(screen.getByText('Esgotado')).toBeInTheDocument();
  });

  it('deve exibir mensagem quando não há eventos', async () => {
    vi.mocked(EventosApi.listarPublicados).mockResolvedValueOnce({
      content: [],
      totalElements: 0,
      totalPages: 0,
      number: 0,
      size: 24,
    });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText(/Nenhum evento publicado encontrado/i)).toBeInTheDocument();
    });
  });

  it('deve exibir erro quando falha ao carregar eventos', async () => {
    vi.mocked(EventosApi.listarPublicados).mockRejectedValueOnce({
      response: { data: { message: 'Erro ao buscar eventos' } },
    });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText('Erro ao buscar eventos')).toBeInTheDocument();
    });
  });

  it('deve buscar eventos por termo de busca', async () => {
    const user = userEvent.setup();

    vi.mocked(EventosApi.listarPublicados)
      .mockResolvedValueOnce({
        content: mockEventos,
        totalElements: 2,
        totalPages: 1,
        number: 0,
        size: 24,
      })
      .mockResolvedValueOnce({
        content: [mockEventos[0]],
        totalElements: 1,
        totalPages: 1,
        number: 0,
        size: 24,
      });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText('Show de Rock')).toBeInTheDocument();
    });

    const searchInput = screen.getByPlaceholderText(/Buscar por título ou local/i);
    await user.type(searchInput, 'Rock');
    await user.click(screen.getByRole('button', { name: /buscar/i }));

    await waitFor(() => {
      expect(EventosApi.listarPublicados).toHaveBeenCalledWith({
        busca: 'Rock',
        size: 24,
      });
    });
  });

  it('deve formatar preços em BRL', async () => {
    vi.mocked(EventosApi.listarPublicados).mockResolvedValueOnce({
      content: mockEventos,
      totalElements: 2,
      totalPages: 1,
      number: 0,
      size: 24,
    });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText(/R\$\s*150,00/)).toBeInTheDocument();
      expect(screen.getByText(/R\$\s*40,00/)).toBeInTheDocument();
    });
  });

  it('deve exibir indicador de carregamento', () => {
    vi.mocked(EventosApi.listarPublicados).mockImplementation(
      () => new Promise((resolve) => setTimeout(resolve, 100))
    );

    render(<EventsListPage />);

    expect(screen.getByText(/Carregando eventos/i)).toBeInTheDocument();
  });

  it('deve ter links para detalhes dos eventos', async () => {
    vi.mocked(EventosApi.listarPublicados).mockResolvedValueOnce({
      content: mockEventos,
      totalElements: 2,
      totalPages: 1,
      number: 0,
      size: 24,
    });

    render(<EventsListPage />);

    await waitFor(() => {
      const rockLink = screen.getByText('Show de Rock').closest('a');
      const dunaLink = screen.getByText('Cinema: Duna 3').closest('a');

      expect(rockLink).toHaveAttribute('href', '/events/1');
      expect(dunaLink).toHaveAttribute('href', '/events/2');
    });
  });

  it('deve exibir fallback para eventos sem imagem', async () => {
    vi.mocked(EventosApi.listarPublicados).mockResolvedValueOnce({
      content: [mockEventos[1]], // Duna 3 não tem imagem
      totalElements: 1,
      totalPages: 1,
      number: 0,
      size: 24,
    });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText('CI')).toBeInTheDocument(); // Iniciais de "Cinema: Duna 3"
    });
  });

  it('deve mostrar termo de busca na mensagem de "nenhum resultado"', async () => {
    const user = userEvent.setup();

    vi.mocked(EventosApi.listarPublicados)
      .mockResolvedValueOnce({
        content: mockEventos,
        totalElements: 2,
        totalPages: 1,
        number: 0,
        size: 24,
      })
      .mockResolvedValueOnce({
        content: [],
        totalElements: 0,
        totalPages: 0,
        number: 0,
        size: 24,
      });

    render(<EventsListPage />);

    await waitFor(() => {
      expect(screen.getByText('Show de Rock')).toBeInTheDocument();
    });

    const searchInput = screen.getByPlaceholderText(/Buscar por título ou local/i);
    await user.type(searchInput, 'termonãoexiste');
    await user.click(screen.getByRole('button', { name: /buscar/i }));

    await waitFor(() => {
      expect(
        screen.getByText(/Nenhum evento publicado encontrado para "termonãoexiste"/i)
      ).toBeInTheDocument();
    });
  });
});
