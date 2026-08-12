package com.br.plataforma_eventos_ingressos.config;

import com.br.plataforma_eventos_ingressos.entity.*;
import com.br.plataforma_eventos_ingressos.repository.EventoRepository;
import com.br.plataforma_eventos_ingressos.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Popula o banco com os dados de demonstracao exigidos pelo desafio (1 organizador,
 * 2 clientes, 1 portaria e um evento ja publicado). So roda se a tabela estiver vazia,
 * entao e seguro subir a aplicacao repetidas vezes sem duplicar registros.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ExecutorDeSeed implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final EventoRepository eventoRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            log.info("Seed ja aplicado anteriormente - nada a fazer.");
            return;
        }

        Usuario organizador = usuarioRepository.save(Usuario.builder()
                .nome("Samuel Organizador")
                .email("organizer@desafio.local")
                .senhaHash(passwordEncoder.encode("Organizer123!"))
                .papel(Papel.ORGANIZER)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nome("Felipe Cliente")
                .email("cliente1@desafio.local")
                .senhaHash(passwordEncoder.encode("Cliente123!"))
                .papel(Papel.CUSTOMER)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nome("Bruna Cliente")
                .email("cliente2@desafio.local")
                .senhaHash(passwordEncoder.encode("Cliente123!"))
                .papel(Papel.CUSTOMER)
                .build());

        usuarioRepository.save(Usuario.builder()
                .nome("Portao Principal")
                .email("gate@desafio.local")
                .senhaHash(passwordEncoder.encode("Gate123!"))
                .papel(Papel.GATE)
                .build());

        eventoRepository.save(Evento.builder()
                .titulo("Sessao Especial: Duna")
                .descricao("Exibicao especial do filme Duna, com direito a pipoca de cortesia.")
                .imagemUrl("https://image.tmdb.org/t/p/w500/d5NXSklXo0qyIYkgV94XAgMIckC.jpg")
                .idExterno("438631")
                .tipoEvento("FILME")
                .dataHora(LocalDateTime.now().plusDays(10))
                .local("Cine Central - Sala 3")
                .capacidade(100)
                .ingressosDisponiveis(100)
                .precoIngresso(new BigDecimal("35.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());

        eventoRepository.save(Evento.builder()
                .titulo("Interestelar - Reprise Especial")
                .descricao("Reprise em telao IMAX do classico de ficcao cientifica de Christopher Nolan.")
                .imagemUrl("https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg")
                .idExterno("157336")
                .tipoEvento("FILME")
                .dataHora(LocalDateTime.now().plusDays(20))
                .local("Cine Central - Sala IMAX")
                .capacidade(150)
                .ingressosDisponiveis(150)
                .precoIngresso(new BigDecimal("45.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());

        eventoRepository.save(Evento.builder()
                .titulo("Show Acustico: Noite de Blues")
                .descricao("Uma noite intimista com os melhores classicos do blues e jazz ao vivo.")
                .imagemUrl("https://picsum.photos/seed/blues-night/500/750")
                .tipoEvento("SHOW")
                .dataHora(LocalDateTime.now().plusDays(35))
                .local("Casa de Shows Downtown")
                .capacidade(80)
                .ingressosDisponiveis(80)
                .precoIngresso(new BigDecimal("60.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());

        eventoRepository.save(Evento.builder()
                .titulo("Vingadores: Ultimato - Sessao Maratona")
                .descricao("Exibicao especial do epico desfecho da saga do infinito, em telao gigante.")
                .imagemUrl("https://image.tmdb.org/t/p/w500/or06FN3Dka5tukK1e9sl16pB3iy.jpg")
                .idExterno("299534")
                .tipoEvento("FILME")
                .dataHora(LocalDateTime.now().plusDays(35))
                .local("Cine Central - Sala 2")
                .capacidade(150)
                .ingressosDisponiveis(150)
                .precoIngresso(new BigDecimal("42.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());

        eventoRepository.save(Evento.builder()
                .titulo("Homem-Aranha: Sem Volta Para Casa")
                .descricao("Reprise especial com todos os tres Homens-Aranha em uma so aventura multiversal.")
                .imagemUrl("https://image.tmdb.org/t/p/w500/1g0dhYtq4irTY1GPXvft6k4YLjm.jpg")
                .idExterno("634649")
                .tipoEvento("FILME")
                .dataHora(LocalDateTime.now().plusDays(50))
                .local("Cine Central - Sala 1")
                .capacidade(120)
                .ingressosDisponiveis(120)
                .precoIngresso(new BigDecimal("40.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());

        eventoRepository.save(Evento.builder()
                .titulo("Homem-Aranha: Atraves do Aranhaverso")
                .descricao("A aclamada animacao multiversal do Miles Morales, em sessao especial legendada.")
                .imagemUrl("https://picsum.photos/seed/spiderverse/500/750")
                .idExterno("569094")
                .tipoEvento("FILME")
                .dataHora(LocalDateTime.now().plusDays(65))
                .local("Cine Central - Sala 4")
                .capacidade(100)
                .ingressosDisponiveis(100)
                .precoIngresso(new BigDecimal("38.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());
        eventoRepository.save(Evento.builder()
                .titulo("Duna: Parte Dois - Sessao de Gala")
                .descricao("Sessao de gala da continuacao da saga, com coquetel de abertura.")
                .imagemUrl("https://image.tmdb.org/t/p/w500/1pdfLvkbY9ohJlCjQH2CZjjYVvJ.jpg")
                .idExterno("693134")
                .tipoEvento("FILME")
                .dataHora(LocalDateTime.now().plusDays(80))
                .local("Cine Central - Sala 3")
                .capacidade(100)
                .ingressosDisponiveis(100)
                .precoIngresso(new BigDecimal("50.00"))
                .status(StatusEvento.PUBLISHED)
                .organizadorId(organizador.getId())
                .build());

        log.info("Seed de demonstracao aplicado com sucesso.");
    }
}
