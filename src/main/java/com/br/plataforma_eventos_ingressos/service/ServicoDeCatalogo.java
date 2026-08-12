package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.catalogo.FilmeResumido;
import com.br.plataforma_eventos_ingressos.integration.tmdb.ClienteTmdb;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServicoDeCatalogo {

    private final ClienteTmdb clienteTmdb;

    public List<FilmeResumido> pesquisar(String termoDeBusca) {
        if (termoDeBusca == null || termoDeBusca.isBlank()) {
            return clienteTmdb.filmesPopulares();
        }
        return clienteTmdb.pesquisarFilmes(termoDeBusca);
    }
}
