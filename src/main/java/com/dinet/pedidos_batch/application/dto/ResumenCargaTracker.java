package com.dinet.pedidos_batch.application.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResumenCargaTracker {
    private int totalProcesados = 0;
    private int guardados = 0;
    private int conError = 0;
    private final List<String> detalleErrores = new ArrayList<>();
    private final Map<String, Integer> erroresPorTipo = new HashMap<>();

    public void sumarProcesado() {
        this.totalProcesados++;
    }
    public void sumarGuardado() {
        this.guardados++;
    }

    public void registrarError(String tipoError, String mensajeDetalle) {
        this.conError++;
        this.detalleErrores.add(mensajeDetalle);
        this.erroresPorTipo.put(tipoError, this.erroresPorTipo.getOrDefault(tipoError, 0) + 1);
    }

    public ResumenCargaDTO construirDTO() {
        return new ResumenCargaDTO(totalProcesados, guardados, conError, detalleErrores, erroresPorTipo);
    }
}