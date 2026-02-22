package com.dinet.pedidos_batch.infrastructure.persistence.adapter;

import com.dinet.pedidos_batch.application.port.out.CargaIdempotenciaRepositoryOutPort;
import com.dinet.pedidos_batch.domain.model.CargaIdempotencia;
import com.dinet.pedidos_batch.infrastructure.persistence.entity.CargaIdempotenciaEntity;
import com.dinet.pedidos_batch.infrastructure.persistence.repository.SpringDataCargaIdempotenciaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class JpaCargaIdempotenciaAdapter implements CargaIdempotenciaRepositoryOutPort {

    private final SpringDataCargaIdempotenciaRepository springRepository;

    public JpaCargaIdempotenciaAdapter(SpringDataCargaIdempotenciaRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public Optional<CargaIdempotencia> buscarPorLlaveYHash(String idempotencyKey, String archivoHash) {
        return springRepository.findByIdempotencyKeyAndArchivoHash(idempotencyKey, archivoHash)
                .map(entity -> new CargaIdempotencia(
                        entity.getId(),
                        entity.getIdempotencyKey(),
                        entity.getArchivoHash()
                ));
    }

    @Override
    public void save(CargaIdempotencia carga) {
        CargaIdempotenciaEntity entity = new CargaIdempotenciaEntity();
        entity.setId(carga.id());
        entity.setIdempotencyKey(carga.idempotencyKey());
        entity.setArchivoHash(carga.archivoHash());

        springRepository.save(entity);
    }
}
