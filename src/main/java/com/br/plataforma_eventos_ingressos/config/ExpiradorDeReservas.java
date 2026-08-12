package com.br.plataforma_eventos_ingressos.config;

import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusReserva;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.ReservaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Evita reservas "penduradas" para sempre: a cada minuto verificamos reservas PENDING
 * cujo prazo (expiraEm) ja passou, marcamos como EXPIRED e devolvemos o estoque ao evento.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExpiradorDeReservas {

    private final ReservaRepository reservaRepository;
    private final EventoRepository eventoRepository;

    @Scheduled(fixedRate = 60_000)
    @Transactional
    public void expirarReservasPendentes() {
        List<Reserva> reservasExpiradas = reservaRepository.findByStatusAndExpiraEmBefore(StatusReserva.PENDING, LocalDateTime.now());

        for (Reserva reserva : reservasExpiradas) {
            reserva.setStatus(StatusReserva.EXPIRED);
            reservaRepository.save(reserva);
            eventoRepository.devolverEstoqueAtomico(reserva.getEventoId(), reserva.getQuantidade());
            log.info("Reserva {} expirada automaticamente - estoque devolvido", reserva.getId());
        }
    }
}
