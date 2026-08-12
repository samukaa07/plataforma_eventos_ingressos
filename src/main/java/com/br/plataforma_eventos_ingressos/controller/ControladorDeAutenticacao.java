package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.auth.RequisicaoDeCadastro;
import com.br.plataforma_eventos_ingressos.dto.auth.RequisicaoDeLogin;
import com.br.plataforma_eventos_ingressos.dto.auth.RespostaDeLogin;
import com.br.plataforma_eventos_ingressos.service.ServicoDeAutenticacao;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticacao", description = "Cadastro e login de usuarios")
public class ControladorDeAutenticacao {

    private final ServicoDeAutenticacao servicoDeAutenticacao;

    @PostMapping("/register")
    @Operation(summary = "Cadastra um novo cliente (CUSTOMER)")
    public ResponseEntity<RespostaDeLogin> registrar(@Valid @RequestBody RequisicaoDeCadastro requisicao) {
        RespostaDeLogin resposta = servicoDeAutenticacao.cadastrarCliente(requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(resposta);
    }

    @PostMapping("/login")
    @Operation(summary = "Autentica um usuario e retorna o token JWT")
    public ResponseEntity<RespostaDeLogin> login(@Valid @RequestBody RequisicaoDeLogin requisicao) {
        return ResponseEntity.ok(servicoDeAutenticacao.autenticar(requisicao));
    }
}
