package com.dinet.pedidos_batch.infrastructure.persistence.adapter;

import com.dinet.pedidos_batch.application.port.out.PedidoRepositoryOutPort;
import com.dinet.pedidos_batch.domain.model.Pedido;
import com.dinet.pedidos_batch.infrastructure.persistence.entity.PedidoEntity;
import com.dinet.pedidos_batch.infrastructure.persistence.repository.SpringDataPedidoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class JpaPedidoAdapter implements PedidoRepositoryOutPort {

    private final SpringDataPedidoRepository springRepository;

    public JpaPedidoAdapter(SpringDataPedidoRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public void guardarTodos(List<Pedido> pedidos) {
        List<PedidoEntity> entidades = pedidos.stream()
                .map(p -> {
                    PedidoEntity entity = new PedidoEntity();
                    entity.setId(p.id());
                    entity.setNumeroPedido(p.numeroPedido());
                    entity.setClienteId(p.clienteId());
                    entity.setZonaId(p.zonaId());
                    entity.setFechaEntrega(p.fechaEntrega());
                    entity.setEstado(p.estado());
                    entity.setRequiereRefrigeracion(p.requiereRefrigeracion());
                    return entity;
                })
                .collect(Collectors.toList());

        springRepository.saveAll(entidades);
    }

    @Override
    public Set<String> buscarNumerosExistentes(Set<String> numerosPedidos) {
        if (numerosPedidos == null || numerosPedidos.isEmpty()) {
            return Set.of();
        }
        return springRepository.encontrarNumerosExistentes(numerosPedidos);
    }
}