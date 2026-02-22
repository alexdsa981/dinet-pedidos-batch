package com.dinet.pedidos_batch.application.port.out;

import com.dinet.pedidos_batch.domain.model.Pedido;

import java.util.List;
import java.util.Set;

public interface PedidoRepositoryOutPort {
    void guardarTodos(List<Pedido> pedidos);
    Set<String> buscarNumerosExistentes(Set<String> numerosPedidos);
}
