package com.dinet.pedidos_batch.application.dto;

public record PedidoCsvDTO (
        int linea,
        String numeroPedido,
        String clienteId,
        String fechaEntrega,
        String estado,
        String zonaId,
        boolean requiereRefrigeracion
) {
}
