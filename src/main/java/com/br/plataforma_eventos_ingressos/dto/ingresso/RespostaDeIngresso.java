package com.br.plataforma_eventos_ingressos.dto.ingresso;

import java.time.LocalDateTime;
import java.util.UUID;

public record RespostaDeIngresso(
        UUID id,
        UUID eventoId,
        String tituloEvento,
        LocalDateTime dataHoraEvento,
        String localEvento,
        String codigoSeguro,
        String status,
        LocalDateTime usadoEm,
        String urlCompartilhamento
) {
}
