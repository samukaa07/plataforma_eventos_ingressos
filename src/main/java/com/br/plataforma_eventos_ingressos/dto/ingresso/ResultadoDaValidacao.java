package com.br.plataforma_eventos_ingressos.dto.ingresso;

/**
 * Motivos possiveis de resultado da validacao na portaria - deixamos explicito
 * para o frontend poder mostrar uma mensagem clara em cada caso.
 */
public enum ResultadoDaValidacao {
    VALIDO,
    INVALIDO,
    JA_UTILIZADO,
    EVENTO_ERRADO
}
