package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.evento.RequisicaoDeCriacaoDeEvento;
import com.br.plataforma_eventos_ingressos.dto.evento.RequisicaoDeEdicaoDeEvento;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusEvento;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServicoDeEvento {

    private final EventoRepository eventoRepository;
    private final ReservaRepository reservaRepository;
    private final IngressoRepository ingressoRepository;

    public Evento buscarPorId(UUID id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Evento nao encontrado."));
    }

    public Page<Evento> listarPublicados(String busca, LocalDateTime dataInicio, LocalDateTime dataFim, Pageable pageable) {
        String padrao = (busca == null || busca.isBlank()) ? "%" : "%" + busca.toLowerCase() + "%";
        LocalDateTime inicio = (dataInicio != null) ? dataInicio : LocalDateTime.of(2000, 1, 1, 0, 0);
        LocalDateTime fim    = (dataFim    != null) ? dataFim    : LocalDateTime.of(2100, 1, 1, 0, 0);
        return eventoRepository.buscarPublicados(StatusEvento.PUBLISHED, padrao, inicio, fim, pageable);
    }

    public Page<Evento> listarDoOrganizador(UUID organizadorId, Pageable pageable) {
        return eventoRepository.findByOrganizadorId(organizadorId, pageable);
    }

    @Transactional
    public Evento criar(UUID organizadorId, RequisicaoDeCriacaoDeEvento requisicao) {
        Evento evento = Evento.builder()
                .titulo(requisicao.titulo())
                .descricao(requisicao.descricao())
                .imagemUrl(requisicao.imagemUrl())
                .idExterno(requisicao.idExterno())
                .tipoEvento("FILME")
                .dataHora(requisicao.dataHora())
                .local(requisicao.local())
                .capacidade(requisicao.capacidade())
                .ingressosDisponiveis(requisicao.capacidade())
                .precoIngresso(requisicao.precoIngresso())
                .status(StatusEvento.DRAFT)
                .organizadorId(organizadorId)
                .build();

        Evento salvo = eventoRepository.save(evento);
        log.info("Evento criado (id={}, organizador={})", salvo.getId(), organizadorId);
        return salvo;
    }

    @Transactional
    public Evento editar(UUID organizadorId, UUID eventoId, RequisicaoDeEdicaoDeEvento requisicao) {
        Evento evento = buscarDoOrganizadorOuFalhar(organizadorId, eventoId);

        if (evento.getStatus() == StatusEvento.CANCELLED || evento.getStatus() == StatusEvento.FINISHED) {
            throw new RegraDeNegocioException("Nao e possivel editar um evento cancelado ou finalizado.");
        }

        int ingressosJaVendidos = evento.getCapacidade() - evento.getIngressosDisponiveis();
        if (requisicao.capacidade() < ingressosJaVendidos) {
            throw new RegraDeNegocioException("A nova capacidade nao pode ser menor que a quantidade ja vendida.");
        }

        evento.setTitulo(requisicao.titulo());
        evento.setDescricao(requisicao.descricao());
        evento.setImagemUrl(requisicao.imagemUrl());
        evento.setDataHora(requisicao.dataHora());
        evento.setLocal(requisicao.local());
        evento.setIngressosDisponiveis(requisicao.capacidade() - ingressosJaVendidos);
        evento.setCapacidade(requisicao.capacidade());
        evento.setPrecoIngresso(requisicao.precoIngresso());

        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento publicar(UUID organizadorId, UUID eventoId) {
        Evento evento = buscarDoOrganizadorOuFalhar(organizadorId, eventoId);

        if (evento.getStatus() != StatusEvento.DRAFT) {
            throw new RegraDeNegocioException("Somente eventos em rascunho podem ser publicados.");
        }

        evento.setStatus(StatusEvento.PUBLISHED);
        Evento publicado = eventoRepository.save(evento);
        log.info("Evento publicado (id={})", publicado.getId());
        return publicado;
    }

    private Evento buscarDoOrganizadorOuFalhar(UUID organizadorId, UUID eventoId) {
        Evento evento = buscarPorId(eventoId);
        if (!evento.getOrganizadorId().equals(organizadorId)) {
            throw new AcessoNegadoException("Voce nao tem permissao para alterar este evento.");
        }
        return evento;
    }

    /**
     * Cancela um evento do organizador. Requisito opcional do desafio: "cancelamento com
     * devolucao ao estoque". Como o evento inteiro deixa de existir, nao ha mais venda a
     * proteger, entao devolvemos o estoque total (capacidade) por consistencia/auditoria e,
     * mais importante, invalidamos os ingressos ja emitidos (para a portaria rejeitar) e
     * cancelamos reservas pendentes (para que a expiracao automatica nao tente mexer nelas).
     */
    @Transactional
    public Evento cancelar(UUID organizadorId, UUID eventoId) {
        Evento evento = buscarDoOrganizadorOuFalhar(organizadorId, eventoId);

        if (evento.getStatus() == StatusEvento.CANCELLED) {
            throw new RegraDeNegocioException("Este evento ja esta cancelado.");
        }
        if (evento.getStatus() == StatusEvento.FINISHED) {
            throw new RegraDeNegocioException("Nao e possivel cancelar um evento ja finalizado.");
        }

        for (Ingresso ingresso : ingressoRepository.findByEventoIdAndStatus(eventoId, StatusIngresso.ACTIVE)) {
            ingresso.setStatus(StatusIngresso.CANCELLED);
            ingressoRepository.save(ingresso);
        }

        for (Reserva reserva : reservaRepository.findByEventoIdAndStatus(eventoId, StatusReserva.PENDING)) {
            reserva.setStatus(StatusReserva.CANCELLED);
            reservaRepository.save(reserva);
        }

        evento.setStatus(StatusEvento.CANCELLED);
        evento.setIngressosDisponiveis(evento.getCapacidade());
        Evento cancelado = eventoRepository.save(evento);
        log.info("Evento cancelado (id={}, organizador={})", cancelado.getId(), organizadorId);
        return cancelado;
    }
}
