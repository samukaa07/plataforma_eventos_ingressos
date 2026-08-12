package com.br.plataforma_eventos_ingressos.exception;

import java.time.LocalDateTime;

/**
 * Formato padronizado de erro devolvido pela API, conforme exigido pelo desafio.
 */
public record RespostaDeErro(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
