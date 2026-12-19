# Warehouse API

API REST para la gestión de un almacén con estanterías (pasillos, estanterías y alturas): productos, ubicaciones, proveedores, categorías, fichas técnicas, empleados y movimientos de stock.

Actividad de Aprendizaje 1 – Acceso a Datos – Fundación San Valero (curso 2026-2027).

## Tecnologías

- Java 25
- Spring Boot 4.2 (Web MVC, Data JPA, Validation)
- MariaDB 12
- Lombok y ModelMapper
- Maven

## Modelo de datos

Ver [docs/er-model.md](docs/er-model.md).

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

## Flujo de trabajo Git

- `main`: versiones entregadas.
- `develop`: integración.
- `feature/*`: una rama por funcionalidad, integrada en `develop` mediante Pull Request.