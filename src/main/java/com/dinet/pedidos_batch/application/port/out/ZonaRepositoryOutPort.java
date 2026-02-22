package com.dinet.pedidos_batch.application.port.out;

import com.dinet.pedidos_batch.domain.model.Zona;

import java.util.List;
import java.util.Set;

public interface ZonaRepositoryOutPort {
    List<Zona> buscarPorIds(Set<String> ids);
}
