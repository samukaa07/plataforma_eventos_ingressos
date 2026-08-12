package com.br.plataforma_eventos_ingressos.dto.auth;

public record RespostaDeLogin(String token, DadosDoUsuarioLogado user) {
}
