package com.dinet.pedidos_batch.domain.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Validador de Pedidos")
class ValidadorPedidoTest {

    private ValidadorPedido validadorPedido;

    @BeforeEach
    void setUp() {
        validadorPedido = new ValidadorPedido();
    }

    @Nested
    @DisplayName("1. Happy Path")
    class HappyPath {

        @Test
        @DisplayName("Debería pasar la validación cuando todos los datos son correctos")
        void deberiaPasarValidacionConDatosCorrectos() {
            // Arrange
            String numeroPedido = "P100";
            String fechaFutura = LocalDate.now().plusDays(5).format(DateTimeFormatter.ISO_LOCAL_DATE);
            String estado = "PENDIENTE";
            String refrigeracion = "true";

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico(numeroPedido, fechaFutura, estado, refrigeracion);

            // Assert
            assertTrue(errores.isEmpty(), "No debería devolver errores con datos válidos");
        }
    }

    @Nested
    @DisplayName("2. Validaciones de Número de Pedido")
    class ValidacionesNumeroPedido {

        @Test
        @DisplayName("Debería fallar cuando el número de pedido es nulo")
        void deberiaFallarConNumeroPedidoNull() {
            // Arrange
            String numeroInvalido = null;
            String fechaValida = LocalDate.now().plusDays(2).toString();

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico(numeroInvalido, fechaValida, "PENDIENTE", "true");

            // Assert
            assertFalse(errores.isEmpty());
            assertTrue(errores.get(0).contains("número de pedido debe ser alfanumérico"));
        }

        @Test
        @DisplayName("Debería fallar cuando el número de pedido está vacío")
        void deberiaFallarConNumeroPedidoBlank() {
            // Arrange
            String numeroInvalido = "";
            String fechaValida = LocalDate.now().plusDays(2).toString();

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico(numeroInvalido, fechaValida, "PENDIENTE", "true");

            // Assert
            assertFalse(errores.isEmpty());
            assertTrue(errores.get(0).contains("número de pedido debe ser alfanumérico"));
        }

        @Test
        @DisplayName("Debería fallar cuando el número de pedido contiene caracteres especiales")
        void deberiaFallarConNumeroPedidoInvalido() {
            // Arrange
            String numeroInvalido = "P-100@";
            String fechaValida = LocalDate.now().plusDays(2).toString();

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico(numeroInvalido, fechaValida, "PENDIENTE", "true");

            // Assert
            assertFalse(errores.isEmpty());
            assertTrue(errores.get(0).contains("número de pedido debe ser alfanumérico"));
        }
    }

    @Nested
    @DisplayName("3. Validaciones de Fecha")
    class ValidacionesFecha {

        @Test
        @DisplayName("Debería fallar cuando el formato de la fecha es incorrecto")
        void deberiaFallarConFormatoFechaIncorrecto() {
            // Arrange
            String fechaMalFormateada = "2026/12/31";

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico("P104", fechaMalFormateada, "PENDIENTE", "true");

            // Assert
            assertFalse(errores.isEmpty());
            assertTrue(errores.get(0).contains("Formato de fecha inválido"));
        }

        @Test
        @DisplayName("Debería fallar cuando la fecha de entrega es en el pasado")
        void deberiaFallarConFechaPasada() {
            // Arrange
            String fechaPasada = LocalDate.now().minusDays(1).format(DateTimeFormatter.ISO_LOCAL_DATE);

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico("P101", fechaPasada, "CONFIRMADO", "false");

            // Assert
            assertFalse(errores.isEmpty(), "Debería devolver error por fecha pasada");
            assertTrue(errores.get(0).contains("fecha de entrega no puede ser pasada"));
        }
    }

    @Nested
    @DisplayName("4. Validaciones de Estado y Refrigeración")
    class ValidacionesEstadoYRefrigeracion {

        @Test
        @DisplayName("Debería fallar cuando el estado del pedido no existe en el Enum")
        void deberiaFallarConEstadoInvalido() {
            // Arrange
            String fechaValida = LocalDate.now().plusDays(2).toString();

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico("P102", fechaValida, "ESTADO_INVENTADO", "true");

            // Assert
            assertFalse(errores.isEmpty());
            assertTrue(errores.get(0).contains("Estado inválido"));
        }

        @Test
        @DisplayName("Debería fallar cuando el booleano de refrigeración está mal escrito")
        void deberiaFallarConBooleanoInvalido() {
            // Arrange
            String fechaValida = LocalDate.now().plusDays(2).toString();

            // Act
            List<String> errores = validadorPedido.validarFormatoBasico("P103", fechaValida, "ENTREGADO", "verdadero");

            // Assert
            assertFalse(errores.isEmpty());
            assertTrue(errores.get(0).contains("Refrigeración debe ser 'true' o 'false'"));
        }
    }
}