package com.dinet.pedidos_batch.application.service;

import com.dinet.pedidos_batch.application.dto.PedidoCsvDTO;
import com.dinet.pedidos_batch.application.dto.ResumenCargaDTO;
import com.dinet.pedidos_batch.application.dto.ResumenCargaTracker;
import com.dinet.pedidos_batch.application.port.in.CargarPedidoUseCase;
import com.dinet.pedidos_batch.application.port.out.CargaIdempotenciaRepositoryOutPort;
import com.dinet.pedidos_batch.application.port.out.ClienteRepositoryOutPort;
import com.dinet.pedidos_batch.application.port.out.LectorArchivoOutPort;
import com.dinet.pedidos_batch.application.port.out.PedidoRepositoryOutPort;
import com.dinet.pedidos_batch.application.port.out.ZonaRepositoryOutPort;
import com.dinet.pedidos_batch.application.util.HashUtil;
import com.dinet.pedidos_batch.domain.model.CargaIdempotencia;
import com.dinet.pedidos_batch.domain.model.Cliente;
import com.dinet.pedidos_batch.domain.model.EstadoPedido;
import com.dinet.pedidos_batch.domain.model.Pedido;
import com.dinet.pedidos_batch.domain.model.Zona;
import com.dinet.pedidos_batch.domain.service.ValidadorPedido;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CargarPedidoService implements CargarPedidoUseCase {

    private final CargaIdempotenciaRepositoryOutPort cargaIdempotenciaRepositoryOutPort;
    private final ClienteRepositoryOutPort clienteRepositoryOutPort;
    private final ZonaRepositoryOutPort zonaRepositoryOutPort;
    private final PedidoRepositoryOutPort pedidoRepositoryOutPort;
    private final LectorArchivoOutPort lectorArchivoOutPort;
    private final ValidadorPedido validadorPedido;

    public CargarPedidoService(CargaIdempotenciaRepositoryOutPort cargaIdempotenciaRepositoryOutPort,
                               ClienteRepositoryOutPort clienteRepositoryOutPort,
                               ZonaRepositoryOutPort zonaRepositoryOutPort,
                               PedidoRepositoryOutPort pedidoRepositoryOutPort,
                               LectorArchivoOutPort lectorArchivoOutPort) {
        this.cargaIdempotenciaRepositoryOutPort = cargaIdempotenciaRepositoryOutPort;
        this.clienteRepositoryOutPort = clienteRepositoryOutPort;
        this.zonaRepositoryOutPort = zonaRepositoryOutPort;
        this.pedidoRepositoryOutPort = pedidoRepositoryOutPort;
        this.lectorArchivoOutPort = lectorArchivoOutPort;
        this.validadorPedido = new ValidadorPedido();
    }

    @Override
    public ResumenCargaDTO procesarArchivo(byte[] archivoBytes, String idempotencyKey) {

        ResumenCargaTracker tracker = new ResumenCargaTracker();
        List<PedidoCsvDTO> pedidosParaValidarBD = new ArrayList<>();
        Set<String> clientesIds = new HashSet<>();
        Set<String> zonasIds = new HashSet<>();
        Set<String> numerosPedidosExtraidos = new HashSet<>();

        try {
            String archivoHash = HashUtil.calcularSha256(archivoBytes);
            Optional<CargaIdempotencia> cargaPrevia = cargaIdempotenciaRepositoryOutPort.buscarPorLlaveYHash(idempotencyKey, archivoHash);
            if (cargaPrevia.isPresent()) {
                tracker.registrarError("IDEMPOTENCIA", "El archivo ya fue procesado anteriormente.");
                return tracker.construirDTO();
            }

            // ==========================================
            // LECTURA Y VALIDACIÓN
            // ==========================================

            List<String[]> lineasExtraidas = lectorArchivoOutPort.extraerLineas(archivoBytes);

            if (lineasExtraidas.size() > 1000) {
                tracker.registrarError("LIMITE_EXCEDIDO", "El archivo supera el volumen máximo permitido de 1000 filas por carga.");
                return tracker.construirDTO();
            }

            int numeroLinea = 1;

            for (String[] linea : lineasExtraidas) {
                numeroLinea++;
                tracker.sumarProcesado();

                if (linea.length != 6) {
                    tracker.registrarError("ESTRUCTURA_INVALIDA", "Línea " + numeroLinea + ": Número de columnas incorrecto.");
                    continue;
                }

                String numeroPedido = linea[0].trim();
                String clienteId = linea[1].trim();
                String fechaEntrega = linea[2].trim();
                String estado = linea[3].trim();
                String zonaEntrega = linea[4].trim();
                String requiereRefrigeracion = linea[5].trim();

                List<String> erroresDeDominio = validadorPedido.validarFormatoBasico(numeroPedido, fechaEntrega, estado, requiereRefrigeracion);

                if (!erroresDeDominio.isEmpty()) {
                    for (String error : erroresDeDominio) {
                        tracker.registrarError("DATOS_INVALIDOS", "Línea " + numeroLinea + ": " + error);
                    }
                    continue;
                }

                clientesIds.add(clienteId);
                zonasIds.add(zonaEntrega);
                numerosPedidosExtraidos.add(numeroPedido);
                pedidosParaValidarBD.add(new PedidoCsvDTO(numeroLinea, numeroPedido, clienteId, fechaEntrega, estado, zonaEntrega, Boolean.parseBoolean(requiereRefrigeracion)));
            }

            // ==========================================
            // BATCHING Y REGLAS DE NEGOCIO
            // ==========================================
            List<Cliente> clientesBD = clienteRepositoryOutPort.buscarPorIds(clientesIds);
            List<Zona> zonasBD = zonaRepositoryOutPort.buscarPorIds(zonasIds);
            Set<String> numerosYaEnBD = pedidoRepositoryOutPort.buscarNumerosExistentes(numerosPedidosExtraidos);
            Set<String> numerosAceptadosEnEsteArchivo = new HashSet<>();

            Map<String, Cliente> mapaClientes = clientesBD.stream().collect(Collectors.toMap(Cliente::id, c -> c));
            Map<String, Zona> mapaZonas = zonasBD.stream().collect(Collectors.toMap(Zona::id, z -> z));

            List<Pedido> pedidosListosParaGuardar = new ArrayList<>();

            for (PedidoCsvDTO p : pedidosParaValidarBD) {
                Cliente clienteReal = mapaClientes.get(p.clienteId());
                if (clienteReal == null || !clienteReal.activo()) {
                    tracker.registrarError("CLIENTE_INVALIDO", "Línea " + p.linea() + ": Cliente no existe o está inactivo.");
                    continue;
                }

                Zona zonaReal = mapaZonas.get(p.zonaId());
                if (zonaReal == null) {
                    tracker.registrarError("ZONA_INVALIDA", "Línea " + p.linea() + ": La zona de entrega no existe.");
                    continue;
                }

                if (p.requiereRefrigeracion() && !zonaReal.soporteRefrigeracion()) {
                    tracker.registrarError("CADENA_FRIO_NO_SOPORTADA", "Línea " + p.linea() + ": El pedido requiere refrigeración, pero la zona " + p.zonaId() + " no lo soporta.");
                    continue;
                }

                if (numerosYaEnBD.contains(p.numeroPedido())) {
                    tracker.registrarError("DUPLICADO", "Línea " + p.linea() + ": El pedido " + p.numeroPedido() + " ya existe en la base de datos.");
                    continue;
                }

                if (numerosAceptadosEnEsteArchivo.contains(p.numeroPedido())) {
                    tracker.registrarError("DUPLICADO", "Línea " + p.linea() + ": El pedido " + p.numeroPedido() + " está duplicado dentro de este mismo archivo CSV.");
                    continue;
                }

                numerosAceptadosEnEsteArchivo.add(p.numeroPedido());

                Pedido pedidoValido = new Pedido(
                        UUID.randomUUID(),
                        p.numeroPedido(),
                        p.clienteId(),
                        p.zonaId(),
                        LocalDate.parse(p.fechaEntrega()),
                        EstadoPedido.valueOf(p.estado().toUpperCase()),
                        p.requiereRefrigeracion()
                );

                pedidosListosParaGuardar.add(pedidoValido);
                tracker.sumarGuardado();
            }

            // 3. BATCH INSERT
            if (!pedidosListosParaGuardar.isEmpty()) {
                pedidoRepositoryOutPort.guardarTodos(pedidosListosParaGuardar);
                log.info("Se guardaron exitosamente {} pedidos en base de datos.", pedidosListosParaGuardar.size());
            }

            CargaIdempotencia nuevaCarga = new CargaIdempotencia(UUID.randomUUID(), idempotencyKey, archivoHash);
            cargaIdempotenciaRepositoryOutPort.save(nuevaCarga);

            return tracker.construirDTO();

        } catch (Exception e) {
            log.error("Error fatal en el servicio: {}", e.getMessage(), e);
            throw new RuntimeException("Error fatal procesando el archivo: " + e.getMessage(), e);
        }
    }
}