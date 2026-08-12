package com.br.plataforma_eventos_ingressos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ingressos")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingresso {

    @Id
    @Column(columnDefinition = "uuid")
    private UUID id;

    @Column(name = "reserva_id", nullable = false, columnDefinition = "uuid")
    private UUID reservaId;

    @Column(name = "evento_id", nullable = false, columnDefinition = "uuid")
    private UUID eventoId;

    @Column(name = "cliente_id", nullable = false, columnDefinition = "uuid")
    private UUID clienteId;

    @Column(name = "codigo_seguro", nullable = false, unique = true, length = 100)
    private String codigoSeguro;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatusIngresso status;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "usado_em")
    private LocalDateTime usadoEm;

    @PrePersist
    public void aoPersistir() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
        if (status == null) {
            status = StatusIngresso.ACTIVE;
        }
    }
}
