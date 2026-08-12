package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.entity.Ingresso;
import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusReserva;
import com.br.plataforma_eventos_ingressos.exception.AcessoNegadoException;
import com.br.plataforma_eventos_ingressos.exception.RecursoNaoEncontradoException;
import com.br.plataforma_eventos_ingressos.exception.RegraDeNegocioException;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.IngressoRepository;
import com.br.plataforma_eventos_ingressos.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoDePagamentoTest {

    @Mock
    private ReservaRepository reservaRepository;
    @Mock
    private EventoRepository eventoRepository;
    @Mock
    private IngressoRepository ingressoRepository;

    @InjectMocks
    private ServicoDePagamento servicoDePagamento;

    private UUID clienteId;
    private Reserva reserva;

    @BeforeEach
    void setUp() {
        clienteId = UUID.randomUUID();
        reserva = Reserva.builder()
                .id(UUID.randomUUID())
                .clienteId(clienteId)
                .eventoId(UUID.randomUUID())
                .quantidade(3)
                .valorTotal(BigDecimal.valueOf(150))
                .status(StatusReserva.PENDING)
                .expiraEm(LocalDateTime.now().plusMinutes(10))
                .build();
    }

    @Test
    void deveGerarIngressosQuandoPagamentoAprovado() {
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ingressoRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        List<Ingresso> ingressos = servicoDePagamento.processar(clienteId, reserva.getId(), true);

        assertThat(ingressos).hasSize(3);
        assertThat(reserva.getStatus()).isEqualTo(StatusReserva.CONFIRMED);
        verify(eventoRepository, never()).devolverEstoqueAtomico(any(), any());
    }

    @Test
    void deveDevolverEstoqueQuandoPagamentoRecusado() {
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        List<Ingresso> ingressos = servicoDePagamento.processar(clienteId, reserva.getId(), false);

        assertThat(ingressos).isEmpty();
        assertThat(reserva.getStatus()).isEqualTo(StatusReserva.PAYMENT_FAILED);
        verify(eventoRepository).devolverEstoqueAtomico(reserva.getEventoId(), reserva.getQuantidade());
        verify(ingressoRepository, never()).saveAll(anyList());
    }

    @Test
    void deveFalharQuandoReservaJaProcessada() {
        reserva.setStatus(StatusReserva.CONFIRMED);
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));

        assertThatThrownBy(() -> servicoDePagamento.processar(clienteId, reserva.getId(), true))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ja foi processada");
    }

    @Test
    void deveExpirarReservaVencidaAoTentarPagar() {
        reserva.setExpiraEm(LocalDateTime.now().minusMinutes(1));
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(inv -> inv.getArgument(0));

        assertThatThrownBy(() -> servicoDePagamento.processar(clienteId, reserva.getId(), true))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("expirou");

        assertThat(reserva.getStatus()).isEqualTo(StatusReserva.EXPIRED);
        verify(eventoRepository).devolverEstoqueAtomico(reserva.getEventoId(), reserva.getQuantidade());
    }

    @Test
    void deveNegarPagamentoDeReservaDeOutroCliente() {
        UUID outroCliente = UUID.randomUUID();
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));

        assertThatThrownBy(() -> servicoDePagamento.processar(outroCliente, reserva.getId(), true))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void deveFalharQuandoReservaNaoExiste() {
        UUID idInexistente = UUID.randomUUID();
        when(reservaRepository.findById(idInexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoDePagamento.processar(clienteId, idInexistente, true))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }
}
