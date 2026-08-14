# Booking Request API - Prueba Técnica Imports

API REST para gestionar solicitudes de embarque (`BookingRequest`) utilizadas en procesos de importación.

## Stack

- Java 17
- Spring Boot 3.5.x
- Spring Web
- Spring Data JPA / Hibernate
- PostgreSQL
- Maven
- JUnit 5 + Mockito
- Lombok

## Arquitectura

```text
src/main/java/cl/imports/booking
├── controller
├── dto
├── domain
├── exception
├── repository
└── service
```

Se utiliza una separación Controller -> Service -> Repository, DTOs para entrada/salida y reglas de negocio centralizadas en la capa Service.

## Requisitos previos

- JDK 17
- Maven 3.9+
- PostgreSQL 15+
- Git (opcional)

## Base de datos

Crear la base de datos:

```sql
CREATE DATABASE booking_db;
```

Luego ejecutar:

```bash
psql -U postgres -d booking_db -f sql/schema.sql
```

El script crea las tablas y tres proveedores iniciales.

Por defecto `application.properties` usa:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/booking_db
spring.datasource.username=postgres
spring.datasource.password=postgres
```

Cambiar usuario/password según la instalación local.

## Ejecutar

```bash
mvn clean install
mvn spring-boot:run
```

API:

```text
http://localhost:8080
```

## Tests

```bash
mvn test
```

Los tests cubren, entre otros:

- cálculo de `totalAmount`
- validación de fechas
- transición DRAFT -> CONFIRMED
- transición DRAFT -> CANCELLED
- transición CONFIRMED -> CANCELLED
- bloqueo de transiciones desde CANCELLED
- bloqueo de actualización cuando no está en DRAFT

Ejecutaar Test : 

- mvn clean test

Resultado esperado:

-Tests run: 7
-Failures: 0
-Errors: 0
-BUILD SUCCESS

## Ejecutar Aplicacion 

- mvn spring-boot:run

La API quedará disponible en:

-http://localhost:8080


## Endpoints

### GET /api/bookings

Sin filtros:

```http
GET http://localhost:8080/api/bookings
```

Con filtros:

```http
GET http://localhost:8080/api/bookings?taxId=76.123.456-7&status=DRAFT&freightMode=SEA&dateFrom=2026-01-01&dateTo=2026-12-31
```

También permite:

```text
bookingCode
status = DRAFT | CONFIRMED | CANCELLED
freightMode = AIR | SEA | ROAD
```

### POST /api/bookings

Ejemplo:

```json
{
  "bookingCode": "BK-2026-0001",
  "issueDate": "2026-08-12",
  "expirationDate": "2026-09-12",
  "currency": "USD",
  "incotermCode": "FOB",
  "freightMode": "SEA",
  "originCountry": "China",
  "destinationCountry": "Chile",
  "fobValue": 12500.00,
  "taxId": "76.123.456-7",
  "items": [
    {
      "sku": "SKU-001",
      "description": "Notebook 15 pulgadas",
      "quantity": 10,
      "unitPrice": 800.00
    }
  ]
}
```

`totalAmount` no se recibe desde el cliente. El backend calcula:

```text
quantity * unitPrice
```

### GET /api/bookings/{id}

```http
GET http://localhost:8080/api/bookings/1
```

### PATCH /api/bookings/{id}

Solo DRAFT:

```json
{
  "issueDate": "2026-08-13",
  "expirationDate": "2026-09-20",
  "fobValue": 13000.00,
  "currency": "USD"
}
```

### PATCH /api/bookings/{id}/status

Confirmar:

```json
{
  "status": "CONFIRMED"
}
```

Cancelar:

```json
{
  "status": "CANCELLED"
}
```

Transiciones:

```text
DRAFT     -> CONFIRMED
DRAFT     -> CANCELLED
CONFIRMED -> CANCELLED
```

### DELETE /api/bookings/{id}

Soft delete:

```http
DELETE http://localhost:8080/api/bookings/1
```

No se elimina físicamente. Se actualiza:

```text
active = false
```

Solo se permite en `DRAFT` o `CANCELLED`.

## Postman

Importar:

```text
postman/booking-request.json
```

La colección incluye:

- listar
- listar con filtros
- obtener por ID
- crear
- actualizar
- cambiar estado
- soft delete

## Decisiones de diseño

### Soft delete

Los registros se conservan para trazabilidad. Las consultas de negocio solo consideran `active = true`.

### Enum

Los valores controlados se modelan como enums:

- `IncotermCode`
- `FreightMode`
- `BookingStatus`

Se almacenan como texto mediante `EnumType.STRING`.

### Total de ítems

El cliente solo envía:

```text
quantity
unitPrice
```

El backend calcula:

```text
totalAmount = quantity * unitPrice
```

### Proveedor

El POST recibe `taxId`, busca el proveedor existente y genera la relación FK. No se permite crear un proveedor desde el endpoint de booking.

## Licencia

Proyecto desarrollado como solución de prueba técnica.
