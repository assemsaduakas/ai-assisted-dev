
# Orders Management REST API

A comprehensive REST API for managing orders with pagination, filtering, and full CRUD operations. Built with Spring Boot 3.2, Java 17, and modern Java technologies.

## Features

✅ **Complete CRUD Operations** - Create, Read, Update, Delete orders  
✅ **Pagination Support** - Efficient data retrieval with configurable page sizes  
✅ **Advanced Filtering** - Filter by customer name, status, amount range, date range  
✅ **Order Status Management** - Track orders through multiple states  
✅ **Order Items Management** - Handle multiple items per order  
✅ **Comprehensive Error Handling** - Custom exceptions and global error handling  
✅ **Input Validation** - Bean validation with detailed error messages  
✅ **API Documentation** - Swagger/OpenAPI 3.0 integration  
✅ **Logging** - Detailed logging with SLF4J  
✅ **Database Agnostic** - H2 for development, MySQL-ready for production  

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Language**: Java 17
- **Database**: H2 (Dev), MySQL (Prod)
- **ORM**: JPA/Hibernate
- **Build Tool**: Maven
- **Mapping**: MapStruct
- **Validation**: Bean Validation (Jakarta)
- **Documentation**: Springdoc OpenAPI (Swagger UI)
- **Logging**: SLF4J with Logback
- **Testing**: JUnit 5, REST Assured

## Project Structure

```
orders-api/
├── src/main/java/com/epam/orders/
│   ├── OrdersApiApplication.java          # Main Spring Boot application
│   ├── controller/
│   │   └── OrderController.java            # REST endpoints
│   ├── service/
│   │   ├── OrderService.java               # Service interface
│   │   └── impl/
│   │       └── OrderServiceImpl.java        # Service implementation
│   ├── repository/
│   │   ├── OrderRepository.java            # JPA repository for orders
│   │   └── OrderItemRepository.java        # JPA repository for order items
│   ├── entity/
│   │   ├── Order.java                      # Order entity
│   │   ├── OrderItem.java                  # OrderItem entity
│   │   └── OrderStatus.java                # Order status enum
│   ├── dto/
│   │   ├── OrderDTO.java                   # Order DTO
│   │   ├── OrderItemDTO.java               # OrderItem DTO
│   │   ├── PageResponseDTO.java            # Pagination response wrapper
│   │   └── ErrorResponseDTO.java           # Error response DTO
│   ├── mapper/
│   │   └── OrderMapper.java                # MapStruct mapper
│   ├── filter/
│   │   └── OrderFilter.java                # Filter criteria object
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java     # Global exception handler
│   │   ├── OrderNotFoundException.java     # Order not found exception
│   │   └── DuplicateOrderException.java    # Duplicate order exception
│   └── config/
│       └── DataInitializationConfig.java   # Sample data initialization
├── src/main/resources/
│   ├── application.properties               # Dev configuration
│   └── application-prod.properties          # Prod configuration
└── pom.xml                                   # Maven configuration
```

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.8.0 or higher
- MySQL 8.0+ (for production)

### Installation

1. **Clone the repository**
   ```bash
   cd /Users/cmaster/Desktop/Asseka/epam/orders-api
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

The API will be available at `http://localhost:8080`

### Access API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI JSON**: http://localhost:8080/api/v1/api-docs
- **H2 Console**: http://localhost:8080/h2-console

## API Endpoints

### Order Management

