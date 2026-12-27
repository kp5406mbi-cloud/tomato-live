# Tomato Live — Real-Time Food Order Dispatch & Rider Tracking

A Spring Boot backend for food delivery operations, featuring JWT authentication, order management, rider location updates, and asynchronous rider dispatch using RabbitMQ.

## Overview

Tomato Live is a backend system designed around a food delivery workflow.

When an order becomes ready for pickup, the dispatch service processes the event asynchronously and attempts to assign the nearest eligible rider based on location, availability, and carrying capacity.

The system separates order management, rider management, authentication, and dispatch processing into distinct application modules.

## Live Deployment

- **Backend:** https://tomato-live-1-48yb.onrender.com
- **Health Check:** https://tomato-live-1-48yb.onrender.com/actuator/health
- **Source Code:** https://github.com/kp5406mbi-cloud/tomato-live

## Technology Stack

| Component | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.5 |
| Security | Spring Security, JWT |
| Database | PostgreSQL |
| ORM | Spring Data JPA, Hibernate |
| Message Broker | RabbitMQ |
| Cache / Location Infrastructure | Redis |
| Containerization | Docker |
| Deployment | Render |
| Build Tool | Maven |

## Architecture

The application follows a modular Spring Boot architecture.

```text
                    Client Applications
                            |
                            v
                    Spring Boot API
                            |
          +-----------------+-----------------+
          |                 |                 |
          v                 v                 v
     Auth Module       Order Module      Rider Module
          |                 |                 |
          v                 v                 v
      JWT Security      PostgreSQL       Location Updates
                            |
                            v
                     Order State Change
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
                  Dispatch Assignment
                            |
              +-------------+-------------+
              |                           |
              v                           v
        PostgreSQL                     Redis
      Assignment Data              Location Data
```

### Asynchronous Dispatch

Dispatch processing is separated from the HTTP request lifecycle.

The dispatch workflow uses:

1. An order-ready event published after the database transaction commits.
2. A durable RabbitMQ exchange and queue.
3. A background dispatch consumer.
4. Rider eligibility checks based on availability, GPS freshness, and capacity.
5. Nearest-rider selection using the Haversine distance formula.
6. Database locking and rider versioning to reduce conflicting assignments.

An administrative dispatch retry endpoint is also available.

## Implemented Features

### 1. Authentication and Authorization

- JWT-based authentication.
- Spring Security integration.
- Role-based access control.
- CUSTOMER, RESTAURANT, RIDER, and ADMIN roles.
- BCrypt password hashing.
- Protected endpoints for role-specific operations.

### 2. Restaurant Management

- Restaurant registration and management.
- Restaurant discovery.
- Search by restaurant name and city.
- Restaurant-owner application workflow.
- Administrative approval and rejection of owner applications.
- Restaurant activation and deactivation.

### 3. Menu Management

- Restaurant-specific menu items.
- Menu availability management.
- Restaurant ownership validation.
- Menu item updates and deletion.

### 4. Order Management

- Customer order creation.
- Order history and order retrieval.
- Restaurant order management.
- Order status transitions.
- Order cancellation.
- Server-side price validation.
- Delivery fee calculation.
- Order and payment status tracking.

Implemented order states include:

`PLACED → CONFIRMED → PREPARING → READY_FOR_PICKUP → PICKED_UP → DELIVERED`

Cancellation and rejection states are also supported.

### 5. Rider Management

- Rider availability management.
- Rider GPS location updates.
- Rider capacity tracking.
- Order pickup and delivery operations.
- Assignment validation.
- Rider load management.

### 6. Dispatch Engine

- RabbitMQ-based asynchronous dispatch.
- Durable exchange and queue configuration.
- Background dispatch worker.
- Nearest eligible rider selection.
- GPS freshness validation.
- Rider capacity validation.
- Database locking during assignment.
- Administrative dispatch retry.

### 7. Order Tracking

