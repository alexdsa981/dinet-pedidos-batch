package com.dinet.pedidos_batch.infrastructure.persistence.repository;

import com.dinet.pedidos_batch.infrastructure.persistence.entity.ClienteEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpringDataClienteRepository extends JpaRepository<ClienteEntity, String> {
}