#### Create Order
```http
POST /api/v1/orders
Content-Type: application/json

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
```json
{
  "id": 5,
  "orderNumber": "ORD-005",
  "customerName": "Alice Williams",
  "customerEmail": "alice@example.com",
  "customerPhone": "+1-555-0105",
  "totalAmount": 250.75,
  "status": "PENDING",
  "description": "Sample order",
  "items": [...],
  "createdAt": "2024-02-19T10:30:45",
  "updatedAt": "2024-02-19T10:30:45",
  "completedAt": null
}
```

#### Get Order by ID
```http
GET /api/v1/orders/{id}
```

#### Get Order by Order Number
```http
GET /api/v1/orders/number/{orderNumber}
```

#### Get All Orders (Paginated)
```http
GET /api/v1/orders?page=0&size=10&sortBy=createdAt&sortDirection=DESC
```

**Query Parameters**:
- `page`: Page number (0-indexed, default: 0)
- `size`: Number of records per page (default: 10)
- `sortBy`: Field to sort by (default: createdAt)
- `sortDirection`: Sort direction - ASC or DESC (default: DESC)

**Response**: `200 OK`
```json
{
  "content": [...],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 4,
  "totalPages": 1,
  "isLastPage": true,
  "isFirstPage": true,
  "hasNextPage": false,
  "hasPreviousPage": false
}
```

#### Search & Filter Orders
```http
GET /api/v1/orders/search?customerName=John&status=DELIVERED&minAmount=100&maxAmount=500&page=0&size=10
```

**Query Parameters**:
- `customerName`: Filter by customer name (partial match)
- `status`: Filter by order status (PENDING, CONFIRMED, PROCESSING, SHIPPED, DELIVERED, CANCELLED, RETURNED)
- `minAmount`: Minimum order amount
- `maxAmount`: Maximum order amount
- `startDate`: Start date for order creation (ISO 8601 format)
- `endDate`: End date for order creation (ISO 8601 format)
- `page`: Page number (0-indexed, default: 0)
- `size`: Number of records per page (default: 10)
- `sortBy`: Field to sort by (default: createdAt)
- `sortDirection`: Sort direction - ASC or DESC (default: DESC)

#### Update Order
```http
PUT /api/v1/orders/{id}
Content-Type: application/json

{
  "orderNumber": "ORD-005-UPDATED",
  "customerName": "Alice Williams Updated",
  "customerEmail": "alice.updated@example.com",
  "customerPhone": "+1-555-0105",
  "totalAmount": 300.00,
  "status": "CONFIRMED",
  "description": "Updated order description"
}
```

**Response**: `200 OK`

#### Update Order Status
```http
PATCH /api/v1/orders/{id}/status?status=DELIVERED
```

**Status Values**: 
- `PENDING`
- `CONFIRMED`
- `PROCESSING`
- `SHIPPED`
- `DELIVERED`
- `CANCELLED`
- `RETURNED`

#### Delete Order
```http
DELETE /api/v1/orders/{id}
```

**Response**: `204 No Content`

## Filtering Examples

### Filter by Customer Name
```
GET /api/v1/orders/search?customerName=John&page=0&size=10
```

### Filter by Status
```
GET /api/v1/orders/search?status=DELIVERED&page=0&size=10
```

### Filter by Amount Range
```
GET /api/v1/orders/search?minAmount=100&maxAmount=500&page=0&size=10
```

### Filter by Date Range
```
GET /api/v1/orders/search?startDate=2024-01-01T00:00:00&endDate=2024-02-19T23:59:59&page=0&size=10
```

### Combine Multiple Filters
```
GET /api/v1/orders/search?customerName=John&status=SHIPPED&minAmount=100&maxAmount=500&page=0&size=20&sortBy=createdAt&sortDirection=ASC
```

## Order Status Workflow

```
PENDING → CONFIRMED → PROCESSING → SHIPPED → DELIVERED
                                  ↓
                              CANCELLED
                                  ↓
                               RETURNED
```

## Error Handling

The API returns standardized error responses:

```json
{
  "timestamp": "2024-02-19T10:30:45",
  "status": 404,
  "error": "NOT_FOUND",
  "message": "Order not found with id: 999",
  "path": "/api/v1/orders/999",
  "traceId": null
}
```

### HTTP Status Codes

| Code | Description |
|------|-------------|
| 200 | OK - Request successful |
| 201 | Created - Resource created successfully |
| 204 | No Content - Resource deleted successfully |
| 400 | Bad Request - Invalid input or validation error |
| 404 | Not Found - Order not found |
| 409 | Conflict - Duplicate order number |
| 500 | Internal Server Error - Unexpected error |

## Configuration

### Development Profile (Default)

Uses in-memory H2 database with sample data initialization.

```properties
spring.jpa.hibernate.ddl-auto=create-drop
spring.datasource.url=jdbc:h2:mem:ordersdb
```

### Production Profile

Uses MySQL database.

```bash
mvn spring-boot:run -Dspring-boot.run.arguments="--spring.profiles.active=prod"
```

Or set environment variable:
```bash
export SPRING_PROFILES_ACTIVE=prod
mvn spring-boot:run
```

**MySQL Configuration** (`application-prod.properties`):
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/orders_db
spring.datasource.username=root
spring.datasource.password=password
```

## Database Schema

### Orders Table
```sql
CREATE TABLE orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_number VARCHAR(50) UNIQUE NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    customer_email VARCHAR(100) NOT NULL,
    customer_phone VARCHAR(20) NOT NULL,
    total_amount DECIMAL(19,2) NOT NULL,
    status VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    completed_at DATETIME
);
```

