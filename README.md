# Orders Management REST API

A comprehensive REST API for managing orders with pagination, filtering, and full CRUD operations. Built with Spring Boot 3.2, Java 17, and modern Java technologies.

## Features

- **Complete CRUD Operations** - Create, Read, Update, Delete orders
- **Pagination with Offset** - 1-indexed pages, configurable limit (max 100), offset in every response
- **Advanced Filtering** - Filter by status, amount range, date range on the main listing endpoint
- **Sort Field Whitelist** - Only valid entity fields accepted; injection attempts rejected with 400
- **Order Status Management** - Track orders through multiple states
- **Order Items Management** - Handle multiple items per order
- **Comprehensive Error Handling** - Typed exception handlers for 400/404/409/500
- **Input Validation** - Bean validation + range/bound guards with clear error messages
- **API Documentation** - Swagger/OpenAPI 3.0 integration
- **Logging** - Structured logging with SLF4J
- **Database Agnostic** - H2 for development, MySQL-ready for production with DB indexes

## Technology Stack

| Layer | Technology |
|---|---|
| Framework | Spring Boot 3.2.0 |
| Language | Java 17 |
| Database | H2 (Dev) / MySQL 8 (Prod) |
| ORM | JPA / Hibernate |
| Build | Maven |
| Mapping | MapStruct 1.5.5 |
| Validation | Jakarta Bean Validation |
| Documentation | Springdoc OpenAPI (Swagger UI) |
| Logging | SLF4J + Logback |
| Testing | JUnit 5, Mockito, MockMvc |

## Project Structure

```
orders-api/
├── src/main/java/com/epam/orders/
│   ├── OrdersApiApplication.java
│   ├── controller/
│   │   └── OrderController.java
│   ├── service/
│   │   ├── OrderService.java
│   │   └── impl/OrderServiceImpl.java
│   ├── repository/
│   │   ├── OrderRepository.java
│   │   └── OrderItemRepository.java
│   ├── entity/
│   │   ├── Order.java                  # Indexed on status, createdAt, totalAmount
│   │   ├── OrderItem.java
│   │   └── OrderStatus.java
│   ├── dto/
│   │   ├── OrderDTO.java
│   │   ├── OrderItemDTO.java
│   │   ├── PageResponseDTO.java        # Includes offset field
│   │   └── ErrorResponseDTO.java
│   ├── mapper/
│   │   └── OrderMapper.java
│   ├── filter/
│   │   └── OrderFilter.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── OrderNotFoundException.java
│   │   └── DuplicateOrderException.java
│   └── config/
│       └── DataInitializationConfig.java
├── src/main/resources/
│   ├── application.properties          # Dev configuration (H2)
│   └── application-prod.properties     # Prod configuration (MySQL)
└── pom.xml
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8+
- MySQL 8.0+ (production only)

### Run (Development)

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

### Run (Production)

```bash
export SPRING_PROFILES_ACTIVE=prod
export DB_PASSWORD=<your_password>
mvn spring-boot:run
```

### Build & Test

```bash
mvn clean install       # build + run 80 tests
mvn test                # tests only
```

### Access

| URL | Description |
|---|---|
| http://localhost:8080/swagger-ui.html | Swagger UI |
| http://localhost:8080/api/v1/api-docs | OpenAPI JSON |
| http://localhost:8080/h2-console | H2 Console (dev only) |

---

## API Endpoints

### Create Order

```http
POST /api/v1/orders
Content-Type: application/json
```

```json
{
  "orderNumber": "ORD-005",
  "customerName": "Alice Williams",
  "customerEmail": "alice@example.com",
  "customerPhone": "+1-555-0105",
  "totalAmount": 250.75,
  "status": "PENDING",
  "description": "Sample order",
  "items": [
    {
      "productName": "Laptop",
      "quantity": 1,
      "unitPrice": 999.99,
      "totalPrice": 999.99
    }
  ]
}
```

**Response**: `201 Created`

---

### Get Order by ID

```http
GET /api/v1/orders/{id}
```

---

### Get Order by Order Number

```http
GET /api/v1/orders/number/{orderNumber}
```

---

### Get All Orders (Paginated + Filtered)

```http
GET /api/v1/orders
```

**Query Parameters**:

| Parameter | Type | Default | Constraints | Description |
|---|---|---|---|---|
| `page` | int | `1` | ≥ 1 | Page number (**1-indexed**) |
| `limit` | int | `10` | 1–100 | Records per page |
| `sortBy` | string | `createdAt` | see whitelist | Field to sort by |
| `sortDirection` | string | `DESC` | `ASC` or `DESC` | Sort direction |
| `status` | enum | — | see values | Filter by order status |
| `startDate` | ISO datetime | — | ≤ endDate | Orders created on or after |
| `endDate` | ISO datetime | — | ≥ startDate | Orders created on or before |
| `minAmount` | decimal | — | ≤ maxAmount | Minimum total amount |
| `maxAmount` | decimal | — | ≥ minAmount | Maximum total amount |

**Allowed `sortBy` values**: `id`, `orderNumber`, `customerName`, `customerEmail`, `totalAmount`, `status`, `createdAt`, `updatedAt`, `completedAt`

**Response**: `200 OK`

```json
{
  "content": [...],
  "pageNumber": 0,
  "pageSize": 10,
  "offset": 0,
  "totalElements": 42,
  "totalPages": 5,
  "firstPage": true,
  "lastPage": false,
  "hasNextPage": true,
  "hasPreviousPage": false
}
```

> **Note**: `pageNumber` in the response is 0-indexed (Spring Data internal). `offset` is calculated as `(page - 1) * limit`.

**Examples**:

```bash
# First page, default limit
GET /api/v1/orders

