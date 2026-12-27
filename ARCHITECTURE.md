\# Tomato Live — System Architecture



\## 1. Overview



Tomato Live is a food delivery backend built using Java 17 and Spring Boot. It manages customers, restaurants, orders, riders, and asynchronous order dispatch.



The system uses PostgreSQL for persistent data storage and RabbitMQ for asynchronous dispatch processing.



\## 2. Technology Stack



\- Java 17

\- Spring Boot 3.5

\- Spring Security and JWT

\- PostgreSQL

\- Spring Data JPA and Hibernate

\- RabbitMQ

\- Redis infrastructure

\- Docker

\- Render



\## 3. High-Level Architecture



```text

&#x20;                 Client Applications

&#x20;                        |

&#x20;                        v

&#x20;                 Spring Boot REST API

&#x20;                        |

&#x20;      +-----------------+------------------+

&#x20;      |                 |                  |

&#x20;      v                 v                  v

&#x20;Authentication     Order Module       Rider Module

&#x20;      |                 |                  |

&#x20;      v                 v                  v

&#x20;JWT Security       PostgreSQL        Location Updates

&#x20;                        |

&#x20;                        v

&#x20;                 Order Status Change

&#x20;                        |

&#x20;                        v

&#x20;                  Order Ready Event

&#x20;                        |

&#x20;                        v

&#x20;                  RabbitMQ Exchange

&#x20;                        |

&#x20;                        v

&#x20;                   Dispatch Queue

&#x20;                        |

&#x20;                        v

&#x20;                  Dispatch Worker

&#x20;                        |

&#x20;                        v

&#x20;                  Dispatch Service

&#x20;                        |

&#x20;                        v

&#x20;                 Rider Assignment

```



\## 4. Order Dispatch Workflow



1\. A customer creates an order.

2\. The restaurant processes the order.

3\. The restaurant updates the order status to READY\_FOR\_PICKUP.

4\. An order-ready event is published after the database transaction commits.

5\. RabbitMQ delivers the event to the dispatch queue.

6\. The background dispatch worker processes the event.

7\. The dispatch service evaluates eligible riders.

8\. The nearest eligible rider is selected.

9\. The assignment and rider load are updated in the database.



Dispatch processing is separated from the HTTP request lifecycle.



\## 5. Rider Selection Algorithm



The dispatch service considers:



\- Rider availability.

\- GPS location freshness.

\- Remaining rider capacity.

\- Distance between the restaurant and rider.



Distance is calculated using the Haversine formula.



The nearest eligible rider is selected for assignment.



\## 6. Concurrency and Data Consistency



The application uses database transactions, locking, and rider versioning to reduce conflicting rider assignments.



Assignment operations validate rider eligibility and available capacity before updating the assignment.



The current implementation does not include a transactional outbox or a complete automatic reassignment workflow.



\## 7. Order Lifecycle



```text

PLACED

&#x20; |

&#x20; v

CONFIRMED

&#x20; |

&#x20; v

PREPARING

&#x20; |

&#x20; v

READY\_FOR\_PICKUP

&#x20; |

&#x20; v

PICKED\_UP

&#x20; |

&#x20; v

DELIVERED

```



Cancellation and rejection are also supported states.



\## 8. Data Model



The main domain concepts include:



\- User: authentication identity and role.

\- Restaurant: restaurant details and ownership.

\- Menu Item: restaurant-specific food items.

\- Order: customer order, restaurant, amount, and status.

\- Order Item: menu item and quantity associated with an order.

\- Rider: availability, capacity, and location.

\- Dispatch Assignment: rider assignment associated with an order.



These concepts describe the domain model; consult the JPA entities for the exact database relationships and constraints.



\## 9. Architectural Trade-offs



\### RabbitMQ for asynchronous dispatch



Dispatch is processed in a background consumer instead of blocking the order-status request.



\### PostgreSQL for persistent state



Orders, users, restaurants, and rider assignment information are stored in a relational database.



\### Haversine distance



Straight-line distance provides a lightweight rider-selection estimate. It does not account for actual road routes or traffic.



\### Database locking and versioning



These mechanisms reduce conflicting updates, but high-concurrency behavior still requires dedicated load testing.



\## 10. Known Limitations



\- Idempotency-Key support is not implemented or verified.

\- Time-limited rider offers are not implemented or verified.

\- Automatic reassignment is not implemented or verified.

\- SSE/WebSocket tracking is not implemented or verified.

\- Payment webhook integration is not implemented or verified.

\- High-concurrency dispatch testing has not been completed.

\- Transactional outbox is not implemented.

