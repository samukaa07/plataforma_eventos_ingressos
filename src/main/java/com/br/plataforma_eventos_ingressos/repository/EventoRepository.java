package com.br.plataforma_eventos_ingressos.repository;

import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.StatusEvento;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

public interface EventoRepository extends JpaRepository<Evento, UUID> {

    Page<Evento> findByOrganizadorId(UUID organizadorId, Pageable pageable);

    @Query("""
            select e from Evento e
            where e.status = :status
            and (lower(e.titulo) like :padrao or lower(e.local) like :padrao)
            and e.dataHora >= :dataInicio
            and e.dataHora <= :dataFim
            order by e.dataHora asc
            """)
    Page<Evento> buscarPublicados(@Param("status") StatusEvento status,
                                   @Param("padrao") String padrao,
                                   @Param("dataInicio") LocalDateTime dataInicio,
                                   @Param("dataFim") LocalDateTime dataFim,
                                   Pageable pageable);

    /**
     * Lock pessimistico usado no momento da confirmacao do pagamento, para reforcar
     * a atualizacao atomica de estoque quando o UPDATE condicional nao for suficiente
     * (ex.: fluxos que precisam ler-e-decidir antes de escrever).
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Evento e where e.id = :id")
    Optional<Evento> buscarComLockParaAtualizacao(@Param("id") UUID id);

    /**
     * Atualizacao atomica do estoque: so decrementa se houver disponibilidade suficiente.
     * Isso garante, a nivel de banco, que duas requisicoes concorrentes nao vendam
     * mais ingressos do que a capacidade permitida (nenhuma linha e afetada se faltar estoque).
     */
    @Modifying
    @Query("""
            update Evento e set e.ingressosDisponiveis = e.ingressosDisponiveis - :quantidade
            where e.id = :eventoId and e.ingressosDisponiveis >= :quantidade
            """)
    int decrementarEstoqueAtomico(@Param("eventoId") UUID eventoId, @Param("quantidade") Integer quantidade);

    @Modifying
    @Query("""
            update Evento e set e.ingressosDisponiveis = e.ingressosDisponiveis + :quantidade
            where e.id = :eventoId
            """)
    int devolverEstoqueAtomico(@Param("eventoId") UUID eventoId, @Param("quantidade") Integer quantidade);
}
