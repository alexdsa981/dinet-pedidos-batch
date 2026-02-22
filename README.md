# API de Carga Masiva de Pedidos - DINET

Microservicio desarrollado en **Java 21** y **Spring Boot 3**,
implementado bajo los principios de **Arquitectura Hexagonal (Ports and
Adapters)**.\
Permite la carga masiva (Batch) de pedidos mediante archivos CSV,
aplicando validaciones de dominio, control de idempotencia y seguridad
basada en OAuth2 (JWT).

------------------------------------------------------------------------

## 1. Stack Tecnológico

-   Java 21
-   Spring Boot 3.x
-   Spring Data JPA / Hibernate
-   PostgreSQL
-   Flyway (Versionamiento de Base de Datos)
-   Spring Security (OAuth2 Resource Server - JWT Mock)
-   OpenAPI 3 / Swagger
-   OpenCSV
-   JUnit 5

------------------------------------------------------------------------

## 2. Arquitectura y Principios de Diseño

### 2.1 Arquitectura Hexagonal

El proyecto desacopla completamente el dominio de los detalles de
infraestructura:

-   El **Dominio** contiene reglas de negocio puras (validaciones de
    fecha, estados, formatos).
-   Los **Adapters** implementan persistencia (JPA), controladores REST
    y lectura de archivos CSV.
-   Los **Ports** definen contratos que permiten intercambiar
    implementaciones sin afectar la lógica central.

Este enfoque garantiza mantenibilidad, testabilidad y bajo acoplamiento.

### 2.2 Idempotencia Transaccional

Se implementa un mecanismo basado en:

-   Header `Idempotency-Key`
-   Hash SHA-256 del contenido del archivo

Comportamiento:

-   Si se envía el mismo archivo con la misma llave → la operación es
    rechazada.
-   Si cambia el contenido del archivo (hash distinto) → se permite el
    reproceso.

Esto evita duplicidad de cargas y garantiza consistencia.

### 2.3 Validación por Fases (Fail-Fast Parcial)

El procesamiento sigue una estrategia por fases:

1.  Validación estructural (formato, fechas, campos obligatorios).
2.  Validación contra catálogos (clientes y zonas).
3.  Persistencia.

Si una fila falla en validación básica, se evita realizar consultas
innecesarias a base de datos para esa línea, optimizando recursos.

### 2.4 Supuestos
Dado que algunos escenarios no estaban estrictamente detallados en el requerimiento, se asumió lo siguiente:
-   **Formato Vacío:** Si el CSV omite un valor (ej. `,,`), se interpreta como un texto vacío `""` y la validación de base de datos se encarga de rechazarlo de forma natural por no existir en el catálogo.
-   **Tolerancia a Fallos:** Se priorizó el procesamiento máximo. Si una fila es inválida, se registra en el reporte de errores, pero el proceso general no se detiene; se continúan validando e insertando las filas correctas del resto del archivo.
-   **Servidor de Autorización:** Aunque la API funciona como un OAuth2 Resource Server, para facilitar la ejecución y evaluación local sin depender de infraestructuras externas, se optó por implementar un controlador de autenticación simulado (`/auth/token`) que actúa como Authorization Server y emite los JWT válidos.
------------------------------------------------------------------------

## 3. Estrategia de Procesamiento Batch

Para asegurar rendimiento y evitar problemas de memoria:

### 3.1 Consulta de Catálogos en Lote

-   Se extraen IDs únicos desde el CSV.
-   Se ejecuta una única consulta `WHERE id IN (...)` por catálogo.
-   Se evita el antipatrón N+1.

### 3.2 Inserción Batch Configurable

Configuración aplicada:

``` properties
spring.jpa.properties.hibernate.jdbc.batch_size=500
spring.jpa.properties.hibernate.order_inserts=true
```

Hibernate agrupa sentencias `INSERT` en bloques de 500, reduciendo
viajes a base de datos.

### 3.3 Límite de Seguridad

Se estableció un límite máximo de **1000 filas por archivo**.\
Cualquier archivo que exceda este umbral es rechazado inmediatamente.

------------------------------------------------------------------------

## 4. Configuración y Ejecución Local

### 4.1 Requisitos

-   Java 21
-   Maven
-   PostgreSQL (puerto 5433)

### 4.2 Base de Datos

Crear una base de datos vacía en PostgreSQL.

Flyway ejecutará automáticamente las migraciones al iniciar la
aplicación, creando las tablas:

-   pedidos
-   clientes
-   zonas
-   cargas_idempotencia

Configurar credenciales en:

`src/main/resources/application.properties`

``` properties
spring.datasource.url=jdbc:postgresql://localhost:5432/dinet_pedidos
spring.datasource.username=TU_USUARIO
spring.datasource.password=TU_PASSWORD
```

### 4.3 Ejecución

Desde la raíz del proyecto:

``` bash
mvn spring-boot:run
```

La aplicación quedará disponible en:

http://localhost:8080

------------------------------------------------------------------------

## 5. Seguridad y Pruebas

La API funciona como un OAuth2 Resource Server simulando autenticación
JWT.

Se incluye una colección Postman:

`Dinet_Pedidos_Batch_Postman.json`

### Flujo de prueba manual

1.  Acceder a Swagger:

    http://localhost:8080/swagger-ui/index.html

2.  Ejecutar endpoint público:

    `GET /auth/token`

    Copiar el `access_token` generado (vigencia: 1 hora).

3.  Autorizar en Swagger mediante el botón "Authorize" y pegar el token.

4.  Ejecutar:
    `POST /pedidos/cargar`
    -   Adjuntar un archivo CSV válido (se incluyen archivos de ejemplo listos para usar en la carpeta `/samples` de este repositorio).
    -   Enviar header `Idempotency-Key` con un valor único (ejemplo: llave-unica-001).

------------------------------------------------------------------------

## 6. Observabilidad

Se integró `logstash-logback-encoder`. Los logs se emiten en formato JSON estructurado e incluyen:

-   Nivel de log y Timestamp
-   `correlationId` (para trazabilidad única de cada request/respuesta)
-   Información contextual de la operación

Este formato estandarizado está listo para ser ingerido por herramientas de monitoreo.

------------------------------------------------------------------------

## 7. Consideraciones Técnicas

-   El dominio mantiene 100% de cobertura de pruebas unitarias.
-   No existe dependencia directa del dominio con frameworks externos.
-   El diseño prioriza extensibilidad y escalabilidad.
