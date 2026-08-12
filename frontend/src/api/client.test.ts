import { describe, it, expect, beforeEach, vi } from 'vitest';
import axios from 'axios';
import { api, extractErrorMessage } from './client';

describe('API Client', () => {
    beforeEach(() => {
        localStorage.clear();
    });

    it('deve adicionar token JWT ao cabeçalho quando presente', async () => {
        localStorage.setItem('pei_token', 'test-token-123');

        const handler = api.interceptors.request.handlers![0]!.fulfilled!;

        const config = await Promise.resolve(
            handler({
                headers: {},
            } as any)
        );

        expect(config.headers.Authorization).toBe('Bearer test-token-123');
    });

    it('não deve adicionar cabeçalho Authorization quando não há token', async () => {
        const handler = api.interceptors.request.handlers![0]!.fulfilled!;

        const config = await Promise.resolve(
            handler({
                headers: {},
            } as any)
        );

        expect(config.headers.Authorization).toBeUndefined();
    });

    it('deve preservar headers existentes ao adicionar token', async () => {
        localStorage.setItem('pei_token', 'test-token-456');

        const handler = api.interceptors.request.handlers![0]!.fulfilled!;

        const config = await Promise.resolve(
            handler({
                headers: {
                    'Content-Type': 'application/json',
                },
            } as any)
        );

        expect(config.headers.Authorization).toBe('Bearer test-token-456');
        expect(config.headers['Content-Type']).toBe('application/json');
    });
});

describe('extractErrorMessage', () => {
    it('deve extrair mensagem de erro de response.data.message', () => {
        const error = {
            isAxiosError: true,
            response: {
                data: { message: 'Usuário não encontrado' },
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe('Usuário não encontrado');
    });

    it('deve extrair mensagem de erro de response.data.erro', () => {
        const error = {
            isAxiosError: true,
            response: {
                data: { erro: 'Credenciais inválidas' },
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe('Credenciais inválidas');
    });

    it('deve retornar mensagem padrão para erro 401', () => {
        const error = {
            isAxiosError: true,
            response: {
                status: 401,
                data: {},
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe(
            'Sessão expirada ou credenciais inválidas.'
        );
    });

    it('deve retornar mensagem padrão para erro 403', () => {
        const error = {
            isAxiosError: true,
            response: {
                status: 403,
                data: {},
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe(
            'Você não tem permissão para essa ação.'
        );
    });

    it('deve retornar mensagem padrão para erro 409', () => {
        const error = {
            isAxiosError: true,
            response: {
                status: 409,
                data: {},
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe(
            'Conflito: os dados podem estar desatualizados, tente novamente.'
        );
    });

    it('deve concatenar múltiplos erros de validação', () => {
        const error = {
            isAxiosError: true,
            response: {
                data: {
                    errors: [
                        { message: 'E-mail é obrigatório' },
                        { message: 'Senha muito curta' },
                    ],
                },
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe(
            'E-mail é obrigatório, Senha muito curta'
        );
    });

    it('deve retornar string diretamente quando data é string', () => {
        const error = {
            isAxiosError: true,
            response: {
                data: 'Erro direto como string',
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe('Erro direto como string');
    });

    it('deve retornar mensagem genérica para erro não-Axios', () => {
        const error = new Error('Erro de rede');

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(false);

        expect(extractErrorMessage(error)).toBe(
            'Ocorreu um erro inesperado. Tente novamente.'
        );
    });

    it('deve retornar mensagem genérica quando não consegue extrair erro', () => {
        const error = {
            isAxiosError: true,
            response: {
                data: null,
            },
        };

        vi.spyOn(axios, 'isAxiosError').mockReturnValue(true);

        expect(extractErrorMessage(error)).toBe(
            'Ocorreu um erro inesperado. Tente novamente.'
        );
    });
});