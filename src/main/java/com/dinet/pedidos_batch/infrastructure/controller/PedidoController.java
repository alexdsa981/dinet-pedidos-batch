package com.dinet.pedidos_batch.infrastructure.controller;

import com.dinet.pedidos_batch.application.dto.ApiErrorResponse;
import com.dinet.pedidos_batch.application.dto.ResumenCargaDTO;
import com.dinet.pedidos_batch.application.port.in.CargarPedidoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/pedidos")
@Tag(name = "Pedidos Batch", description = "Operaciones de carga masiva de pedidos")
public class PedidoController{

    private final CargarPedidoUseCase cargarPedidoUseCase;

    public PedidoController(CargarPedidoUseCase cargarPedidoUseCase) {
        this.cargarPedidoUseCase = cargarPedidoUseCase;
    }
    @Operation(
            summary = "Cargar pedidos desde CSV",
            description = "Procesa un archivo CSV, valida reglas de negocio, y realiza inserción en lote (Batch)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Archivo procesado (puede contener errores de validación internos)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ResumenCargaDTO.class))),
            @ApiResponse(responseCode = "400", description = "Error en la petición (ej. falta el header o el archivo)",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class))),
            @ApiResponse(responseCode = "500", description = "Error interno del servidor",
                    content = @Content(mediaType = "application/json", schema = @Schema(implementation = ApiErrorResponse.class)))
    })
    @PostMapping(value = "/cargar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumenCargaDTO> cargarPedidos(
            @Parameter(description = "Archivo CSV con los pedidos (máx. 1000 filas)", required = true)
            @RequestParam("file") MultipartFile file,
            @Parameter(description = "Llave única para garantizar la idempotencia de la carga", required = true)
            @RequestHeader("Idempotency-Key") String idempotencyKey) throws Exception {

        if (file.isEmpty()) {
            ResumenCargaDTO respuestaError = new ResumenCargaDTO(
                    0, 0, 1,
                    List.of("El archivo CSV adjunto está vacío o no es válido."),
                    Map.of("ARCHIVO_VACIO", 1)
            );
            return ResponseEntity.badRequest().body(respuestaError);
        }
        byte[] archivoBytes = file.getBytes();
        ResumenCargaDTO resultado = cargarPedidoUseCase.procesarArchivo(archivoBytes, idempotencyKey);

        return ResponseEntity.ok(resultado);
    }
}