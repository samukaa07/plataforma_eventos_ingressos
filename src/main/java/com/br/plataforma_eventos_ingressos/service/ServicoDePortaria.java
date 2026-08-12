package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.ingresso.RequisicaoDeValidacao;
import com.br.plataforma_eventos_ingressos.dto.ingresso.RespostaDeValidacao;
import com.br.plataforma_eventos_ingressos.dto.ingresso.ResultadoDaValidacao;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.entity.StatusIngresso;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.IngressoRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * Regras da tela de portaria. O ponto critico aqui e evitar que o mesmo ingresso
 * seja validado duas vezes ao mesmo tempo (ex.: duas cameras lendo o mesmo QR
 * quase simultaneamente). Para isso usamos um lock pessimistico na linha do
 * ingresso (SELECT ... FOR UPDATE) durante toda a transacao de validacao.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ServicoDePortaria {

    private final IngressoRepository ingressoRepository;
    private final EventoRepository eventoRepository;

    @Transactional
    public RespostaDeValidacao validar(RequisicaoDeValidacao requisicao) {
        Optional<Ingresso> ingressoOpt = ingressoRepository.buscarComLockPorCodigo(requisicao.code());

        if (ingressoOpt.isEmpty()) {
            log.warn("Tentativa de validacao com codigo inexistente");
            return new RespostaDeValidacao(ResultadoDaValidacao.INVALIDO, "Ingresso nao encontrado ou codigo invalido.", null);
        }

        Ingresso ingresso = ingressoOpt.get();
        Evento evento = eventoRepository.findById(ingresso.getEventoId()).orElse(null);
        String tituloEvento = evento != null ? evento.getTitulo() : null;

        if (requisicao.eventId() != null && !ingresso.getEventoId().equals(requisicao.eventId())) {
            log.warn("Ingresso {} usado no evento errado", ingresso.getId());
            return new RespostaDeValidacao(ResultadoDaValidacao.EVENTO_ERRADO, "Este ingresso pertence a outro evento.", tituloEvento);
        }

        if (ingresso.getStatus() == StatusIngresso.USED) {
            log.warn("Ingresso {} ja utilizado em {}", ingresso.getId(), ingresso.getUsadoEm());
            return new RespostaDeValidacao(ResultadoDaValidacao.JA_UTILIZADO, "Este ingresso ja foi utilizado.", tituloEvento);
        }

        if (ingresso.getStatus() == StatusIngresso.CANCELLED) {
            return new RespostaDeValidacao(ResultadoDaValidacao.INVALIDO, "Este ingresso foi cancelado.", tituloEvento);
        }

        ingresso.setStatus(StatusIngresso.USED);
        ingresso.setUsadoEm(LocalDateTime.now());
        ingressoRepository.save(ingresso);

        log.info("Ingresso {} validado com sucesso na portaria", ingresso.getId());
        return new RespostaDeValidacao(ResultadoDaValidacao.VALIDO, "Ingresso valido. Entrada liberada!", tituloEvento);
    }
}