### Order Items Table
```sql
CREATE TABLE order_items (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    product_name VARCHAR(100) NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(19,2) NOT NULL,
    total_price DECIMAL(19,2) NOT NULL,
    description VARCHAR(500),
    FOREIGN KEY (order_id) REFERENCES orders(id)
);
```

## Pagination Details

The API uses Spring Data's `Pageable` interface for pagination:

- **Default Page Size**: 10 records
- **Maximum Page Size**: 100 records (configurable)
- **Page Index**: 0-based (page 0 = first page)

### Pagination Response Structure
```json
{
  "content": [...],              // Array of items
  "pageNumber": 0,               // Current page (0-based)
  "pageSize": 10,                // Records per page
  "totalElements": 50,           // Total records matching criteria
  "totalPages": 5,               // Total pages available
  "isLastPage": false,           // Is this the last page?
  "isFirstPage": true,           // Is this the first page?
  "hasNextPage": true,           // Are more pages available?
  "hasPreviousPage": false       // Is there a previous page?
}
```

## Validation Rules

### Order
- **Order Number**: Required, Unique, Max 50 chars
- **Customer Name**: Required, 1-100 chars
- **Customer Email**: Required, Valid email format
- **Customer Phone**: Required, 5-20 chars
- **Total Amount**: Required, > 0.00
- **Status**: Required, Valid enum value
- **Description**: Optional, Max 500 chars

### Order Item
- **Product Name**: Required, 1-100 chars
- **Quantity**: Required, ≥ 1
- **Unit Price**: Required, > 0.00
- **Total Price**: Required, > 0.00
- **Description**: Optional, Max 500 chars

## Testing

### Run Tests
```bash
mvn test
```

### Sample cURL Commands

**Create Order**:
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderNumber": "ORD-006",
    "customerName": "Test User",
    "customerEmail": "test@example.com",
    "customerPhone": "+1-555-0106",
    "totalAmount": 199.99,
    "status": "PENDING",
    "description": "Test order"
  }'
```

**Get All Orders**:
```bash
curl http://localhost:8080/api/v1/orders?page=0&size=10
```

**Search Orders**:
```bash
curl "http://localhost:8080/api/v1/orders/search?customerName=John&status=DELIVERED"
```

**Update Order Status**:
```bash
curl -X PATCH http://localhost:8080/api/v1/orders/1/status?status=DELIVERED
```

## Performance Considerations

1. **Database Indexes**: Consider adding indexes on frequently filtered columns:
   - `order_number` (unique)
   - `status`
   - `created_at`
   - `customer_name`

2. **Pagination**: Always use pagination for large datasets

3. **Lazy Loading**: `OrderItem` uses lazy loading to reduce initial fetch size

4. **Connection Pool**: Configured with HikariCP for optimal performance

## Security Recommendations

For production deployment:

1. **Authentication/Authorization**: Add Spring Security with JWT tokens
2. **HTTPS**: Enable SSL/TLS
3. **Rate Limiting**: Implement API rate limiting
4. **Input Sanitization**: Validate and sanitize all inputs
5. **CORS**: Configure CORS if frontend is on different domain
6. **API Keys**: Implement API key authentication

Example Spring Security integration:
```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-security</artifactId>
</dependency>
```

## Logging

Logs are configured with different levels:

- **DEBUG**: Detailed information (com.epam.orders)
- **INFO**: General information (root)
- **SQL Logs**: Enabled in development

View logs with:
```bash
tail -f logs/application.log
```

## Troubleshooting

### H2 Console Not Working
- Verify `spring.h2.console.enabled=true`
- Access at http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:ordersdb`

### Duplicate Order Number Error
- Order numbers must be unique
- Check existing orders before creating

### Validation Errors
- Check response message for specific field validation errors
- Ensure all required fields are provided
- Verify data types (e.g., BigDecimal for amounts)

## Contributing

1. Follow Java naming conventions
2. Add unit tests for new features
3. Maintain API documentation
4. Use consistent code formatting

## License

This project is licensed under the Apache License 2.0 - see the LICENSE file for details.

## Contact

For questions or issues, please contact: orders@epam.com

## Changelog

### Version 1.0.0
- Initial release with CRUD operations
- Pagination support
- Advanced filtering
- Complete API documentation
- Sample data initialization

---

**Last Updated**: February 19, 2024  
**API Version**: 1.0.0  
**Java Version**: 17  
**Spring Boot Version**: 3.2.0
=======
# ai-assisted-dev
This is a project for AI Assisted Development Task
>>>>>>> origin/main
