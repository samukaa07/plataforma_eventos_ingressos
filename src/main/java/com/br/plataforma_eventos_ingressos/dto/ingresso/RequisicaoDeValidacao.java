package com.br.plataforma_eventos_ingressos.dto.ingresso;

import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public record RequisicaoDeValidacao(
        @NotBlank(message = "Codigo e obrigatorio") String code,
        UUID eventId
) {
}
