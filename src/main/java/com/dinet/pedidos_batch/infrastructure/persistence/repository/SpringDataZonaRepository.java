package com.dinet.pedidos_batch.infrastructure.persistence.repository;

import com.dinet.pedidos_batch.infrastructure.persistence.entity.ZonaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataZonaRepository extends JpaRepository<ZonaEntity, String> {
}
