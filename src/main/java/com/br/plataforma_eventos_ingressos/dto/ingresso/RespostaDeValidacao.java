package com.br.plataforma_eventos_ingressos.dto.ingresso;

public record RespostaDeValidacao(
        ResultadoDaValidacao resultado,
        String mensagem,
        String tituloEvento
) {
}
