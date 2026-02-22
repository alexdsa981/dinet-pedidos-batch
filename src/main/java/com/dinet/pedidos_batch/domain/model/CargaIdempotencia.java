package com.dinet.pedidos_batch.domain.model;

import java.util.UUID;

public record CargaIdempotencia(
    UUID id,
    String idempotencyKey,
    String archivoHash
) {
}
