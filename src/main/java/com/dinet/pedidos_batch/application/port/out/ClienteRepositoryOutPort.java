package com.dinet.pedidos_batch.application.port.out;

import com.dinet.pedidos_batch.domain.model.Cliente;

import java.util.List;
import java.util.Set;

public interface ClienteRepositoryOutPort {
    List<Cliente> buscarPorIds(Set<String> ids);
}

