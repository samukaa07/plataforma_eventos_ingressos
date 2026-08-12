package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.evento.RespostaDeEvento;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.mapper.MapeadorDeEvento;
import com.br.plataforma_eventos_ingressos.service.ServicoDeEvento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/events")
@RequiredArgsConstructor
@Tag(name = "Eventos publicos", description = "Listagem e busca de eventos publicados, visiveis a qualquer visitante")
public class ControladorDeEvento {

    private final ServicoDeEvento servicoDeEvento;
    private final MapeadorDeEvento mapeadorDeEvento;

    @GetMapping
    @Operation(summary = "Lista/pesquisa eventos publicados, com filtro por texto e periodo")
    public Page<RespostaDeEvento> listar(@RequestParam(required = false) String busca,
                                          @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
                                          @RequestParam(required = false) @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "12") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return servicoDeEvento.listarPublicados(busca, dataInicio, dataFim, pageable).map(mapeadorDeEvento::paraResposta);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Detalhe de um evento publicado")
    public RespostaDeEvento detalhar(@PathVariable UUID id) {
        Evento evento = servicoDeEvento.buscarPorId(id);
        return mapeadorDeEvento.paraResposta(evento);
    }
}
