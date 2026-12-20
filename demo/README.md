# Vehicle Sale System

A multi-layered Spring Boot web application for managing vehicle sales, dealers, features, and customer orders.

## Domain Description
- **Vehicle**: Car listing with brand, model, production year, price, status (`AVAILABLE`, `RESERVED`, `SOLD`), optional dealer (**1:N**), and features (**N:M**).
- **Dealer**: Dealership entity owning multiple vehicles (**1:N** with `vehicle`).
- **Feature**: Optional car equipment (e.g., AWD, Sunroof, Leather Interior) linked to vehicles via `vehicle_feature` (**N:M**).
- **CustomerOrder**: Customer reservation or purchase request (`RESERVE` / `BUY`) linked to a vehicle.

## Architecture
- `model` — Domain entities with encapsulation, `equals`, `hashCode`, and `toString`.
- `repository` — Repository interfaces (`VehicleRepository`, `DealerRepository`, `FeatureRepository`, `OrderRepository`) and `JdbcTemplate` implementations.
- `service` — `@Service` layer with business rules, validation, and constructor injection.
- `exception` — Custom exceptions (`ResourceNotFoundException`, `InvalidRequestException`) and `@RestControllerAdvice` handler.
- `controller` — REST API controllers.
- `resources/static` — Web UI (Customer UI & Admin Panel).

## Build & Run
```bash
mvn spring-boot:run
```
Then open:
- Web UI (Customer & Admin): `http://localhost:8080/`
- Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- H2 Console: `http://localhost:8080/h2-console` (`jdbc:h2:mem:vehicleDB`, user: `sa`, empty password)

## REST API Endpoints

### Vehicles
- `GET /api/vehicles` — List vehicles (optional query params: `search`, `status`, `dealerId`)
- `GET /api/vehicles/{id}` — Get vehicle by ID
- `POST /api/vehicles` — Create vehicle
- `PUT /api/vehicles/{id}` — Update vehicle
- `DELETE /api/vehicles/{id}` — Delete vehicle

### Dealers
- `GET /api/dealers` — List dealers
- `GET /api/dealers/{id}` — Get dealer by ID
- `POST /api/dealers` — Create dealer
- `DELETE /api/dealers/{id}` — Delete dealer

### Features
- `GET /api/features` — List features
- `POST /api/features` — Create feature

### Orders
- `GET /api/orders` — List customer orders
- `POST /api/orders` — Create order (`RESERVE` or `BUY`)
- `PATCH /api/orders/{id}/status` — Update order status (`PENDING`, `APPROVED`, `CANCELLED`)
