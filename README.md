# Tomato Live — Real-Time Food Order Dispatch & Rider Tracking

A Spring Boot backend for food delivery operations, featuring JWT authentication, restaurant and order management, rider location updates, and asynchronous rider dispatch using RabbitMQ.

Tomato Live demonstrates a modular backend architecture designed to support food delivery workflows, including order lifecycle management, rider allocation, capacity validation, and approximate delivery tracking.

---

## Live Demo

| Resource | Link |
|---|---|
| Backend API | https://tomato-live-1-48yb.onrender.com |
| Swagger UI | https://tomato-live-1-48yb.onrender.com/swagger-ui/index.html |
| OpenAPI Specification | https://tomato-live-1-48yb.onrender.com/v3/api-docs |
| Health Check | https://tomato-live-1-48yb.onrender.com/actuator/health |
| GitHub Repository | https://github.com/kp5406mbi-cloud/tomato-live |

### Testing the API

1. Open the Swagger UI.
2. Register a customer using `/api/auth/register` or log in using `/api/auth/login`.
3. Copy the JWT returned by the authentication endpoint.
4. Click **Authorize** in Swagger UI.
5. Enter the JWT and authorize.
6. Explore the protected endpoints.

All protected endpoints require JWT Bearer authentication.

---

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 3.5 |
| Security | Spring Security, JWT |
| Password Hashing | BCrypt |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Message Broker | RabbitMQ |
| Cache / Infrastructure | Redis |
| API Documentation | Springdoc OpenAPI, Swagger UI |
| Containerization | Docker |
| Deployment | Render |
| Build Tool | Maven |

---

## System Architecture

The application follows a modular Spring Boot architecture, separating authentication, restaurant management, order processing, rider operations, and asynchronous dispatch.

```text
                      Client Applications
                              |
                              v
                       Spring Boot API
                              |
           +------------------+------------------+
           |                  |                  |
           v                  v                  v
      Auth Module        Order Module       Rider Module
           |                  |                  |
           v                  v                  v
      JWT Security       PostgreSQL        Location Updates
                              |
                              v
                       Order State Change
                              |
                              v
                       Order Ready Event
                              |
                              v
                       RabbitMQ Exchange
                              |
                              v
                        Dispatch Queue
                              |
                              v
                       Dispatch Worker
                              |
                              v
                      Dispatch Service
                              |
                  +-----------+-----------+
                  |                       |
                  v                       v
             PostgreSQL                Redis
          Assignment Data          Cache Infrastructure
```

### Core Modules

- **Authentication Module:** Handles registration, login, JWT generation, and authorization.
- **Restaurant Module:** Manages restaurants, restaurant owners, and restaurant discovery.
- **Menu Module:** Handles restaurant-specific menu items and availability.
- **Order Module:** Manages order creation, lifecycle transitions, cancellation, and retrieval.
- **Rider Module:** Handles rider availability, GPS updates, capacity, pickup, and delivery.
- **Dispatch Module:** Processes order-ready events asynchronously and attempts rider assignment.

---

## Key Engineering Features

### 1. Asynchronous Dispatch with RabbitMQ

Dispatch processing is separated from the HTTP request lifecycle.

When an order becomes ready for pickup, the application publishes a dispatch event after the database transaction commits.

The dispatch workflow consists of:

1. An order-ready event published after transaction commit.
2. A durable RabbitMQ exchange.
3. A durable dispatch queue.
4. A background dispatch consumer.
5. Rider eligibility validation.
6. Nearest-rider selection.
7. Database-backed assignment updates.

This architecture prevents the dispatch computation from being performed directly inside the order-status HTTP request.

### 2. Rider Selection Algorithm

The dispatch service evaluates eligible riders using:

- Rider availability.
- GPS location freshness.
- Remaining carrying capacity.
- Distance from the restaurant.

The nearest eligible rider is selected using the Haversine distance formula.

The system also uses database locking and rider versioning to reduce conflicting assignments during concurrent dispatch operations.

### 3. Order Lifecycle Management

Orders follow a defined lifecycle:

```text
PLACED
   |
   v
CONFIRMED
   |
   v
PREPARING
   |
   v
READY_FOR_PICKUP
   |
   v
PICKED_UP
   |
   v
DELIVERED
```

Cancellation and rejection states are also supported.

### 4. Rider Capacity Management

Rider management includes:

- Availability status.
- Maximum carrying capacity.
- Current assigned load.
- GPS location updates.
- Pickup and delivery operations.

Assignment validation and rider load management help prevent invalid rider allocations.

