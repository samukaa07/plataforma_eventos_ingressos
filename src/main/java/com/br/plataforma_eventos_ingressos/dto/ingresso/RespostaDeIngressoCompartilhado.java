package com.br.plataforma_eventos_ingressos.dto.ingresso;

import java.time.LocalDateTime;

/**
 * Dados publicos de um ingresso compartilhado via link. Nunca inclui dados
 * pessoais do cliente, apenas informacoes do evento e do status do ingresso.
 */
public record RespostaDeIngressoCompartilhado(
        String tituloEvento,
        LocalDateTime dataHoraEvento,
        String localEvento,
        String codigoSeguro,
        String status
) {
}
