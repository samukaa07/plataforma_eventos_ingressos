package com.br.plataforma_eventos_ingressos.dto.reserva;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record RequisicaoDeReserva(
        @NotNull(message = "Evento e obrigatorio") UUID eventoId,
        @NotNull(message = "Quantidade e obrigatoria") @Min(value = 1, message = "Quantidade deve ser maior que zero") Integer quantidade
) {
}
