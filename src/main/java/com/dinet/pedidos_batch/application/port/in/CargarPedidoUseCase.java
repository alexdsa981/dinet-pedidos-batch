package com.dinet.pedidos_batch.application.port.in;

import com.dinet.pedidos_batch.application.dto.ResumenCargaDTO;

public interface CargarPedidoUseCase {
    ResumenCargaDTO procesarArchivo(byte[] archivoBytes, String idempotencyKey);
}