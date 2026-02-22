package com.dinet.pedidos_batch.application.dto;

import java.util.List;

public record ApiErrorResponse(
        String code,
        String message,
        List<String> details,
        String correlationId
) {}