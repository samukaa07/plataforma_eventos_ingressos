package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.exception.AcessoNegadoException;
import com.br.plataforma_eventos_ingressos.exception.RecursoNaoEncontradoException;
import com.br.plataforma_eventos_ingressos.repository.IngressoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ServicoDeIngresso {

    private final IngressoRepository ingressoRepository;

    public List<Ingresso> listarDoCliente(UUID clienteId) {
        return ingressoRepository.findByClienteId(clienteId);
    }

    public Ingresso buscarDoCliente(UUID clienteId, UUID ingressoId) {
        Ingresso ingresso = ingressoRepository.findById(ingressoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ingresso nao encontrado."));

        if (!ingresso.getClienteId().equals(clienteId)) {
            throw new AcessoNegadoException("Voce nao tem permissao para acessar este ingresso.");
        }
        return ingresso;
    }

    public Ingresso buscarPorCodigoPublico(String codigoSeguro) {
        return ingressoRepository.findByCodigoSeguro(codigoSeguro)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ingresso nao encontrado."));
    }
}
