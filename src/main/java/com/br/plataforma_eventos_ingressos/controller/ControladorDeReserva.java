package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.reserva.RequisicaoDePagamento;
import com.br.plataforma_eventos_ingressos.dto.reserva.RequisicaoDeReserva;
import com.br.plataforma_eventos_ingressos.dto.reserva.RespostaDeReserva;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.security.UsuarioAutenticado;
import com.br.plataforma_eventos_ingressos.service.ServicoDeEvento;
import com.br.plataforma_eventos_ingressos.service.ServicoDePagamento;
import com.br.plataforma_eventos_ingressos.service.ServicoDeReserva;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservas", description = "Criacao de reservas e pagamento simulado - restrito ao papel CUSTOMER")
public class ControladorDeReserva {

    private final ServicoDeReserva servicoDeReserva;
    private final ServicoDeEvento servicoDeEvento;
    private final ServicoDePagamento servicoDePagamento;

    @PostMapping
    @Operation(summary = "Cria uma reserva de ingressos para um evento publicado")
    public ResponseEntity<RespostaDeReserva> criar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                                    @Valid @RequestBody RequisicaoDeReserva requisicao) {
        Reserva reserva = servicoDeReserva.criar(usuarioAutenticado.getId(), requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(paraResposta(reserva));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta o status de uma reserva do cliente logado")
    public RespostaDeReserva buscar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                     @PathVariable UUID id) {
        Reserva reserva = servicoDeReserva.buscarDoCliente(usuarioAutenticado.getId(), id);
        return paraResposta(reserva);
    }

    @PostMapping("/{id}/payment")
    @Operation(summary = "Simula o pagamento da reserva (approved=true/false)")
    public ResponseEntity<Map<String, Object>> pagar(@AuthenticationPrincipal UsuarioAutenticado usuarioAutenticado,
                                                       @PathVariable UUID id,
                                                       @Valid @RequestBody RequisicaoDePagamento requisicao) {
        var ingressos = servicoDePagamento.processar(usuarioAutenticado.getId(), id, requisicao.approved());

        if (requisicao.approved()) {
            return ResponseEntity.ok(Map.of(
                    "status", "CONFIRMED",
                    "mensagem", "Pagamento aprovado! Seus ingressos ja estao disponiveis.",
                    "quantidadeIngressos", ingressos.size()
            ));
        }
        return ResponseEntity.ok(Map.of(
                "status", "PAYMENT_FAILED",
                "mensagem", "Pagamento recusado. O estoque foi devolvido e voce pode tentar novamente."
        ));
    }

    private RespostaDeReserva paraResposta(Reserva reserva) {
        Evento evento = servicoDeEvento.buscarPorId(reserva.getEventoId());
        return new RespostaDeReserva(
                reserva.getId(),
                reserva.getEventoId(),
                evento.getTitulo(),
                reserva.getQuantidade(),
                reserva.getValorTotal(),
                reserva.getStatus().name(),
                reserva.getExpiraEm()
        );
    }
}
