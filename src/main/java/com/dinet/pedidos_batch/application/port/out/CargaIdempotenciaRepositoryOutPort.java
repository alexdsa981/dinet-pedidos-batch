package com.dinet.pedidos_batch.application.port.out;

import com.dinet.pedidos_batch.domain.model.CargaIdempotencia;

import java.util.Optional;

public interface CargaIdempotenciaRepositoryOutPort {
    Optional<CargaIdempotencia> buscarPorLlaveYHash(String idempotencyKey, String archivoHash);
    void save(CargaIdempotencia carga);
}