# Page 3 with limit 5 → offset=10
GET /api/v1/orders?page=3&limit=5

# Filter by status
GET /api/v1/orders?status=PENDING

# Filter by amount range
GET /api/v1/orders?minAmount=50&maxAmount=300

# Filter by date range
GET /api/v1/orders?startDate=2025-01-01T00:00:00&endDate=2025-12-31T23:59:59

# Combined filters with custom sort
GET /api/v1/orders?status=DELIVERED&minAmount=100&page=2&limit=5&sortBy=totalAmount&sortDirection=ASC
```

---

### Search & Filter Orders (Legacy)

```http
GET /api/v1/orders/search
```

Additional parameter not in the main endpoint:

| Parameter | Description |
|---|---|
| `customerName` | Partial name match (case-insensitive) |

All other parameters match `GET /api/v1/orders` except `page` is **0-indexed** and uses `size` instead of `limit`.

---

### Update Order

```http
PUT /api/v1/orders/{id}
Content-Type: application/json
```

**Response**: `200 OK`

---

### Update Order Status

```http
PATCH /api/v1/orders/{id}/status?status=DELIVERED
```

**Status values**: `PENDING`, `CONFIRMED`, `PROCESSING`, `SHIPPED`, `DELIVERED`, `CANCELLED`, `RETURNED`

Setting status to `DELIVERED` automatically records the `completedAt` timestamp.

---

### Delete Order

```http
DELETE /api/v1/orders/{id}
```

**Response**: `204 No Content`

---

## Order Status Workflow

```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                                            ↘
                                          CANCELLED → RETURNED
