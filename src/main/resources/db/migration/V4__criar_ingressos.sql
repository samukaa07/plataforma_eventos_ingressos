CREATE TABLE ingressos (
    id UUID PRIMARY KEY,
    reserva_id UUID NOT NULL,
    evento_id UUID NOT NULL,
    cliente_id UUID NOT NULL,
    codigo_seguro VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    criado_em TIMESTAMP NOT NULL DEFAULT now(),
    usado_em TIMESTAMP,
    CONSTRAINT fk_ingressos_reserva FOREIGN KEY (reserva_id) REFERENCES reservas (id),
    CONSTRAINT fk_ingressos_evento FOREIGN KEY (evento_id) REFERENCES eventos (id),
    CONSTRAINT fk_ingressos_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios (id),
    CONSTRAINT uq_ingressos_codigo_seguro UNIQUE (codigo_seguro)
);

CREATE INDEX idx_ingressos_codigo_seguro ON ingressos (codigo_seguro);
CREATE INDEX idx_ingressos_cliente ON ingressos (cliente_id);
CREATE INDEX idx_ingressos_evento ON ingressos (evento_id);
