package com.br.plataforma_eventos_ingressos.controller;

import com.br.plataforma_eventos_ingressos.dto.ingresso.RequisicaoDeValidacao;
import com.br.plataforma_eventos_ingressos.dto.ingresso.RespostaDeValidacao;
import com.br.plataforma_eventos_ingressos.service.ServicoDePortaria;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gate")
@RequiredArgsConstructor
@Tag(name = "Portaria", description = "Validacao de ingressos na entrada do evento - restrito ao papel GATE")
public class ControladorDePortaria {

    private final ServicoDePortaria servicoDePortaria;

    @PostMapping("/tickets/validate")
    @Operation(summary = "Valida um ingresso (via QR Code lido ou codigo digitado manualmente)")
    public RespostaDeValidacao validar(@Valid @RequestBody RequisicaoDeValidacao requisicao) {
        return servicoDePortaria.validar(requisicao);
    }
}
