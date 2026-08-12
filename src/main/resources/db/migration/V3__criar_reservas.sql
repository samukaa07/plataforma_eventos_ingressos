CREATE TABLE reservas (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL,
    evento_id UUID NOT NULL,
    quantidade INTEGER NOT NULL,
    valor_total NUMERIC(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    expira_em TIMESTAMP NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT now(),
    CONSTRAINT fk_reservas_cliente FOREIGN KEY (cliente_id) REFERENCES usuarios (id),
    CONSTRAINT fk_reservas_evento FOREIGN KEY (evento_id) REFERENCES eventos (id),
    CONSTRAINT chk_reservas_quantidade CHECK (quantidade > 0)
);

CREATE INDEX idx_reservas_cliente ON reservas (cliente_id);
CREATE INDEX idx_reservas_evento ON reservas (evento_id);
CREATE INDEX idx_reservas_status ON reservas (status);
