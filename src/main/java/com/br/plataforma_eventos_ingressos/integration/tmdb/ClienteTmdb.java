package com.br.plataforma_eventos_ingressos.integration.tmdb;

import com.br.plataforma_eventos_ingressos.dto.catalogo.FilmeResumido;
import com.br.plataforma_eventos_ingressos.exception.IntegracaoExternaException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.List;
import java.util.Objects;

/**
 * Cliente responsavel por conversar com a API do TMDb. Fica isolado aqui para que
 * a chave da API nunca precise trafegar para o frontend - o React so fala com o nosso backend.
 */
@Component
@Slf4j
public class ClienteTmdb {

    private final WebClient webClient;
    private final String apiKey;
    private final String imageBaseUrl;

    public ClienteTmdb(@Value("${tmdb.base-url}") String baseUrl,
                        @Value("${tmdb.api-key}") String apiKey,
                        @Value("${tmdb.image-base-url}") String imageBaseUrl) {
        this.webClient = WebClient.builder().baseUrl(baseUrl).build();
        this.apiKey = apiKey;
        this.imageBaseUrl = imageBaseUrl;
    }

    public List<FilmeResumido> pesquisarFilmes(String termo) {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IntegracaoExternaException("A integracao com o TMDb nao esta configurada (defina TMDB_API_KEY).");
        }

        RespostaTmdb resposta = chamar(uriBuilder -> uriBuilder
                .path("/search/movie")
                .queryParam("query", termo)
                .queryParam("language", "pt-BR")
                .queryParam("api_key", apiKey)
                .build());

        return converter(resposta);
    }

    public List<FilmeResumido> filmesPopulares() {
        if (apiKey == null || apiKey.isBlank()) {
            throw new IntegracaoExternaException("A integracao com o TMDb nao esta configurada (defina TMDB_API_KEY).");
        }

        RespostaTmdb resposta = chamar(uriBuilder -> uriBuilder
                .path("/movie/popular")
                .queryParam("language", "pt-BR")
                .queryParam("api_key", apiKey)
                .build());

        return converter(resposta);
    }

    private RespostaTmdb chamar(java.util.function.Function<org.springframework.web.util.UriBuilder, java.net.URI> uriFn) {
        try {
            return webClient.get()
                    .uri(uriFn)
                    .retrieve()
                    .bodyToMono(RespostaTmdb.class)
                    .timeout(Duration.ofSeconds(5))
                    .block();
        } catch (WebClientResponseException ex) {
            log.warn("TMDb respondeu com erro {}: {}", ex.getStatusCode(), ex.getMessage());
            throw new IntegracaoExternaException("Nao foi possivel consultar o catalogo de filmes no momento.");
        } catch (Exception ex) {
            log.warn("Falha ao chamar TMDb (timeout ou indisponibilidade): {}", ex.getMessage());
            throw new IntegracaoExternaException("O servico de filmes esta indisponivel. Tente novamente em instantes.");
        }
    }

    private List<FilmeResumido> converter(RespostaTmdb resposta) {
        if (resposta == null || resposta.results() == null) {
            return List.of();
        }
        return resposta.results().stream()
                .filter(Objects::nonNull)
                .map(filme -> new FilmeResumido(
                        String.valueOf(filme.id()),
                        filme.title(),
                        filme.overview(),
                        filme.poster_path() != null ? imageBaseUrl + filme.poster_path() : null,
                        filme.release_date()
                ))
                .toList();
    }
}
