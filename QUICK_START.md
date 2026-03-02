# Quick Start Guide - Orders Management API

## 🚀 Quick Start (5 minutes)

### 1. Build the Project
```bash
cd /Users/cmaster/Desktop/Asseka/epam/orders-api
mvn clean install
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

You should see output like:
```
2024-02-19 10:30:45.123  INFO 12345 --- [main] com.epam.orders.OrdersApiApplication  : Started OrdersApiApplication in 3.452 seconds
```

### 3. Access the API
- **API Base URL**: http://localhost:8080/api/v1
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api/v1/api-docs
- **H2 Console**: http://localhost:8080/h2-console

---

## 📝 Quick API Usage Examples

### Example 1: Create an Order
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{
    "orderNumber": "ORD-NEW-001",
    "customerName": "John Doe",
    "customerEmail": "john@example.com",
    "customerPhone": "+1-555-0101",
    "totalAmount": 299.99,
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
  }'
```

### Example 2: Get All Orders (Paginated)
```bash
# Get first 10 orders, sorted by creation date (newest first)
curl http://localhost:8080/api/v1/orders?page=0&size=10&sortBy=createdAt&sortDirection=DESC
```

### Example 3: Search & Filter Orders
```bash
# Find delivered orders for customer "John" with amount between $100-$500
curl "http://localhost:8080/api/v1/orders/search?customerName=John&status=DELIVERED&minAmount=100&maxAmount=500&page=0&size=10"
```

### Example 4: Get Specific Order
```bash
curl http://localhost:8080/api/v1/orders/1
```

### Example 5: Update Order Status
```bash
curl -X PATCH http://localhost:8080/api/v1/orders/1/status?status=DELIVERED
```

### Example 6: Update Complete Order
```bash
curl -X PUT http://localhost:8080/api/v1/orders/1 \
  -H "Content-Type: application/json" \
  -d '{
    "orderNumber": "ORD-001-UPDATED",
    "customerName": "John Doe Updated",
    "customerEmail": "john.updated@example.com",
    "customerPhone": "+1-555-0101",
    "totalAmount": 350.00,
    "status": "CONFIRMED",
    "description": "Updated order"
  }'
```

### Example 7: Delete Order
```bash
curl -X DELETE http://localhost:8080/api/v1/orders/1
```

---

## 🔍 Sample Data

When you run the application in development mode, sample data is automatically loaded:

| Order ID | Order Number | Customer | Amount | Status | Created |
|----------|-------------|----------|--------|--------|---------|
| 1 | ORD-001 | John Doe | $299.99 | DELIVERED | 10 days ago |
| 2 | ORD-002 | Jane Smith | $150.50 | PROCESSING | 3 days ago |
| 3 | ORD-003 | Robert Johnson | $85.00 | PENDING | 5 hours ago |
| 4 | ORD-004 | Emily Brown | $499.99 | SHIPPED | Yesterday |

Use these IDs for testing!

---

## 📚 Filtering Features

### Filter by Single Criteria
```bash
# By Status
curl http://localhost:8080/api/v1/orders/search?status=DELIVERED

# By Customer Name
curl http://localhost:8080/api/v1/orders/search?customerName=John

# By Amount Range
curl http://localhost:8080/api/v1/orders/search?minAmount=100&maxAmount=500
```

### Filter by Multiple Criteria
```bash
# Combine multiple filters
curl "http://localhost:8080/api/v1/orders/search?customerName=John&status=DELIVERED&minAmount=100&maxAmount=500&page=0&size=20&sortBy=totalAmount&sortDirection=ASC"
```

### Filter by Date Range
```bash
curl "http://localhost:8080/api/v1/orders/search?startDate=2024-01-01T00:00:00&endDate=2024-02-19T23:59:59"
```

---

## 📊 Pagination Examples

### Get Second Page (Page 1 = Items 10-19)
```bash
curl http://localhost:8080/api/v1/orders?page=1&size=10
```

### Custom Page Size
```bash
# Get 20 items per page
curl http://localhost:8080/api/v1/orders?page=0&size=20
```

