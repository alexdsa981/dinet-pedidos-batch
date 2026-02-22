package com.dinet.pedidos_batch.domain.service;

import com.dinet.pedidos_batch.domain.model.EstadoPedido;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ValidadorPedido {

    private static final ZoneId ZONA_LIMA = ZoneId.of("America/Lima");
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public List<String> validarFormatoBasico(String numeroPedido, String fechaStr, String estadoStr, String requiereRefrigStr) {
        List<String> errores = new ArrayList<>();

        if (numeroPedido == null || numeroPedido.trim().isEmpty() || !numeroPedido.matches("^[a-zA-Z0-9]+$")) {
            errores.add("El número de pedido debe ser alfanumérico.");
        }

        try {
            LocalDate fechaEntrega = LocalDate.parse(fechaStr.trim(), FORMATO_FECHA);
            LocalDate hoyEnLima = LocalDate.now(ZONA_LIMA);

            if (fechaEntrega.isBefore(hoyEnLima)) {
                errores.add("La fecha de entrega no puede ser pasada (Hora Lima).");
            }
        } catch (DateTimeParseException e) {
            errores.add("Formato de fecha inválido. Debe ser YYYY-MM-DD.");
        }

        try {
            EstadoPedido.valueOf(estadoStr.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            errores.add("Estado inválido. Debe ser PENDIENTE, CONFIRMADO o ENTREGADO.");
        }

        String refri = requiereRefrigStr.trim().toLowerCase();
        if (!refri.equals("true") && !refri.equals("false")) {
            errores.add("Refrigeración debe ser 'true' o 'false'.");
        }

        return errores;
    }
}