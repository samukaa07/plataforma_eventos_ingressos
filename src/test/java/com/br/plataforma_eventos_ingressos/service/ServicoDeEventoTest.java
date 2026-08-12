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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoDeEventoTest {

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private ReservaRepository reservaRepository;

    @Mock
    private IngressoRepository ingressoRepository;

    @InjectMocks
    private ServicoDeEvento servicoDeEvento;

    private UUID organizadorId;
    private Evento evento;

    @BeforeEach
    void setUp() {
        organizadorId = UUID.randomUUID();
        evento = Evento.builder()
                .id(UUID.randomUUID())
                .titulo("Evento Original")
                .dataHora(LocalDateTime.now().plusDays(10))
                .local("Local Original")
                .capacidade(50)
                .ingressosDisponiveis(50)
                .precoIngresso(BigDecimal.valueOf(30))
                .status(StatusEvento.DRAFT)
                .organizadorId(organizadorId)
                .build();
    }

    @Test
    void deveCriarEventoEmRascunho() {
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        RequisicaoDeCriacaoDeEvento requisicao = new RequisicaoDeCriacaoDeEvento(
                "Novo Evento", "Descricao", null, null,
                LocalDateTime.now().plusDays(5), "Local X", 100, BigDecimal.TEN);

        Evento criado = servicoDeEvento.criar(organizadorId, requisicao);

        assertThat(criado.getStatus()).isEqualTo(StatusEvento.DRAFT);
        assertThat(criado.getIngressosDisponiveis()).isEqualTo(100);
        assertThat(criado.getOrganizadorId()).isEqualTo(organizadorId);
    }

    @Test
    void devePublicarEventoEmRascunho() {
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        Evento publicado = servicoDeEvento.publicar(organizadorId, evento.getId());

        assertThat(publicado.getStatus()).isEqualTo(StatusEvento.PUBLISHED);
    }

    @Test
    void naoDevePublicarEventoQueNaoEstaEmRascunho() {
        evento.setStatus(StatusEvento.PUBLISHED);
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        assertThatThrownBy(() -> servicoDeEvento.publicar(organizadorId, evento.getId()))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("rascunho");
    }

    @Test
    void naoDevePermitirOrganizadorEditarEventoDeOutro() {
        UUID outroOrganizador = UUID.randomUUID();
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RequisicaoDeEdicaoDeEvento requisicao = new RequisicaoDeEdicaoDeEvento(
                "Titulo", "Desc", null, LocalDateTime.now().plusDays(20), "Local", 50, BigDecimal.TEN);

        assertThatThrownBy(() -> servicoDeEvento.editar(outroOrganizador, evento.getId(), requisicao))
                .isInstanceOf(AcessoNegadoException.class);
    }

    @Test
    void naoDevePermitirReduzirCapacidadeAbaixoDoVendido() {
        evento.setIngressosDisponiveis(10); // 40 ja vendidos de 50
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        RequisicaoDeEdicaoDeEvento requisicao = new RequisicaoDeEdicaoDeEvento(
                "Titulo", "Desc", null, LocalDateTime.now().plusDays(20), "Local", 30, BigDecimal.TEN);

        assertThatThrownBy(() -> servicoDeEvento.editar(organizadorId, evento.getId(), requisicao))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("nao pode ser menor");
    }

    @Test
    void deveFalharAoBuscarEventoInexistente() {
        UUID idInexistente = UUID.randomUUID();
        when(eventoRepository.findById(idInexistente)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> servicoDeEvento.buscarPorId(idInexistente))
                .isInstanceOf(RecursoNaoEncontradoException.class);
    }

    @Test
    void deveCancelarEventoPublicadoInvalidandoIngressosEReservas() {
        evento.setStatus(StatusEvento.PUBLISHED);
        evento.setIngressosDisponiveis(30); // 20 vendidos de 50

        Ingresso ingresso1 = Ingresso.builder()
                .id(UUID.randomUUID())
                .eventoId(evento.getId())
                .status(StatusIngresso.ACTIVE)
                .build();
        Ingresso ingresso2 = Ingresso.builder()
                .id(UUID.randomUUID())
                .eventoId(evento.getId())
                .status(StatusIngresso.ACTIVE)
                .build();

        Reserva reserva1 = Reserva.builder()
                .id(UUID.randomUUID())
                .eventoId(evento.getId())
                .status(StatusReserva.PENDING)
                .build();

        List<Ingresso> ingressos = Arrays.asList(ingresso1, ingresso2);
        List<Reserva> reservas = Arrays.asList(reserva1);

        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));
        when(ingressoRepository.findByEventoIdAndStatus(evento.getId(), StatusIngresso.ACTIVE)).thenReturn(ingressos);
        when(reservaRepository.findByEventoIdAndStatus(evento.getId(), StatusReserva.PENDING)).thenReturn(reservas);
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        Evento cancelado = servicoDeEvento.cancelar(organizadorId, evento.getId());

        assertThat(cancelado.getStatus()).isEqualTo(StatusEvento.CANCELLED);
        assertThat(cancelado.getIngressosDisponiveis()).isEqualTo(50); // devolvido ao estoque total

        verify(ingressoRepository, times(2)).save(any(Ingresso.class));
        verify(reservaRepository, times(1)).save(any(Reserva.class));
        assertThat(ingresso1.getStatus()).isEqualTo(StatusIngresso.CANCELLED);
        assertThat(ingresso2.getStatus()).isEqualTo(StatusIngresso.CANCELLED);
        assertThat(reserva1.getStatus()).isEqualTo(StatusReserva.CANCELLED);
    }

    @Test
    void deveCancelarEventoRascunho() {
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));
        when(ingressoRepository.findByEventoIdAndStatus(any(), any())).thenReturn(List.of());
        when(reservaRepository.findByEventoIdAndStatus(any(), any())).thenReturn(List.of());
        when(eventoRepository.save(any(Evento.class))).thenAnswer(inv -> inv.getArgument(0));

        Evento cancelado = servicoDeEvento.cancelar(organizadorId, evento.getId());

        assertThat(cancelado.getStatus()).isEqualTo(StatusEvento.CANCELLED);
    }

    @Test
    void naoDeveCancelarEventoJaCancelado() {
        evento.setStatus(StatusEvento.CANCELLED);
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        assertThatThrownBy(() -> servicoDeEvento.cancelar(organizadorId, evento.getId()))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ja esta cancelado");
    }

    @Test
    void naoDeveCancelarEventoFinalizado() {
        evento.setStatus(StatusEvento.FINISHED);
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        assertThatThrownBy(() -> servicoDeEvento.cancelar(organizadorId, evento.getId()))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("ja finalizado");
    }

    @Test
    void naoDevePermitirOutroOrganizadorCancelarEvento() {
        UUID outroOrganizador = UUID.randomUUID();
        when(eventoRepository.findById(evento.getId())).thenReturn(Optional.of(evento));

        assertThatThrownBy(() -> servicoDeEvento.cancelar(outroOrganizador, evento.getId()))
                .isInstanceOf(AcessoNegadoException.class);
    }
}
