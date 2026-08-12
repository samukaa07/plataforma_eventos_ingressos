package com.br.plataforma_eventos_ingressos.dto.evento;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record RequisicaoDeCriacaoDeEvento(
        @NotBlank(message = "Titulo e obrigatorio") String titulo,
        String descricao,
        String imagemUrl,
        String idExterno,
        @NotNull(message = "Data e obrigatoria") @Future(message = "A data do evento deve ser futura") LocalDateTime dataHora,
        @NotBlank(message = "Local e obrigatorio") String local,
        @NotNull(message = "Capacidade e obrigatoria") @Min(value = 1, message = "Capacidade deve ser maior que zero") Integer capacidade,
        @NotNull(message = "Preco e obrigatorio") @DecimalMin(value = "0.0", message = "Preco nao pode ser negativo") BigDecimal precoIngresso
) {
}
