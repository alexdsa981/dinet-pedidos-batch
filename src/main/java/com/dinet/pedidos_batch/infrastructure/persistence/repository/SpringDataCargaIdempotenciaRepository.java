package com.dinet.pedidos_batch.infrastructure.persistence.repository;

import com.dinet.pedidos_batch.infrastructure.persistence.entity.CargaIdempotenciaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SpringDataCargaIdempotenciaRepository extends JpaRepository<CargaIdempotenciaEntity, Long> {
    Optional<CargaIdempotenciaEntity> findByIdempotencyKeyAndArchivoHash(String idempotencyKey, String archivoHash);
}