### 5. Order Tracking and ETA

The tracking functionality provides:

- Order tracking information.
- Rider location retrieval.
- Distance estimation using the Haversine formula.
- Approximate ETA calculation.

The current ETA is based on straight-line distance and an assumed travel speed. It is not a road-network routing estimate.

---

## Implemented Features

### Authentication and Authorization

- JWT-based authentication.
- Spring Security integration.
- Role-based access control.
- CUSTOMER, RESTAURANT, RIDER, and ADMIN roles.
- BCrypt password hashing.
- Protected role-specific endpoints.

### Restaurant Management

- Restaurant creation and management.
- Restaurant discovery.
- Search by restaurant name.
- Search by city.
- Restaurant-owner application workflow.
- Administrative approval and rejection of owner applications.
- Restaurant activation and deactivation.

### Menu Management

- Restaurant-specific menu items.
- Menu availability management.
- Restaurant ownership validation.
- Menu item updates and deletion.

### Order Management

- Customer order creation.
- Order history and retrieval.
- Restaurant order management.
- Order status transitions.
- Order cancellation.
- Server-side price validation.
- Delivery fee calculation.
- Order and payment status tracking.

### Rider Management

- Rider availability management.
- Rider GPS location updates.
- Rider capacity tracking.
- Order pickup operations.
- Order delivery operations.
- Assignment validation.
- Rider load management.

### Dispatch Engine

- RabbitMQ-based asynchronous dispatch.
- Durable exchange and queue configuration.
- Background dispatch worker.
- Nearest eligible rider selection.
- GPS freshness validation.
- Rider capacity validation.
- Database locking during assignment.
- Administrative dispatch retry endpoint.

---

## API Reference

Base URL:

```text
https://tomato-live-1-48yb.onrender.com
```

API prefix:

```text
/api
```

The complete generated API specification is available through Swagger UI.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Register a customer |
| POST | `/api/auth/login` | Authenticate and obtain JWT |

### Restaurants

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/restaurants` | List active restaurants |
| GET | `/api/restaurants/{id}` | Get restaurant details |
| GET | `/api/restaurants/city/{city}` | Search restaurants by city |
| GET | `/api/restaurants/search?name=` | Search restaurants by name |
| GET | `/api/restaurants/my` | Get owner's restaurants |
| POST | `/api/restaurants` | Create restaurant |
| PUT | `/api/restaurants/{id}` | Update restaurant |
| PATCH | `/api/restaurants/{id}/status` | Change restaurant status |

### Restaurant Owner Applications

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/restaurant-owner-requests` | Submit owner application |
| GET | `/api/restaurant-owner-requests/my` | Get own application |

### Menu Management

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/restaurants/{restaurantId}/menu` | Retrieve restaurant menu |
| POST | `/api/restaurants/{restaurantId}/menu` | Add menu item |
| PUT | `/api/menu-items/{id}` | Update menu item |
| DELETE | `/api/menu-items/{id}` | Delete menu item |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Create an order |
| GET | `/api/orders/my` | Get customer order history |
| GET | `/api/orders/{id}` | Get order details |
| PATCH | `/api/orders/{id}/cancel` | Cancel an order |
| GET | `/api/restaurants/{restaurantId}/orders` | Get restaurant orders |
| PATCH | `/api/orders/{id}/status` | Update order status |
| GET | `/api/orders/{orderId}/tracking` | Retrieve tracking information |

### Rider Operations

| Method | Endpoint | Description |
|---|---|---|
| PATCH | `/api/riders/me/status` | Update rider availability |
| PUT | `/api/riders/me/location` | Update rider location |
| PATCH | `/api/riders/me/orders/{orderId}/pickup` | Mark order as picked up |
| PATCH | `/api/riders/me/orders/{orderId}/deliver` | Mark order as delivered |

### Administration

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/admin/restaurant-requests/pending` | List pending owner applications |
| PUT | `/api/admin/restaurant-requests/{id}/approve` | Approve owner application |
| PUT | `/api/admin/restaurant-requests/{id}/reject` | Reject owner application |
| POST | `/api/admin/dispatch/{orderId}/retry` | Retry dispatch |

### User Profile

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/users/me` | Retrieve authenticated user profile |

**Authentication:** Protected endpoints require an HTTP Authorization header containing a JWT Bearer token.

```http
Authorization: Bearer <JWT_TOKEN>
```

---

## Example Authentication Request

Register a customer:

```bash
curl -X POST \
  https://tomato-live-1-48yb.onrender.com/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "fullName": "Test Customer",
    "email": "customer@example.com",
    "password": "your-password"
  }'