```

---

## Error Handling

All errors return a consistent JSON structure:

```json
{
  "timestamp": "2025-03-02T16:51:02",
  "status": 400,
  "error": "BAD_REQUEST",
  "message": "minAmount must not be greater than maxAmount",
  "path": "/api/v1/orders"
}
```

### HTTP Status Codes

| Code | Error Type | Cause |
|---|---|---|
| 200 | — | Success |
| 201 | — | Order created |
| 204 | — | Order deleted |
| 400 | `BAD_REQUEST` | Validation failure, invalid param type, out-of-range page/limit, invalid sortBy, inverted date/amount range, invalid sort direction |
| 400 | `VALIDATION_ERROR` | Bean validation failure on request body |
| 404 | `NOT_FOUND` | Order not found |
| 409 | `CONFLICT` | Duplicate order number or DB unique constraint violation |
| 500 | `INTERNAL_SERVER_ERROR` | Unexpected server error |

### Handled Exception Types

| Exception | HTTP Status |
|---|---|
| `OrderNotFoundException` | 404 |
| `DuplicateOrderException` | 409 |
| `DataIntegrityViolationException` | 409 |
| `MethodArgumentNotValidException` | 400 |
| `MethodArgumentTypeMismatchException` | 400 |
| `IllegalArgumentException` | 400 |
| `NoHandlerFoundException` | 404 |
| `Exception` (fallback) | 500 |

---

## Pagination Details

- **Page numbering**: `GET /api/v1/orders` uses **1-indexed** pages (`page=1` is the first page)
- **Offset calculation**: `offset = (page - 1) * limit`
- **Limit bounds**: minimum 1, maximum 100
- **Response `pageNumber`**: always 0-indexed (Spring Data internal representation)

```
page=1, limit=10  →  offset=0,  pageNumber=0
page=2, limit=10  →  offset=10, pageNumber=1
page=3, limit=5   →  offset=10, pageNumber=2
```

---

## Validation Rules

### Order

| Field | Rule |
|---|---|
| `orderNumber` | Required, unique, max 50 chars |
| `customerName` | Required, 1–100 chars |
| `customerEmail` | Required, valid email format |
| `customerPhone` | Required, 5–20 chars |
| `totalAmount` | Required, > 0.00 |
| `status` | Required, valid enum value |
| `description` | Optional, max 500 chars |

### Order Item

| Field | Rule |
|---|---|
| `productName` | Required, 1–100 chars |
| `quantity` | Required, ≥ 1 |
| `unitPrice` | Required, > 0.00 |
| `totalPrice` | Required, > 0.00 |
| `description` | Optional, max 500 chars |

### Query Parameter Guards

| Parameter | Invalid → Response |
|---|---|
| `page < 1` | 400 "page must be at least 1" |
| `limit < 1` | 400 "limit must be at least 1" |
| `limit > 100` | 400 "limit must not exceed 100" |
| `sortBy` not in whitelist | 400 "Invalid sortBy field: '...'" |
| `sortDirection` not ASC/DESC | 400 |
| `minAmount > maxAmount` | 400 "minAmount must not be greater than maxAmount" |
| `startDate` after `endDate` | 400 "startDate must not be after endDate" |

---

## Database Schema

### Orders Table (with indexes)

```sql
CREATE TABLE orders (
    id            BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number  VARCHAR(50)    UNIQUE NOT NULL,
    customer_name VARCHAR(100)   NOT NULL,
    customer_email VARCHAR(100)  NOT NULL,
    customer_phone VARCHAR(20)   NOT NULL,
    total_amount  DECIMAL(19,2)  NOT NULL,
    status        VARCHAR(50)    NOT NULL,
    description   VARCHAR(500),
    created_at    DATETIME       NOT NULL,
    updated_at    DATETIME,
    completed_at  DATETIME,
    INDEX idx_orders_status (status),
    INDEX idx_orders_created_at (createdAt),
    INDEX idx_orders_total_amount (totalAmount),
    INDEX idx_orders_status_created_at (status, createdAt)
);
```

### Order Items Table

```sql
CREATE TABLE order_items (
    id           BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id     BIGINT         NOT NULL,
    product_name VARCHAR(100)   NOT NULL,
    quantity     INT            NOT NULL,
    unit_price   DECIMAL(19,2)  NOT NULL,
    total_price  DECIMAL(19,2)  NOT NULL,
    description  VARCHAR(500),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

---

## Configuration

### Development (default)

```properties
spring.datasource.url=jdbc:h2:mem:ordersdb
spring.jpa.hibernate.ddl-auto=create-drop
spring.h2.console.enabled=true
```

### Production

```bash
export SPRING_PROFILES_ACTIVE=prod
```

Key production settings:

```properties
spring.jpa.show-sql=false
server.error.include-stacktrace=never
spring.jackson.serialization.indent-output=false
spring.datasource.hikari.maximum-pool-size=10
```

> **Security note**: Do not hardcode database credentials. Use environment variables or a secrets manager in production.

---

## Performance Notes

- **DB indexes** on `status`, `createdAt`, `totalAmount`, and composite `(status, createdAt)` support all filter queries
- **Lazy loading** on `OrderItem` → `Order` relationship avoids unnecessary joins on list queries
- **Read-only transactions** (`@Transactional(readOnly = true)`) on all GET operations
- **Offset pagination** is suitable up to tens of thousands of records; for very large datasets consider cursor-based pagination
- **HikariCP** connection pool configured in production profile (max 10 connections)

---

## Security Notes

- All JPQL queries use named parameters — no SQL injection risk
- `sortBy` is validated against a whitelist before reaching the database layer
- Stack traces are never exposed in production (`include-stacktrace=never`)
- H2 console is dev-only and must be disabled in production

---

## Testing

```bash
mvn test
```

80 tests across 3 test classes:

| Class | Tests | Coverage |
|---|---|---|
| `OrderControllerTest` | 60 | Defaults, pagination arithmetic, response metadata, all filter params, invalid pagination inputs, invalid filter inputs, range validation |
| `OrderServiceImplTest` | 18 | All service methods including filter forwarding |
| `OrdersApiApplicationTests` | 2 | Application context load |

---

## Sample cURL Commands

```bash
# Create order
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"orderNumber":"ORD-006","customerName":"Test User","customerEmail":"test@example.com","customerPhone":"+1-555-0106","totalAmount":199.99,"status":"PENDING"}'

# Get first page (default)
curl "http://localhost:8080/api/v1/orders"

# Page 2, limit 5, sort by amount ascending
curl "http://localhost:8080/api/v1/orders?page=2&limit=5&sortBy=totalAmount&sortDirection=ASC"

# Filter by status + amount range
curl "http://localhost:8080/api/v1/orders?status=PENDING&minAmount=50&maxAmount=300"

# Filter by date range
curl "http://localhost:8080/api/v1/orders?startDate=2025-01-01T00:00:00&endDate=2025-12-31T23:59:59"

# Update status
curl -X PATCH "http://localhost:8080/api/v1/orders/1/status?status=DELIVERED"

# Delete order
curl -X DELETE "http://localhost:8080/api/v1/orders/1"
```

---

## Troubleshooting

**H2 Console not working**
- Verify `spring.h2.console.enabled=true` (dev profile only)
- JDBC URL: `jdbc:h2:mem:ordersdb`, username: `sa`, password: *(empty)*

**409 Conflict on create/update**
- Order numbers must be unique across all orders

**400 on sortBy**
- Only these fields are allowed: `id`, `orderNumber`, `customerName`, `customerEmail`, `totalAmount`, `status`, `createdAt`, `updatedAt`, `completedAt`

**400 on page/limit**
- `page` must be ≥ 1; `limit` must be between 1 and 100

---

## Changelog

### task4
- Added `limit` parameter (replaces `size`), 1-indexed `page`, and offset calculation to `GET /orders`
- Added filter parameters (`status`, `startDate`, `endDate`, `minAmount`, `maxAmount`) to `GET /orders`
- Added `offset` field to `PageResponseDTO`
- Added `sortBy` whitelist — invalid fields now return 400 instead of 500
- Added input guards: `page < 1`, `limit < 1`, `limit > 100`, inverted ranges
- Added guards to `GET /orders/search` (consistent with `GET /orders`)
- Added DB indexes on `status`, `createdAt`, `totalAmount`, `(status, createdAt)`
- Added `DataIntegrityViolationException` handler → 409
- Added `MethodArgumentTypeMismatchException` handler → 400
- Expanded test suite to 80 tests

### 1.0.0
- Initial release with CRUD operations, pagination, advanced filtering, API documentation, sample data

---

**API Version**: 1.0.0 (task4)
**Java Version**: 17
**Spring Boot Version**: 3.2.0
