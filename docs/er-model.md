# Modelo entidad-relación

```mermaid
erDiagram
  CATEGORY ||--o{ PRODUCT : classifies
  SUPPLIER ||--o{ PRODUCT : supplies
  LOCATION ||--o{ PRODUCT : stores
  PRODUCT ||--o| TECHNICAL_SHEET : has
  PRODUCT ||--o{ MOVEMENT : has
  EMPLOYEE ||--o{ MOVEMENT : records
  CATEGORY {
    Long id PK
    String name "required unique"
    String code "required 3 letters"
    String description
    float maxTemperature "-30 to 50"
    int priority "1 to 5"
    boolean active
    LocalDate creationDate
  }
  SUPPLIER {
    Long id PK
    String supplierCode "required unique A-Z0-9 10-20"
    String name "required"
    String email "email"
    String phone "9 digits"
    float rating "0 to 5"
    int deliveryDays "min 1"
    boolean active
    LocalDate registrationDate
    Double latitude "-90 to 90 (map)"
    Double longitude "-180 to 180 (map)"
  }
  LOCATION {
    Long id PK
    String code "required unique A01-S03-L2"
    int aisle "required min 1"
    int shelf "required min 1"
    int level "required 1 to 10"
    float maxLoadKg "positive"
    float maxHeightCm "positive"
    boolean available
    LocalDate revisionDate
  }
  PRODUCT {
    Long id PK
    long materialCode "required unique 10+ digits"
    String description "required"
    String unitOfMeasure "UD CAJA KG M"
    float price "positive"
    int stock "min 0"
    int minStock "min 0"
    boolean active
    LocalDate registrationDate
    Long category_id FK
    Long supplier_id FK
    Long location_id FK
  }
  TECHNICAL_SHEET {
    Long id PK
    float lengthCm "required positive"
    float widthCm "required positive"
    float heightCm "required positive"
    float weightKg "required positive"
    String color
    String material
    boolean fragile
    int maxStackable "min 1"
    LocalDate revisionDate
    Long product_id FK "unique"
  }
  EMPLOYEE {
    Long id PK
    String name "required"
    String dni "required 8 digits + letter"
    String email "email"
    String position
    float salary "positive"
    int accessLevel "1 to 3"
    boolean active
    LocalDate hireDate
  }
  MOVEMENT {
    Long id PK
    String type "required ENTRY EXIT ADJUSTMENT"
    int quantity "required min 1"
    float unitPrice "positive"
    String reason
    boolean confirmed
    LocalDateTime date
    Long product_id FK
    Long employee_id FK
  }
```

## Reglas de negocio

- Los campos únicos (nombre de categoría, código de proveedor, código de ubicación, DNI del empleado y código de material del producto) no se pueden repetir: 409.
- Un producto pertenece a una categoría, un proveedor y una ubicación. Si alguno no existe, la API responde 404.
- Una ubicación puede contener varios productos; un producto está en una única ubicación.
- No se puede borrar una categoría, un proveedor o una ubicación que tenga productos: 409.
- Un producto puede tener como máximo una ficha técnica (relación 1:1 opcional): 409 si ya la tiene. Al borrar el producto se borra también su ficha técnica.
- No se puede borrar un producto ni un empleado que tengan movimientos: 409.
- El movimiento se registra indicando el `materialCode` del producto (no su id interno), y al registrarlo se actualiza el stock:
  - `ENTRY`: suma la cantidad (mínimo 1).
  - `EXIT`: resta la cantidad (mínimo 1). Si no hay stock suficiente: 400.
  - `ADJUSTMENT`: fija el stock al valor indicado (puede ser 0).
- Si no se indica `unitPrice`, el movimiento toma el precio del producto.
- Modificar o borrar un movimiento **no recalcula el stock**: los movimientos son el histórico del almacén, y para corregir el stock se registra un `ADJUSTMENT`.
- Los proveedores pueden tener coordenadas (`latitude` de -90 a 90 y `longitude` de -180 a 180) para mostrarlos en un mapa. Son opcionales y, como el resto de campos opcionales, un PUT o un PATCH sin ellas no borra las que ya había.
- Las fechas de alta (`creationDate`, `registrationDate`) y la fecha del movimiento las pone el servidor. Si no se envían, `hireDate` y `revisionDate` toman la fecha del día.
