package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.reserva.RequisicaoDeReserva;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusEvento;
import com.br.plataforma_eventos_ingressos.entity.StatusReserva;
import com.br.plataforma_eventos_ingressos.exception.AcessoNegadoException;
import com.br.plataforma_eventos_ingressos.exception.RecursoNaoEncontradoException;
import com.br.plataforma_eventos_ingressos.exception.RegraDeNegocioException;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Cuida da criacao de reservas e, principalmente, do controle de estoque.
 *
 * Decisao tecnica: em vez de ler "availableTickets" e decrementar em memoria (o que abriria
 * uma janela de corrida entre duas requisicoes concorrentes), usamos um UPDATE condicional
 * direto no banco (ver EventoRepository#decrementarEstoqueAtomico). O banco so aplica a
 * atualizacao se ainda houver estoque suficiente na linha, e devolve quantas linhas foram
 * afetadas. Se vier 0, sabemos que perdemos a corrida e recusamos a reserva - sem lock
 * explicito e sem risco de overselling, mesmo com varias threads/instancias simultaneas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServicoDeReserva {

    private final ReservaRepository reservaRepository;
    private final EventoRepository eventoRepository;

    @Value("${app.reserva.minutos-para-expirar}")
    private long minutosParaExpirar;

    @Transactional
    public Reserva criar(UUID clienteId, RequisicaoDeReserva requisicao) {
        Evento evento = eventoRepository.findById(requisicao.eventoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento nao encontrado."));

        if (evento.getStatus() != StatusEvento.PUBLISHED) {
            throw new RegraDeNegocioException("Este evento nao esta disponivel para reservas.");
        }

        if (requisicao.quantidade() <= 0) {
            throw new RegraDeNegocioException("A quantidade de ingressos deve ser maior que zero.");
        }

        // Atualizacao atomica: so decrementa se ainda houver estoque suficiente.
        int linhasAfetadas = eventoRepository.decrementarEstoqueAtomico(evento.getId(), requisicao.quantidade());
        if (linhasAfetadas == 0) {
            throw new RegraDeNegocioException("Nao ha ingressos suficientes disponiveis para este evento.");
        }

        Reserva reserva = Reserva.builder()
                .clienteId(clienteId)
                .eventoId(evento.getId())
                .quantidade(requisicao.quantidade())
                .valorTotal(evento.getPrecoIngresso().multiply(java.math.BigDecimal.valueOf(requisicao.quantidade())))
                .status(StatusReserva.PENDING)
                .expiraEm(LocalDateTime.now().plusMinutes(minutosParaExpirar))
                .build();

        Reserva salva = reservaRepository.save(reserva);
        log.info("Reserva criada (id={}, evento={}, cliente={}, quantidade={})",
                salva.getId(), evento.getId(), clienteId, requisicao.quantidade());
        return salva;
    }

    public Reserva buscarDoCliente(UUID clienteId, UUID reservaId) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva nao encontrada."));

        if (!reserva.getClienteId().equals(clienteId)) {
            throw new AcessoNegadoException("Voce nao tem permissao para acessar esta reserva.");
        }
        return reserva;
    }
}
