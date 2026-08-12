package com.br.plataforma_eventos_ingressos.repository;

import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.entity.StatusIngresso;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IngressoRepository extends JpaRepository<Ingresso, UUID> {

    Optional<Ingresso> findByCodigoSeguro(String codigoSeguro);

    List<Ingresso> findByClienteId(UUID clienteId);

    List<Ingresso> findByReservaId(UUID reservaId);

    List<Ingresso> findByEventoIdAndStatus(UUID eventoId, StatusIngresso status);

    /**
     * Lock pessimistico no ingresso durante a validacao na portaria, para impedir
     * que duas leituras simultaneas do mesmo QR Code consigam ambas marcar USED.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Ingresso i where i.codigoSeguro = :codigo")
    Optional<Ingresso> buscarComLockPorCodigo(@Param("codigo") String codigo);
}
