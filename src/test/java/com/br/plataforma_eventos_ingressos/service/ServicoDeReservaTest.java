package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.reserva.RequisicaoDeReserva;
import com.br.plataforma_eventos_ingressos.entity.Evento;
import com.br.plataforma_eventos_ingressos.entity.Reserva;
import com.br.plataforma_eventos_ingressos.entity.StatusEvento;
import com.br.plataforma_eventos_ingressos.entity.StatusReserva;
import com.br.plataforma_eventos_ingressos.exception.AcessoNegadoException;
import com.br.plataforma_eventos_ingressos.exception.RecursoNaoEncontradoException;
import com.br.plataforma_eventos_ingressos.exception.RegraDeNegocioException;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.ReservaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoDeReservaTest {

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private EventoRepository eventoRepository;

    @InjectMocks
    private ServicoDeReserva servicoDeReserva;

    private Evento evento;
    private UUID clienteId;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(servicoDeReserva, "minutosParaExpirar", 15L);
        clienteId = UUID.randomUUID();
        evento = Evento.builder()
                .id(UUID.randomUUID())
                .titulo("Evento Teste")
                .dataHora(LocalDateTime.now().plusDays(5))
                .local("Local Teste")
                .capacidade(100)
                .ingressosDisponiveis(10)
                .precoIngresso(BigDecimal.valueOf(50))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(UUID.randomUUID())
                .build();
    }

    @Test
    void deveCriarReservaComSucessoQuandoHaEstoque() {
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));
        when(eventoRepository.decrementarEstoqueAtomico(evento.getId(), 2)).thenReturn(1);
        when(reservaRepository.save(any(Reserva.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        RequisicaoDeReserva requisicao = new RequisicaoDeReserva(evento.getId(), 2);
        Reserva reserva = servicoDeReserva.criar(clienteId, requisicao);

        assertThat(reserva.getStatus()).isEqualTo(StatusReserva.PENDING);
        assertThat(reserva.getQuantidade()).isEqualTo(2);
        assertThat(reserva.getValorTotal()).isEqualByComparingTo(BigDecimal.valueOf(100));
        verify(eventoRepository).decrementarEstoqueAtomico(evento.getId(), 2);
    }

    @Test
    void deveRecusarReservaQuandoEstoqueInsuficiente() {
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));
        when(eventoRepository.decrementarEstoqueAtomico(evento.getId(), 999)).thenReturn(0);

        RequisicaoDeReserva requisicao = new RequisicaoDeReserva(evento.getId(), 999);

        assertThatThrownBy(() -> servicoDeReserva.criar(clienteId, requisicao))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Nao ha ingressos suficientes");

        verify(reservaRepository, never()).save(any());
    }

    @Test
    void deveRecusarReservaParaEventoNaoPublicado() {
        evento.setStatus(StatusEvento.DRAFT);
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RequisicaoDeReserva requisicao = new RequisicaoDeReserva(evento.getId(), 1);

        assertThatThrownBy(() -> servicoDeReserva.criar(clienteId, requisicao))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("nao esta disponivel");

        verify(eventoRepository, never()).decrementarEstoqueAtomico(any(), any());
    }

    @Test
    void deveFalharQuandoEventoNaoExiste() {
        UUID eventoInexistente = UUID.randomUUID();
        when(eventoRepository.findById(eventoInexistente)).thenReturn(Optional.empty());

        RequisicaoDeReserva requisicao = new RequisicaoDeReserva(eventoInexistente, 1);

        assertThatThrownBy(() -> servicoDeReserva.criar(clienteId, requisicao))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveRecusarQuantidadeZeroOuNegativa() {
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RequisicaoDeReserva requisicao = new RequisicaoDeReserva(evento.getId(), 0);

        assertThatThrownBy(() -> servicoDeReserva.criar(clienteId, requisicao))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("maior que zero");
    }

    @Test
    void deveBuscarReservaDoClienteComSucesso() {
        Reserva reserva = Reserva.builder().id(UUID.randomUUID()).clienteId(clienteId).build();
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));

        Reserva encontrada = servicoDeReserva.buscarDoCliente(clienteId, reserva.getId());

        assertThat(encontrada).isEqualTo(reserva);
    }

    @Test
    void deveNegarAcessoAReservaDeOutroCliente() {
        UUID outroCliente = UUID.randomUUID();
        Reserva reserva = Reserva.builder().id(UUID.randomUUID()).clienteId(outroCliente).build();
        when(reservaRepository.findById(reserva.getId())).thenReturn(Optional.of(reserva));

        assertThatThrownBy(() -> servicoDeReserva.buscarDoCliente(clienteId, reserva.getId()))
                .isInstanceOf(AcessoNegadoException.class);
    }
}
