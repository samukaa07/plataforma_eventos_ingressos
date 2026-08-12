package com.br.plataforma_eventos_ingressos.repository;

import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusReserva;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReservaRepository extends JpaRepository<Reserva, UUID> {
    List<Reserva> findByClienteId(UUID clienteId);
    List<Reserva> findByStatusAndExpiraEmBefore(StatusReserva status, java.time.LocalDateTime momento);
    List<Reserva> findByEventoIdAndStatus(UUID eventoId, StatusReserva status);
}
