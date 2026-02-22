package com.dinet.pedidos_batch.infrastructure.persistence.repository;

import com.dinet.pedidos_batch.infrastructure.persistence.entity.PedidoEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface SpringDataPedidoRepository extends JpaRepository<PedidoEntity, Long> {
    @Query("SELECT p.numeroPedido FROM PedidoEntity p WHERE p.numeroPedido IN :numeros")
    Set<String> encontrarNumerosExistentes(@Param("numeros") Set<String> numeros);
}
