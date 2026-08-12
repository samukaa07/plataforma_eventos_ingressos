package com.br.plataforma_eventos_ingressos.service;

import com.br.plataforma_eventos_ingressos.dto.auth.DadosDoUsuarioLogado;
import com.br.plataforma_eventos_ingressos.dto.auth.RequisicaoDeCadastro;
import com.br.plataforma_eventos_ingressos.dto.auth.RequisicaoDeLogin;
import com.br.plataforma_eventos_ingressos.dto.auth.RespostaDeLogin;
import com.br.plataforma_eventos_ingressos.entity.Papel;
import com.br.plataforma_eventos_ingressos.entity.Usuario;
import com.br.plataforma_eventos_ingressos.exception.RegraDeNegocioException;
import com.br.plataforma_eventos_ingressos.repository.UsuarioRepository;
import com.br.plataforma_eventos_ingressos.security.GeradorDeTokenJwt;
import com.br.plataforma_eventos_ingressos.security.UsuarioAutenticado;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ServicoDeAutenticacao {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final GeradorDeTokenJwt geradorDeTokenJwt;

    @Transactional
    public RespostaDeLogin cadastrarCliente(RequisicaoDeCadastro requisicao) {
        if (usuarioRepository.existsByEmail(requisicao.email())) {
            throw new RegraDeNegocioException("Ja existe uma conta cadastrada com este email.", HttpStatus.CONFLICT);
        }

        // Cadastro publico so pode criar CUSTOMER - ORGANIZER e GATE sao provisionados via seed/admin.
        Usuario novoUsuario = Usuario.builder()
                .nome(requisicao.nome())
                .email(requisicao.email().toLowerCase())
                .senhaHash(passwordEncoder.encode(requisicao.senha()))
                .papel(Papel.CUSTOMER)
                .build();

        usuarioRepository.save(novoUsuario);
        log.info("Novo cliente cadastrado: {}", novoUsuario.getEmail());

        return montarResposta(novoUsuario);
    }

    public RespostaDeLogin autenticar(RequisicaoDeLogin requisicao) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(requisicao.email().toLowerCase(), requisicao.senha()));
        } catch (Exception ex) {
            throw new BadCredentialsException("Email ou senha invalidos.");
        }

        Usuario usuario = usuarioRepository.findByEmail(requisicao.email().toLowerCase())
                .orElseThrow(() -> new BadCredentialsException("Email ou senha invalidos."));

        log.info("Login efetuado: {}", usuario.getEmail());
        return montarResposta(usuario);
    }

    private RespostaDeLogin montarResposta(Usuario usuario) {
        String token = geradorDeTokenJwt.gerarToken(usuario.getId(), usuario.getEmail(), usuario.getPapel().name());
        DadosDoUsuarioLogado dados = new DadosDoUsuarioLogado(
                usuario.getId(), usuario.getNome(), usuario.getEmail(), usuario.getPapel().name());
        return new RespostaDeLogin(token, dados);
    }
}
