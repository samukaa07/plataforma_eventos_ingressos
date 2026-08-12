import axios from 'axios';

// Em Docker (nginx): VITE_API_URL é definido como '' e o nginx faz proxy de /api/* para o back-end.
// Em dev local: usa http://localhost:8080.
const baseURL = import.meta.env.VITE_API_URL !== undefined
  ? import.meta.env.VITE_API_URL
  : 'http://localhost:8080';

export const api = axios.create({ baseURL });

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('pei_token');
  if (token) {
    config.headers = config.headers ?? {};
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

export function extractErrorMessage(err: unknown): string {
  if (axios.isAxiosError(err)) {
    const data = err.response?.data as any;
    if (data?.message) return data.message;
    if (data?.erro) return data.erro;
    if (typeof data === 'string') return data;
    if (data?.errors && Array.isArray(data.errors)) {
      return data.errors.map((e: any) => e.message ?? e).join(', ');
    }
    if (err.response?.status === 401) return 'Sessão expirada ou credenciais inválidas.';
    if (err.response?.status === 403) return 'Você não tem permissão para essa ação.';
    if (err.response?.status === 409) return 'Conflito: os dados podem estar desatualizados, tente novamente.';
  }
  return 'Ocorreu um erro inesperado. Tente novamente.';
}
