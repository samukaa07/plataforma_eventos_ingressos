package com.br.plataforma_eventos_ingressos.dto.evento;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public record RespostaDeEvento(
        UUID id,
        String titulo,
        String descricao,
        String imagemUrl,
        String local,
        LocalDateTime dataHora,
        Integer capacidade,
        Integer ingressosDisponiveis,
        BigDecimal precoIngresso,
        String status,
        UUID organizadorId
) {
}
