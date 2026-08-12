package com.br.plataforma_eventos_ingressos.dto.catalogo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 * Representa um filme resumido, exatamente como o organizador ve na busca do TMDb.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record FilmeResumido(
        String id,
        String titulo,
        String sinopse,
        String imagemUrl,
        String dataLancamento
) {
}
