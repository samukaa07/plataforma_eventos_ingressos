package com.br.plataforma_eventos_ingressos.security;

import com.br.plataforma_eventos_ingressos.entity.Usuario;
import com.br.plataforma_eventos_ingressos.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ServicoDeAutenticacaoDeUsuario implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    @Override
    public UsuarioAutenticado loadUserByUsername(String email) throws UsernameNotFoundException {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Usuario nao encontrado: " + email));
        return new UsuarioAutenticado(usuario);
    }
}
