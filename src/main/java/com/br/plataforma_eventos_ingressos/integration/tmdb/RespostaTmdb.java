package com.br.plataforma_eventos_ingressos.integration.tmdb;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RespostaTmdb(List<FilmeTmdb> results) {

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record FilmeTmdb(
            Long id,
            String title,
            String overview,
            String poster_path,
            String release_date
    ) {
    }
}
