CREATE TABLE eventos (
    id UUID PRIMARY KEY,
    titulo VARCHAR(200) NOT NULL,
    descricao TEXT,
    imagem_url VARCHAR(500),
    id_externo VARCHAR(50),
    tipo_evento VARCHAR(20) NOT NULL DEFAULT 'FILME',
    data_hora TIMESTAMP NOT NULL,
    local VARCHAR(200) NOT NULL,
    capacidade INTEGER NOT NULL,
    ingressos_disponiveis INTEGER NOT NULL,
    preco_ingresso NUMERIC(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    criado_em TIMESTAMP NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMP NOT NULL DEFAULT now(),
    organizador_id UUID NOT NULL,
    CONSTRAINT fk_eventos_organizador FOREIGN KEY (organizador_id) REFERENCES usuarios (id),
    CONSTRAINT chk_eventos_capacidade CHECK (capacidade > 0),
    CONSTRAINT chk_eventos_preco CHECK (preco_ingresso >= 0),
    CONSTRAINT chk_eventos_disponiveis CHECK (ingressos_disponiveis >= 0)
);

CREATE INDEX idx_eventos_status ON eventos (status);
CREATE INDEX idx_eventos_data_hora ON eventos (data_hora);
CREATE INDEX idx_eventos_organizador ON eventos (organizador_id);
