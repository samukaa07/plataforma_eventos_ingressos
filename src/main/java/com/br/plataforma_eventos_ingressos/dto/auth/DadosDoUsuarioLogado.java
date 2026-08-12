package com.br.plataforma_eventos_ingressos.dto.auth;

import java.util.UUID;

public record DadosDoUsuarioLogado(UUID id, String nome, String email, String papel) {
}
