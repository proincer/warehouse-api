# Warehouse API

API REST para la gestión de un almacén con estanterías (pasillos, estanterías y alturas): categorías, proveedores, ubicaciones, empleados, productos, fichas técnicas y movimientos de stock. Está pensada para ser consumida por una aplicación Android.

Actividad de Aprendizaje 1 – Acceso a Datos – Fundación San Valero (curso 2026-2027).

## Tecnologías

- Java 25
- Spring Boot 4.2 (Web MVC, Data JPA, Validation)
- MariaDB 12
- Lombok y ModelMapper
- Maven
- WireMock 3.3.1 (API mock)
- Postman (colección de pruebas)

## Contenido del repositorio

| Ruta | Contenido |
|---|---|
| `src/` | Código de la API |
| `warehouse.yaml` | Especificación OpenAPI 3.0 de la API |
| `mock/` | API mock con WireMock (`mappings/` y `__files/`) |
| `postman/warehouse-api.postman_collection.json` | Colección de Postman para el Runner |
| `docs/er-model.md` | Modelo entidad-relación y reglas de negocio |

## Puertos

| Servicio | Puerto |
|---|---|
| API (Spring Boot) | 8080 |
| Mock (WireMock) | 8081 |
| MariaDB | 3307 |

## Puesta en marcha

### 1. Base de datos

La API espera MariaDB en **localhost:3307**. Si tu servidor usa otro puerto (por ejemplo 3306), cámbialo en `src/main/resources/application.yaml`.

Ejecuta como `root`:

```sql
CREATE DATABASE IF NOT EXISTS warehouse;
CREATE USER IF NOT EXISTS 'warehouse_user'@'localhost' IDENTIFIED BY 'warehouse_password';
GRANT ALL PRIVILEGES ON warehouse.* TO 'warehouse_user'@'localhost';
FLUSH PRIVILEGES;
```

Las tablas las crea Hibernate automáticamente al arrancar (`ddl-auto: update`).

### 2. Arrancar la API

```bash
./mvnw spring-boot:run
```

O desde IntelliJ ejecutando `WarehouseApplication`. La API queda disponible en `http://localhost:8080`.

### 3. Arrancar el mock (opcional)

```bash
cd mock
java -jar wiremock-standalone-3.3.1.jar --port 8081
```

El mock responde a los mismos endpoints que la API. Cada caso se provoca con un valor fijo:

| Valor | Respuesta |
|---|---|
| id `1` | 200 (y 409 en DELETE si tiene datos relacionados) |
| id `2` | 204 en DELETE |
| id `99` | 404 |
| id `abc` | 400 |
| id `500` | 500 |
| Cuerpo sin el campo obligatorio principal | 400 |
| Valor único repetido (por ejemplo `"name": "Tornillería"`) | 409 |
| `"name": "error500"` (o el campo de texto principal) | 500 |
| `POST /movements` con `"type": "EXIT"` y `"quantity": 9999` | 400 (sin stock) |

Las reglas cargadas se pueden consultar en `http://localhost:8081/__admin/mappings`.

### 4. Probar con Postman

1. Importa `postman/warehouse-api.postman_collection.json`.
2. Con la API arrancada, ejecuta la colección completa con el **Runner** (*Run collection*).

Cada carpeta crea sus propios datos, los prueba y los borra al final, así que la colección se puede ejecutar tantas veces como se quiera. La variable de colección `baseUrl` indica a qué servidor se lanzan las peticiones (`http://localhost:8081` para el mock).

## Endpoints

Todas las entidades tienen las operaciones CRUD y, además, PATCH para modificar solo algunos atributos:

| Método | Ruta | Respuestas |
|---|---|---|
| GET | `/{recurso}` (con filtros opcionales) | 200, 400, 500 |
| GET | `/{recurso}/{id}` | 200, 400, 404, 500 |
| POST | `/{recurso}` | 201, 400, 404\*, 409, 500 |
| PUT | `/{recurso}/{id}` | 200, 400, 404, 409, 500 |
| PATCH | `/{recurso}/{id}` (solo los campos que cambian) | 200, 400, 404, 409, 500 |
| DELETE | `/{recurso}/{id}` | 204, 400, 404, 409, 500 |

\* 404 cuando una entidad relacionada indicada en el cuerpo no existe.

En el PATCH solo se envían los campos que se quieren cambiar (por ejemplo `{"price": 13.5}`); los que no se envían conservan su valor, y se aplican las mismas validaciones que en el POST y el PUT.

| Recurso | Filtros (GET) |
|---|---|
| `/categories` | `name`, `active`, `priority` |
| `/suppliers` | `name`, `active`, `maxDeliveryDays` |
| `/locations` | `aisle`, `shelf`, `available` |
| `/employees` | `name`, `position`, `active` |
| `/products` | `description`, `categoryId`, `active` |
| `/technical-sheets` | `fragile`, `material`, `color` |
| `/movements` | `type`, `materialCode`, `employeeId` |

Los filtros de texto buscan coincidencias parciales y se pueden combinar. Los proveedores incluyen además sus coordenadas (`latitude` y `longitude`, opcionales) para mostrarlos en un mapa. La especificación completa está en `warehouse.yaml` (se puede visualizar en https://editor.swagger.io).

### Consultas (JPQL y SQL nativo)

| Endpoint | Qué devuelve | Consulta |
|---|---|---|
| `GET /products/low-stock` | Productos activos con el stock por debajo del mínimo, de menor a mayor stock | JPQL (`ProductRepository.findLowStock`) |
| `GET /categories/stock-summary` | Por cada categoría: nº de productos activos, unidades en stock y valor del stock (stock × precio) | SQL nativo con `LEFT JOIN` y `GROUP BY` (`CategoryRepository.getStockSummary`) |
| `GET /movements/between?from=2026-12-01&to=2026-12-31` | Movimientos entre dos fechas (ambas obligatorias, formato `yyyy-MM-dd`; 400 si faltan, si no son fechas o si `from` es posterior a `to`) | JPQL con parámetros (`MovementRepository.findBetweenDates`) |

### Formato de los errores

```json
{
  "errorCode": 400,
  "errorMessage": "Validation error",
  "errors": {
    "name": "Name is required"
  }
}
```

## Reglas de negocio

Ver [docs/er-model.md](docs/er-model.md#reglas-de-negocio).

## Flujo de trabajo Git

Se sigue Git Flow:

- `main`: versiones entregadas (etiquetas `v1.0.0`, `v2.0.0`).
- `develop`: integración.
- `feature/*`: una rama por funcionalidad, integrada en `develop` mediante Pull Request.
- `release/*`: preparación de cada entrega antes de integrarla en `main`.
