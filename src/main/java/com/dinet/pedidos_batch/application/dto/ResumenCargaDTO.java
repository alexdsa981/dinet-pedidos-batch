package com.dinet.pedidos_batch.application.dto;


import java.util.List;
import java.util.Map;

public record ResumenCargaDTO(
        int totalProcesados,
        int guardados,
        int conError,
        List<String> detalleErrores,
        Map<String, Integer> erroresPorTipo
) {
}