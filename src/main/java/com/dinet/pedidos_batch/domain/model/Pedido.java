package com.dinet.pedidos_batch.domain.model;

import java.time.LocalDate;
import java.util.UUID;

public record Pedido(
        UUID id,
        String numeroPedido,
        String clienteId,
        String zonaId,
        LocalDate fechaEntrega,
        EstadoPedido estado,
        boolean requiereRefrigeracion
) {
}
