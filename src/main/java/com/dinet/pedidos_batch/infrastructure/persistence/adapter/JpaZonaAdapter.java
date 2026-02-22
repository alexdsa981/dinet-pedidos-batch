package com.dinet.pedidos_batch.infrastructure.persistence.adapter;

import com.dinet.pedidos_batch.application.port.out.ZonaRepositoryOutPort;
import com.dinet.pedidos_batch.domain.model.Zona;

import com.dinet.pedidos_batch.infrastructure.persistence.repository.SpringDataZonaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class JpaZonaAdapter implements ZonaRepositoryOutPort {

    private final SpringDataZonaRepository springRepository;

    public JpaZonaAdapter(SpringDataZonaRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public List<Zona> buscarPorIds(Set<String> ids) {
        return springRepository.findAllById(ids)
                .stream()
                .map(entity -> new Zona(entity.getId(), entity.isSoporteRefrigeracion()))
                .collect(Collectors.toList());
    }
}