```

Log in:

```bash
curl -X POST \
  https://tomato-live-1-48yb.onrender.com/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "customer@example.com",
    "password": "your-password"
  }'
```

Use the returned JWT to access protected endpoints.

---

## Environment Configuration

Configure the following environment variables before running or deploying the application.

| Variable | Purpose |
|---|---|
| `PORT` | Application port |
| `DATABASE_URL` | PostgreSQL JDBC connection URL |
| `DATABASE_USERNAME` | Database username |
| `DATABASE_PASSWORD` | Database password |
| `JWT_SECRET` | Base64-encoded JWT signing key |
| `ADMIN_EMAIL` | Initial administrator email |
| `ADMIN_PASSWORD` | Initial administrator password |
| `REDIS_HOST` | Redis hostname |
| `REDIS_PORT` | Redis port |
| `RABBITMQ_HOST` | RabbitMQ hostname |
| `RABBITMQ_PORT` | RabbitMQ port |
| `RABBITMQ_USERNAME` | RabbitMQ username |
| `RABBITMQ_PASSWORD` | RabbitMQ password |
| `RABBITMQ_VIRTUAL_HOST` | RabbitMQ virtual host |
| `RABBITMQ_SSL_ENABLED` | Enable RabbitMQ TLS |

**Security considerations:**

- Never commit production credentials to Git.
- Never expose JWT signing keys.
- Use environment variables for sensitive configuration.
- Use TLS for external messaging connections.
- Rotate credentials if they are accidentally exposed.

---

## Running Locally

### Prerequisites

- Java 17 or later.
- Maven.
- Docker.
- Docker Compose.

### 1. Clone the Repository

```bash
git clone https://github.com/kp5406mbi-cloud/tomato-live.git

cd tomato-live
```

### 2. Configure Environment Variables

Provide the required PostgreSQL, Redis, RabbitMQ, JWT, and administrator configuration.

### 3. Start Infrastructure

```bash
docker compose up -d
```

### 4. Build the Application

```bash
mvn clean package -DskipTests
```

### 5. Run the Application

```bash
mvn spring-boot:run
```

The application runs on port `8080` by default, unless overridden through the `PORT` environment variable.

### 6. Access API Documentation

```text
http://localhost:8080/swagger-ui/index.html
```

---

## Deployment Architecture

The production deployment uses managed infrastructure.

| Component | Service |
|---|---|
| Spring Boot Backend | Render Web Service |
| Relational Database | Render PostgreSQL |
| Redis Infrastructure | Render Key Value |
| Message Broker | CloudAMQP |
| Container Runtime | Docker |

### Health Monitoring

The application exposes a health endpoint:

```text
/actuator/health
```

This endpoint can be used to verify application availability.

---

## Current Limitations and Future Improvements

The following challenge-specific capabilities are not yet implemented or have not been verified against the required evaluation contract.

| Feature | Current Status |
|---|---|
| Order creation idempotency using `Idempotency-Key` | Not implemented or verified |
| Time-limited rider offers | Not implemented or verified |
| Automatic reassignment after offer timeout | Not implemented or verified |
| Rider offer acceptance workflow | Not implemented or verified |
| SSE/WebSocket real-time tracking | Not implemented or verified |
| Signed and replay-protected payment webhook | Not implemented or verified |
| AI-powered order support and delay classification | Not implemented or verified |
| Challenge-specific evaluation actor endpoint | Not implemented or verified |
| Challenge-specific rider-offer endpoints | Not implemented or verified |
| `/docs` documentation route | Not configured; Swagger UI is available at `/swagger-ui/index.html` |
| High-concurrency dispatch simulation | Not completed or verified |

Additional engineering improvements include:

- Transactional outbox for reliable event publication.
- Retry and dead-letter queue strategies.
- More comprehensive automated integration testing.
- Road-network-based ETA estimation.
- Observability through structured logs and metrics.
- Load testing under concurrent order and dispatch workloads.

---

## Project Objective

Tomato Live demonstrates the implementation of a modular food delivery backend with secure authentication, persistent order management, rider operations, and asynchronous dispatch infrastructure.

The project focuses on backend engineering concepts such as:

- REST API design.
- Authentication and authorization.
- Relational database modelling.
- Event-driven architecture.
- Asynchronous processing.
- Database transaction management.
- Concurrency control.
- Geospatial distance calculations.
- Containerization and cloud deployment.

It provides a foundation for further development toward a scalable, fault-tolerant food delivery platform.

---

## License

This project is currently provided for educational and demonstration purposes.
