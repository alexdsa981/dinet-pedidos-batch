package com.dinet.pedidos_batch.application.port.out;

import java.util.List;

public interface LectorArchivoOutPort {
    List<String[]> extraerLineas(byte[] archivoBytes);
}