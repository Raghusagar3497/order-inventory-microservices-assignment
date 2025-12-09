# Order & Inventory Microservices Assignment

## Project Setup
1. Open this folder in your IDE (IntelliJ/Eclipse).
2. It will detect two Maven modules: `inventory-service` and `order-service`.
3. Run `InventoryServiceApplication` (Starts on port 8081).
4. Run `OrderServiceApplication` (Starts on port 8082).

## API Documentation

### Inventory Service (8081)
1. **Add Inventory (Seeding)**
   - POST `/inventory/add?productId=A1&qty=100&expiry=2025-12-01`
2. **Get Inventory**
   - GET `/inventory/A1`
3. **Update Inventory (Internal Use)**
   - POST `/inventory/update` (Body: `{"productId":"A1", "quantity":10}`)

### Order Service (8082)
1. **Place Order**
   - POST `/order`
   - Body: `{"productId": "A1", "quantity": 10}`

## Testing
Run `mvn test` in the root of each module.
