package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.auth.RequisicaoDeCadastro;
import com.br.plataforma_eventos_ingressos.dto.auth.RequisicaoDeLogin;
import com.br.plataforma_eventos_ingressos.dto.auth.RespostaDeLogin;
import com.br.plataforma_eventos_ingressos.entity.Papel;
import com.br.plataforma_eventos_ingressos.entity.Usuario;
import com.br.plataforma_eventos_ingressos.exception.RegraDeNegocioException;
import com.br.plataforma_eventos_ingressos.repository.UsuarioRepository;
import com.br.plataforma_eventos_ingressos.security.GeradorDeTokenJwt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServicoDeAutenticacaoTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private GeradorDeTokenJwt geradorDeTokenJwt;

    @InjectMocks
    private ServicoDeAutenticacao servicoDeAutenticacao;

    @BeforeEach
    void setUp() {
        lenient().when(geradorDeTokenJwt.gerarToken(any(), anyString(), anyString())).thenReturn("token-fake");
    }

    @Test
    void deveCadastrarNovoClienteComSucesso() {
        RequisicaoDeCadastro requisicao = new RequisicaoDeCadastro("Fulano", "fulano@teste.com", "senha123");
        when(usuarioRepository.existsByEmail("fulano@teste.com")).thenReturn(false);
        when(passwordEncoder.encode("senha123")).thenReturn("hash-senha");
        when(usuarioRepository.save(any(Usuario.class))).thenAnswer(inv -> inv.getArgument(0));

        RespostaDeLogin resposta = servicoDeAutenticacao.cadastrarCliente(requisicao);

        assertThat(resposta.token()).isEqualTo("token-fake");
        assertThat(resposta.user().papel()).isEqualTo(Papel.CUSTOMER.name());
        verify(usuarioRepository).save(any(Usuario.class));
    }

    @Test
    void naoDeveCadastrarEmailJaExistente() {
        RequisicaoDeCadastro requisicao = new RequisicaoDeCadastro("Fulano", "existente@teste.com", "senha123");
        when(usuarioRepository.existsByEmail("existente@teste.com")).thenReturn(true);

        assertThatThrownBy(() -> servicoDeAutenticacao.cadastrarCliente(requisicao))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Ja existe uma conta");

        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void deveAutenticarUsuarioComCredenciaisValidas() {
        Usuario usuario = Usuario.builder()
                .id(UUID.randomUUID())
                .nome("Cliente")
                .email("cliente@teste.com")
                .senhaHash("hash")
                .papel(Papel.CUSTOMER)
                .build();

        RequisicaoDeLogin requisicao = new RequisicaoDeLogin("cliente@teste.com", "senha123");
        when(usuarioRepository.findByEmail("cliente@teste.com")).thenReturn(Optional.of(usuario));

        RespostaDeLogin resposta = servicoDeAutenticacao.autenticar(requisicao);

        assertThat(resposta.token()).isEqualTo("token-fake");
        assertThat(resposta.user().email()).isEqualTo("cliente@teste.com");
    }

    @Test
    void deveFalharAutenticacaoComCredenciaisInvalidas() {
        RequisicaoDeLogin requisicao = new RequisicaoDeLogin("cliente@teste.com", "senhaerrada");
        doThrow(new BadCredentialsException("invalido")).when(authenticationManager).authenticate(any());

        assertThatThrownBy(() -> servicoDeAutenticacao.autenticar(requisicao))
                .isInstanceOf(BadCredentialsException.class);
    }
}
