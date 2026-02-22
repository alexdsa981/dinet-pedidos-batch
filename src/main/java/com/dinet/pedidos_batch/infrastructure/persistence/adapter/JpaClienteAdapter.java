package com.dinet.pedidos_batch.infrastructure.persistence.adapter;

import com.dinet.pedidos_batch.application.port.out.ClienteRepositoryOutPort;
import com.dinet.pedidos_batch.domain.model.Cliente;

import com.dinet.pedidos_batch.infrastructure.persistence.repository.SpringDataClienteRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
public class JpaClienteAdapter implements ClienteRepositoryOutPort {

    private final SpringDataClienteRepository springRepository;

    public JpaClienteAdapter(SpringDataClienteRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public List<Cliente> buscarPorIds(Set<String> ids) {
        return springRepository.findAllById(ids)
                .stream()
                .map(entity -> new Cliente(entity.getId(), entity.isActivo()))
                .collect(Collectors.toList());
    }
}