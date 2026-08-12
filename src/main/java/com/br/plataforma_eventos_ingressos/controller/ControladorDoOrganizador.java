package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.evento.RequisicaoDeCriacaoDeEvento;
import com.br.plataforma_eventos_ingressos.dto.evento.RequisicaoDeEdicaoDeEvento;
import com.br.plataforma_eventos_ingressos.dto.evento.RespostaDeEvento;
import com.br.plataforma_eventos_ingressos.mapper.MapeadorDeEvento;
import com.br.plataforma_eventos_ingressos.security.UsuarioAutenticado;
import com.br.plataforma_eventos_ingressos.service.ServicoDeEvento;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/organizer/events")
@RequiredArgsConstructor
@Tag(name = "Painel do organizador", description = "Criacao, edicao e publicacao de eventos - restrito ao papel ORGANIZER")
public class ControladorDoOrganizador {

    private final ServicoDeEvento servicoDeEvento;
    private final MapeadorDeEvento mapeadorDeEvento;

    @GetMapping
    @Operation(summary = "Lista os eventos criados pelo organizador logado")
    public Page<RespostaDeEvento> listarMeusEventos(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                                      @RequestParam(defaultValue = "0") int page,
                                                      @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size);
        return servicoDeEvento.listarDoOrganizador(usuarioAutenticado.getId(), pageable).map(mapeadorDeEvento::paraResposta);
    }

    @PostMapping
    @Operation(summary = "Cria um novo evento em rascunho (DRAFT)")
    public ResponseEntity<RespostaDeEvento> criar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                                   @Valid @RequestBody RequisicaoDeCriacaoDeEvento requisicao) {
        var evento = servicoDeEvento.criar(usuarioAutenticado.getId(), requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(mapeadorDeEvento.paraResposta(evento));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Edita um evento do proprio organizador")
    public RespostaDeEvento editar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                    @PathVariable UUID id,
                                    @Valid @RequestBody RequisicaoDeEdicaoDeEvento requisicao) {
        var evento = servicoDeEvento.editar(usuarioAutenticado.getId(), id, requisicao);
        return mapeadorDeEvento.paraResposta(evento);
    }

    @PostMapping("/{id}/publish")
    @Operation(summary = "Publica um evento, tornando-o visivel para os clientes")
    public RespostaDeEvento publicar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                      @PathVariable UUID id) {
        var evento = servicoDeEvento.publicar(usuarioAutenticado.getId(), id);
        return mapeadorDeEvento.paraResposta(evento);
    }

    @PostMapping("/{id}/cancel")
    @Operation(summary = "Cancela um evento, invalidando ingressos emitidos e reservas pendentes, com devolucao ao estoque")
    public RespostaDeEvento cancelar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                      @PathVariable UUID id) {
        var evento = servicoDeEvento.cancelar(usuarioAutenticado.getId(), id);
        return mapeadorDeEvento.paraResposta(evento);
    }
}
