CREATE TABLE clientes (
    id VARCHAR(255) PRIMARY KEY,
    activo BOOLEAN NOT NULL
);

CREATE TABLE zonas (
    id VARCHAR(255) PRIMARY KEY,
    soporte_refrigeracion BOOLEAN NOT NULL
);

CREATE TABLE cargas_idempotencia (
    id UUID PRIMARY KEY,
    idempotency_key VARCHAR(255) NOT NULL,
    archivo_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_idempotencia UNIQUE (idempotency_key, archivo_hash)
);

CREATE TABLE pedidos (
    id UUID PRIMARY KEY,
    numero_pedido VARCHAR(255) NOT NULL,
    cliente_id VARCHAR(255) NOT NULL,
    zona_id VARCHAR(255) NOT NULL,
    fecha_entrega DATE NOT NULL,
    estado VARCHAR(50) NOT NULL CHECK (estado IN ('PENDIENTE', 'CONFIRMADO', 'ENTREGADO')),
    requiere_refrigeracion BOOLEAN NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_numero_pedido UNIQUE (numero_pedido),

    CONSTRAINT fk_pedidos_cliente FOREIGN KEY (cliente_id) REFERENCES clientes(id),
    CONSTRAINT fk_pedidos_zona FOREIGN KEY (zona_id) REFERENCES zonas(id)
);

CREATE INDEX idx_pedidos_estado_fecha ON pedidos(estado, fecha_entrega);