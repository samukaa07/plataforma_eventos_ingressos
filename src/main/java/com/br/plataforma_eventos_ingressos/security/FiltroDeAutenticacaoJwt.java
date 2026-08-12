package com.br.plataforma_eventos_ingressos.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Intercepta cada requisicao para extrair o Bearer token e autenticar o usuario no contexto
 * de seguranca do Spring, se o token for valido.
 */
@Component
@RequiredArgsConstructor
public class FiltroDeAutenticacaoJwt extends OncePerRequestFilter {

    private final GeradorDeTokenJwt geradorDeTokenJwt;
    private final ServicoDeAutenticacaoDeUsuario servicoDeAutenticacaoDeUsuario;

    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                     @NonNull HttpServletResponse response,
                                     @NonNull FilterChain filterChain) throws ServletException, IOException {

        String cabecalhoAutorizacao = request.getHeader("Authorization");

        if (cabecalhoAutorizacao == null || !cabecalhoAutorizacao.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = cabecalhoAutorizacao.substring(7);

        try {
            String email = geradorDeTokenJwt.extrairEmail(token);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UsuarioAutenticado usuarioAutenticado = servicoDeAutenticacaoDeUsuario.loadUserByUsername(email);

                if (geradorDeTokenJwt.tokenValido(token, email)) {
                    var authentication = new UsernamePasswordAuthenticationToken(
                            usuarioAutenticado, null, usuarioAutenticado.getAuthorities());
                    authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authentication);
                }
            }
        } catch (Exception ex) {
            // Token invalido/expirado: seguimos sem autenticar, o endpoint protegido vai rejeitar (401/403).
        }

        filterChain.doFilter(request, response);
    }
}
