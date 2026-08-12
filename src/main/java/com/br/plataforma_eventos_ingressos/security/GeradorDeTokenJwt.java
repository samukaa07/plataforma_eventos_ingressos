package com.br.plataforma_eventos_ingressos.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;

/**
 * Responsavel por gerar e validar os tokens JWT emitidos no login.
 * O segredo nunca fica hardcoded: vem sempre de variavel de ambiente (ver application.properties).
 */
@Component
public class GeradorDeTokenJwt {

    private final SecretKey chaveSecreta;
    private final long minutosParaExpirar;

    public GeradorDeTokenJwt(@Value("${app.jwt.secret}") String segredo,
                              @Value("${app.jwt.expiration-minutes}") long minutosParaExpirar) {
        this.chaveSecreta = Keys.hmacShaKeyFor(segredo.getBytes(StandardCharsets.UTF_8));
        this.minutosParaExpirar = minutosParaExpirar;
    }

    public String gerarToken(UUID usuarioId, String email, String papel) {
        Instant agora = Instant.now();
        Instant expiraEm = agora.plus(minutosParaExpirar, ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(email)
                .claim("uid", usuarioId.toString())
                .claim("papel", papel)
                .issuedAt(Date.from(agora))
                .expiration(Date.from(expiraEm))
                .signWith(chaveSecreta, SignatureAlgorithm.HS256)
                .compact();
    }

    public Claims extrairClaims(String token) {
        return Jwts.parser()
                .verifyWith(chaveSecreta)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extrairEmail(String token) {
        return extrairClaims(token).getSubject();
    }

    public boolean tokenValido(String token, String email) {
        try {
            Claims claims = extrairClaims(token);
            return claims.getSubject().equals(email) && claims.getExpiration().after(new Date());
        } catch (Exception ex) {
            return false;
        }
    }
}
