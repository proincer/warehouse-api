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

- Un producto está en una única ubicación; una ubicación puede contener varios productos.
- Un producto puede tener como máximo una ficha técnica (relación 1:1 opcional).
- Al registrar un movimiento se actualiza el stock del producto:
    - `ENTRY`: suma la cantidad.
    - `EXIT`: resta la cantidad (error 400 si no hay stock suficiente).
    - `ADJUSTMENT`: fija el stock al valor indicado.
- El movimiento se registra indicando el `materialCode` del producto (no su id interno).