### Sort by Different Fields
```bash
# Sort by total amount (ascending)
curl http://localhost:8080/api/v1/orders?page=0&size=10&sortBy=totalAmount&sortDirection=ASC

# Sort by customer name (ascending)
curl http://localhost:8080/api/v1/orders?page=0&size=10&sortBy=customerName&sortDirection=ASC
```

---

## 🐛 Troubleshooting

### Port Already in Use
If port 8080 is already used, change it:
```bash
# Edit application.properties
# Change: server.port=8080
# To:     server.port=8081

mvn spring-boot:run
```

### Database Issues
For H2 database in development:
- Navigate to: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:ordersdb`
- Username: `sa`
- Password: (leave blank)

### Build Fails
```bash
# Clean Maven cache
mvn clean

# Rebuild
mvn install -U
```

---

## 🔄 Common Workflows

### Workflow 1: Create and Deliver an Order
```bash
# 1. Create order (status: PENDING)
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Content-Type: application/json" \
  -d '{"orderNumber":"WORKFLOW-001","customerName":"Test","customerEmail":"test@example.com","customerPhone":"+1-555-0001","totalAmount":100,"status":"PENDING","description":"Workflow test"}'

# 2. Update to CONFIRMED
curl -X PATCH "http://localhost:8080/api/v1/orders/5/status?status=CONFIRMED"

# 3. Update to PROCESSING
curl -X PATCH "http://localhost:8080/api/v1/orders/5/status?status=PROCESSING"

# 4. Update to SHIPPED
curl -X PATCH "http://localhost:8080/api/v1/orders/5/status?status=SHIPPED"

# 5. Update to DELIVERED (automatically sets completedAt timestamp)
curl -X PATCH "http://localhost:8080/api/v1/orders/5/status?status=DELIVERED"
```

### Workflow 2: Search for Recent High-Value Orders
```bash
# Find orders > $200 created in last 10 days
curl "http://localhost:8080/api/v1/orders/search?minAmount=200&startDate=2024-02-09T00:00:00&endDate=2024-02-19T23:59:59"
```

### Workflow 3: Export Data
```bash
# Get all orders in JSON format
curl http://localhost:8080/api/v1/orders?page=0&size=1000 | jq '.'
```

---

## 💡 Tips & Tricks

### Using jq for JSON Formatting
```bash
# Pretty print response
curl http://localhost:8080/api/v1/orders | jq '.'

# Extract just order numbers
curl http://localhost:8080/api/v1/orders | jq '.content[].orderNumber'

# Count total orders
curl http://localhost:8080/api/v1/orders?size=1 | jq '.totalElements'
```

### Using httpie (User-Friendly Alternative to curl)
```bash
# Install: brew install httpie

# Create order
http POST http://localhost:8080/api/v1/orders \
  orderNumber=ORD-NEW \
  customerName="Test" \
  customerEmail="test@example.com" \
  customerPhone="+1-555-0001" \
  totalAmount:=100 \
  status=PENDING

# Get orders
http http://localhost:8080/api/v1/orders page==0 size==10
```

### Using Postman
1. Download Postman: https://www.postman.com/downloads/
2. Import these endpoints:
   - POST: `{{base_url}}/api/v1/orders`
   - GET: `{{base_url}}/api/v1/orders/{id}`
   - GET: `{{base_url}}/api/v1/orders`
   - GET: `{{base_url}}/api/v1/orders/search`
   - PUT: `{{base_url}}/api/v1/orders/{id}`
   - PATCH: `{{base_url}}/api/v1/orders/{id}/status`
   - DELETE: `{{base_url}}/api/v1/orders/{id}`

---

## 📖 Valid Enum Values

### Order Status
- `PENDING` - Order waiting for confirmation
- `CONFIRMED` - Order confirmed by customer
- `PROCESSING` - Being prepared/processed
- `SHIPPED` - In transit
- `DELIVERED` - Delivered to customer
- `CANCELLED` - Order cancelled
- `RETURNED` - Item returned

### Sort Directions
- `ASC` - Ascending (A-Z, 0-9, oldest-newest)
- `DESC` - Descending (Z-A, 9-0, newest-oldest)

---

## 📞 Support

For detailed documentation, see [README.md](README.md)

For API operations details, see [API Documentation](http://localhost:8080/swagger-ui.html)

---

**Happy API Testing! 🎉**
