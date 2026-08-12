package com.br.plataforma_eventos_ingressos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "eventos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Evento {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(nullable = false, length = 200)
    private String titulo;

    @Column(columnDefinition = "text")
    private String descricao;

    @Column(name = "imagem_url", length = 500)
    private String imagemUrl;

    @Column(name = "id_externo", length = 50)
    private String idExterno;

    @Column(name = "tipo_evento", length = 20)
    private String tipoEvento;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, length = 200)
    private String local;

    @Column(nullable = false)
    private Integer capacidade;

    @Column(name = "ingressos_disponiveis", nullable = false)
    private Integer ingressosDisponiveis;

    @Column(name = "preco_ingresso", nullable = false, precision = 10, scale = 2)
    private BigDecimal precoIngresso;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusEvento status;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @Column(name = "organizador_id", nullable = false, columnDefinition = "uuid")
    private UUID organizadorId;

    @PrePersist
    public void aoPersistir() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        LocalDateTime agora = LocalDateTime.now();
        criadoEm = agora;
        atualizadoEm = agora;
        if (status == null) {
            status = StatusEvento.DRAFT;
        }
    }

    @PreUpdate
    public void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    public boolean estaPublicado() {
        return status == StatusEvento.PUBLISHED;
    }
}
