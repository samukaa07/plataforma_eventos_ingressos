import { api } from './client';
import type {
  RespostaDeLogin,
  RespostaDeEvento,
  FilmeResumido,
  RespostaDeReserva,
  RespostaDeIngresso,
  RespostaDeIngressoCompartilhado,
  RespostaDeValidacao,
} from '../types';

interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export const AuthApi = {
  login: (email: string, senha: string) =>
    api.post<RespostaDeLogin>('/api/auth/login', { email, senha }).then((r) => r.data),
  register: (nome: string, email: string, senha: string) =>
    api.post<RespostaDeLogin>('/api/auth/register', { nome, email, senha }).then((r) => r.data),
};

export const EventosApi = {
  listarPublicados: (params: { busca?: string; page?: number; size?: number }) =>
    api.get<Page<RespostaDeEvento>>('/api/events', { params }).then((r) => r.data),
  detalhar: (id: string) => api.get<RespostaDeEvento>(`/api/events/${id}`).then((r) => r.data),
};

export const CatalogoApi = {
  pesquisarFilmes: (query: string) =>
    api.get<FilmeResumido[]>('/api/catalog/movies', { params: { query } }).then((r) => r.data),
};

export const OrganizadorApi = {
  meusEventos: (params: { page?: number; size?: number }) =>
    api.get<Page<RespostaDeEvento>>('/api/organizer/events', { params }).then((r) => r.data),
  criar: (payload: Record<string, unknown>) =>
    api.post<RespostaDeEvento>('/api/organizer/events', payload).then((r) => r.data),
  editar: (id: string, payload: Record<string, unknown>) =>
    api.put<RespostaDeEvento>(`/api/organizer/events/${id}`, payload).then((r) => r.data),
  publicar: (id: string) => api.post<RespostaDeEvento>(`/api/organizer/events/${id}/publish`).then((r) => r.data),
  cancelar: (id: string) => api.post<RespostaDeEvento>(`/api/organizer/events/${id}/cancel`).then((r) => r.data),
};

export const ReservasApi = {
  criar: (eventoId: string, quantidade: number) =>
    api.post<RespostaDeReserva>('/api/reservations', { eventoId, quantidade }).then((r) => r.data),
  buscar: (id: string) => api.get<RespostaDeReserva>(`/api/reservations/${id}`).then((r) => r.data),
  pagar: (id: string, approved: boolean) =>
    api.post(`/api/reservations/${id}/payment`, { approved }).then((r) => r.data),
};

export const IngressosApi = {
  meusIngressos: () => api.get<RespostaDeIngresso[]>('/api/tickets/me').then((r) => r.data),
  detalhar: (id: string) => api.get<RespostaDeIngresso>(`/api/tickets/${id}`).then((r) => r.data),
  compartilhado: (codigo: string) =>
    api.get<RespostaDeIngressoCompartilhado>(`/api/tickets/share/${codigo}`).then((r) => r.data),
};

export const PortariaApi = {
  validar: (code: string, eventId?: string) =>
    api.post<RespostaDeValidacao>('/api/gate/tickets/validate', { code, eventId }).then((r) => r.data),
};
