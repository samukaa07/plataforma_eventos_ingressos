package com.br.plataforma_eventos_ingressos.dto.reserva;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record RespostaDeReserva(
        UUID id,
        UUID eventoId,
        String tituloEvento,
        Integer quantidade,
        BigDecimal valorTotal,
        String status,
        LocalDateTime expiraEm
) {
}
