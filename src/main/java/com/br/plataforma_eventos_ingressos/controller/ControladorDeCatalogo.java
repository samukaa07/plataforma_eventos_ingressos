package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.catalogo.FilmeResumido;
import com.br.plataforma_eventos_ingressos.service.ServicoDeCatalogo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@RequiredArgsConstructor
@Tag(name = "Catalogo TMDb", description = "Pesquisa de filmes usada pelo organizador ao criar eventos")
public class ControladorDeCatalogo {

    private final ServicoDeCatalogo servicoDeCatalogo;

    @GetMapping("/movies")
    @Operation(summary = "Pesquisa filmes no TMDb (ou lista populares se query vazia)")
    public List<FilmeResumido> pesquisarFilmes(@RequestParam(required = false) String query) {
        return servicoDeCatalogo.pesquisar(query);
    }
}