- Order tracking endpoint.
- Rider location retrieval.
- Haversine distance calculation.
- Approximate ETA calculation using an assumed travel speed.

The current ETA is a straight-line-distance estimate rather than a road-network routing estimate.

## API Reference

Base path: `/api`

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a customer |
| POST | `/auth/login` | Authenticate and obtain JWT |

### Restaurants

| Method | Endpoint | Description |
|---|---|---|
| GET | `/restaurants` | List active restaurants |
| GET | `/restaurants/{id}` | Get restaurant details |
| GET | `/restaurants/city/{city}` | Search by city |
| GET | `/restaurants/search?name=` | Search by name |
| GET | `/restaurants/my` | Get owner's restaurants |
| POST | `/restaurants` | Create restaurant |
| PUT | `/restaurants/{id}` | Update restaurant |
| PATCH | `/restaurants/{id}/status` | Change restaurant status |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/orders` | Create an order |
| GET | `/orders/my` | Get customer order history |
| GET | `/orders/{id}` | Get order details |
| PATCH | `/orders/{id}/cancel` | Cancel an order |
| GET | `/restaurants/{restaurantId}/orders` | Get restaurant orders |
| PATCH | `/orders/{id}/status` | Update order status |
| GET | `/orders/{orderId}/tracking` | Retrieve tracking information |

### Riders

| Method | Endpoint | Description |
|---|---|---|
| PATCH | `/riders/me/status` | Update rider availability |
| PUT | `/riders/me/location` | Update rider location |
| PATCH | `/riders/me/orders/{orderId}/pickup` | Mark order as picked up |
| PATCH | `/riders/me/orders/{orderId}/deliver` | Mark order as delivered |

### Administration

| Method | Endpoint | Description |
|---|---|---|
| GET | `/admin/restaurant-requests/pending` | List pending owner applications |
| PUT | `/admin/restaurant-requests/{id}/approve` | Approve owner application |
| PUT | `/admin/restaurant-requests/{id}/reject` | Reject owner application |
| POST | `/admin/dispatch/{orderId}/retry` | Retry dispatch |

All protected endpoints require a JWT Bearer token.

## Environment Configuration

Configure the following environment variables before deployment:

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

Never commit credentials, signing keys, or production environment files to Git.

## Running Locally

### Prerequisites

- Java 17+
- Maven
- Docker and Docker Compose

### Clone the repository

```bash
git clone https://github.com/kp5406mbi-cloud/tomato-live.git
cd tomato-live
```

### Configure environment variables

Provide PostgreSQL, Redis, RabbitMQ, JWT, and administrator configuration.

### Start infrastructure

```bash
docker compose up -d
```

### Run the application

```bash
mvn spring-boot:run
```

The application runs on port 8080 by default.

## Deployment

The application is containerized using Docker and deployed on Render.

Production infrastructure:

- Render Web Service for the Spring Boot application.
- Render PostgreSQL for persistent relational data.
- Render Key Value for Redis.
- CloudAMQP for managed RabbitMQ messaging.

Health endpoint:

`/actuator/health`

## Current Limitations

The following features are not yet implemented or have not been verified against the challenge's required contract:

- Idempotency-Key support for order creation.
- Time-limited rider offers with automatic reassignment after 30 seconds.
- SSE/WebSocket-based real-time tracking.
- Signed and replay-protected payment webhook processing.
- AI-powered order support and delay classification.
- Challenge-specific evaluation actor and rider-offer endpoints.
- Full OpenAPI documentation at `/docs`.
- Automated high-concurrency dispatch simulation.

The current tracking implementation provides polling-based tracking with approximate ETA.

## Project Objective

The objective of Tomato Live is to demonstrate a modular food-delivery backend with secure authentication, persistent order management, rider operations, and asynchronous dispatch infrastructure.

The project provides a foundation for further development toward a high-throughput, fault-tolerant delivery platform.

## License

This project is currently provided for educational and demonstration purposes.
