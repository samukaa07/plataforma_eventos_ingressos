package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.ingresso.RequisicaoDeValidacao;
import com.br.plataforma_eventos_ingressos.dto.ingresso.RespostaDeValidacao;
import com.br.plataforma_eventos_ingressos.dto.ingresso.ResultadoDaValidacao;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.entity.StatusIngresso;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.IngressoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoDePortariaTest {

    @Mock
    private IngressoRepository ingressoRepository;
    @Mock
    private EventoRepository eventoRepository;

    @InjectMocks
    private ServicoDePortaria servicoDePortaria;

    private Ingresso ingresso;
    private Evento evento;

    @BeforeEach
    void setUp() {
        evento = Evento.builder().id(UUID.randomUUID()).titulo("Show Teste").build();
        ingresso = Ingresso.builder()
                .id(UUID.randomUUID())
                .eventoId(evento.getId())
                .clienteId(UUID.randomUUID())
                .codigoSeguro("codigo-valido")
                .status(StatusIngresso.ACTIVE)
                .build();
    }

    @Test
    void deveValidarIngressoValidoComSucesso() {
        when(ingressoRepository.buscarComLockPorCodigo("codigo-valido")).thenReturn(Optional.of(ingresso));
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));
        when(ingressoRepository.save(any(Ingresso.class))).thenAnswer(inv -> inv.getArgument(0));

        RespostaDeValidacao resposta = servicoDePortaria.validar(new RequisicaoDeValidacao("codigo-valido", null));

        assertThat(resposta.resultado()).isEqualTo(ResultadoDaValidacao.VALIDO);
        assertThat(ingresso.getStatus()).isEqualTo(StatusIngresso.USED);
        assertThat(ingresso.getUsadoEm()).isNotNull();
    }

    @Test
    void deveRecusarIngressoJaUtilizado() {
        ingresso.setStatus(StatusIngresso.USED);
        when(ingressoRepository.buscarComLockPorCodigo("codigo-valido")).thenReturn(Optional.of(ingresso));
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RespostaDeValidacao resposta = servicoDePortaria.validar(new RequisicaoDeValidacao("codigo-valido", null));

        assertThat(resposta.resultado()).isEqualTo(ResultadoDaValidacao.JA_UTILIZADO);
        verify(ingressoRepository, never()).save(any());
    }

    @Test
    void deveRecusarIngressoCancelado() {
        ingresso.setStatus(StatusIngresso.CANCELLED);
        when(ingressoRepository.buscarComLockPorCodigo("codigo-valido")).thenReturn(Optional.of(ingresso));
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RespostaDeValidacao resposta = servicoDePortaria.validar(new RequisicaoDeValidacao("codigo-valido", null));

        assertThat(resposta.resultado()).isEqualTo(ResultadoDaValidacao.INVALIDO);
    }

    @Test
    void deveRetornarInvalidoParaCodigoInexistente() {
        when(ingressoRepository.buscarComLockPorCodigo("codigo-invalido")).thenReturn(Optional.empty());

        RespostaDeValidacao resposta = servicoDePortaria.validar(new RequisicaoDeValidacao("codigo-invalido", null));

        assertThat(resposta.resultado()).isEqualTo(ResultadoDaValidacao.INVALIDO);
    }

    @Test
    void deveRecusarIngressoDeEventoErrado() {
        UUID eventoEsperadoDiferente = UUID.randomUUID();
        when(ingressoRepository.buscarComLockPorCodigo("codigo-valido")).thenReturn(Optional.of(ingresso));
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RespostaDeValidacao resposta = servicoDePortaria.validar(
                new RequisicaoDeValidacao("codigo-valido", eventoEsperadoDiferente));

        assertThat(resposta.resultado()).isEqualTo(ResultadoDaValidacao.EVENTO_ERRADO);
        verify(ingressoRepository, never()).save(any());
    }
}
