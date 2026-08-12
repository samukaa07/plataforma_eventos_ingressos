package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.ingresso.RespostaDeIngresso;
import com.br.plataforma_eventos_ingressos.dto.ingresso.RespostaDeIngressoCompartilhado;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.security.UsuarioAutenticado;
import com.br.plataforma_eventos_ingressos.service.ServicoDeEvento;
import com.br.plataforma_eventos_ingressos.service.ServicoDeIngresso;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@Tag(name = "Ingressos", description = "Meus ingressos, detalhe e compartilhamento publico via link")
public class ControladorDeIngresso {

    private final ServicoDeIngresso servicoDeIngresso;
    private final ServicoDeEvento servicoDeEvento;

    @Value("${app.frontend.url-base}")
    private String frontendUrlBase;

    @GetMapping("/api/tickets/me")
    @Operation(summary = "Lista os ingressos do cliente logado")
    public List<RespostaDeIngresso> meusIngressos(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado) {
        return servicoDeIngresso.listarDoCliente(usuarioAutenticado.getId()).stream()
                .map(this::paraResposta)
                .toList();
    }

    @GetMapping("/api/tickets/{id}")
    @Operation(summary = "Detalhe de um ingresso do cliente logado")
    public RespostaDeIngresso detalhar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                        @PathVariable UUID id) {
        Ingresso ingresso = servicoDeIngresso.buscarDoCliente(usuarioAutenticado.getId(), id);
        return paraResposta(ingresso);
    }

    @GetMapping("/api/tickets/share/{codigoSeguro}")
    @Operation(summary = "Pagina publica de compartilhamento do ingresso (somente leitura, sem dados sensiveis)")
    public RespostaDeIngressoCompartilhado compartilhado(@PathVariable String codigoSeguro) {
        Ingresso ingresso = servicoDeIngresso.buscarPorCodigoPublico(codigoSeguro);
        Evento evento = servicoDeEvento.buscarPorId(ingresso.getEventoId());
        return new RespostaDeIngressoCompartilhado(
                evento.getTitulo(),
                evento.getDataHora(),
                evento.getLocal(),
                ingresso.getCodigoSeguro(),
                ingresso.getStatus().name()
        );
    }

    private RespostaDeIngresso paraResposta(Ingresso ingresso) {
        Evento evento = servicoDeEvento.buscarPorId(ingresso.getEventoId());
        return new RespostaDeIngresso(
                ingresso.getId(),
                ingresso.getEventoId(),
                evento.getTitulo(),
                evento.getDataHora(),
                evento.getLocal(),
                ingresso.getCodigoSeguro(),
                ingresso.getStatus().name(),
                ingresso.getUsadoEm(),
                frontendUrlBase + "/share/" + ingresso.getCodigoSeguro()
        );
    }
}
