package com.br.plataforma_eventos_ingressos.dto.reserva;

import jakarta.validation.constraints.NotNull;

public record RequisicaoDePagamento(@NotNull(message = "Informe se o pagamento foi aprovado") Boolean approved) {
}
