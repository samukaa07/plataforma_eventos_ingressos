package com.br.plataforma_eventos_ingressos.mapper;

import com.br.plataforma_eventos_ingressos.dto.evento.RespostaDeEvento;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import org.springframework.stereotype.Component;

@Component
public class MapeadorDeEvento {

    public RespostaDeEvento paraResposta(Evento evento) {
        return new RespostaDeEvento(
                evento.getId(),
                evento.getTitulo(),
                evento.getDescricao(),
                evento.getImagemUrl(),
                evento.getLocal(),
                evento.getDataHora(),
                evento.getCapacidade(),
                evento.getIngressosDisponiveis(),
                evento.getPrecoIngresso(),
                evento.getStatus().name(),
                evento.getOrganizadorId()
        );
    }
}
