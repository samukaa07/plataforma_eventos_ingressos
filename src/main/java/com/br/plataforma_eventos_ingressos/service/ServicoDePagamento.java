package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusIngresso;
import com.br.plataforma_eventos_ingressos.entity.StatusReserva;
import com.br.plataforma_eventos_ingressos.exception.AcessoNegadoException;
import com.br.plataforma_eventos_ingressos.exception.RecursoNaoEncontradoException;
import com.br.plataforma_eventos_ingressos.exception.RegraDeNegocioException;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.IngressoRepository;
import com.br.plataforma_eventos_ingressos.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Simula a cobrança do cliente. Nao ha integracao com nenhum gateway real -
 * o proprio front decide se manda "approved=true" ou "approved=false", como pede o desafio.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServicoDePagamento {

    private final ReservaRepository reservaRepository;
    private final EventoRepository eventoRepository;
    private final IngressoRepository ingressoRepository;

    private static final SecureRandom GERADOR_ALEATORIO_SEGURO = new SecureRandom();

    @Transactional
    public List<Ingresso> processar(UUID clienteId, UUID reservaId, boolean aprovado) {
        Reserva reserva = reservaRepository.findById(reservaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Reserva nao encontrada."));

        if (!reserva.getClienteId().equals(clienteId)) {
            throw new AcessoNegadoException("Voce nao tem permissao para pagar esta reserva.");
        }

        if (reserva.getStatus() != StatusReserva.PENDING) {
            throw new RegraDeNegocioException("Esta reserva ja foi processada anteriormente.");
        }

        if (reserva.estaExpirada()) {
            reserva.setStatus(StatusReserva.EXPIRED);
            reservaRepository.save(reserva);
            eventoRepository.devolverEstoqueAtomico(reserva.getEventoId(), reserva.getQuantidade());
            throw new RegraDeNegocioException("O prazo para pagamento desta reserva expirou.");
        }

        if (!aprovado) {
            reserva.setStatus(StatusReserva.PAYMENT_FAILED);
            reservaRepository.save(reserva);
            // Pagamento recusado: devolvemos o estoque que havia sido reservado.
            eventoRepository.devolverEstoqueAtomico(reserva.getEventoId(), reserva.getQuantidade());
            log.info("Pagamento recusado para reserva {}", reservaId);
            return List.of();
        }

        reserva.setStatus(StatusReserva.CONFIRMED);
        reservaRepository.save(reserva);

        // Ingresso so nasce depois do pagamento aprovado - nunca antes.
        List<Ingresso> ingressos = IntStream.range(0, reserva.getQuantidade())
                .mapToObj(indice -> Ingresso.builder()
                        .reservaId(reserva.getId())
                        .eventoId(reserva.getEventoId())
                        .clienteId(clienteId)
                        .codigoSeguro(gerarCodigoSeguro())
                        .status(StatusIngresso.ACTIVE)
                        .build())
                .toList();

        List<Ingresso> salvos = ingressoRepository.saveAll(ingressos);
        log.info("Pagamento aprovado para reserva {} - {} ingresso(s) gerado(s)", reservaId, salvos.size());
        return salvos;
    }

    /**
     * Gera um token aleatorio de 256 bits usando SecureRandom (nunca sequencial ou previsivel),
     * evitando que alguem consiga adivinhar/forjar o codigo de outro ingresso.
     */
    private String gerarCodigoSeguro() {
        byte[] bytesAleatorios = new byte[32];
        GERADOR_ALEATORIO_SEGURO.nextBytes(bytesAleatorios);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytesAleatorios);
        return UUID.randomUUID() + "-" + token;
    }
}
