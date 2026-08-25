# Architecture Documentation

## High-Level Architecture

```mermaid
graph TB
    subgraph "Client Layer"
        CLIENT[Client Application]
    end

    subgraph "API Gateway Layer (Future)"
        GATEWAY[API Gateway]
    end

    subgraph "Microservices"
        BOOKING[Booking Service<br/>:8081]
        SEAT[Seat Service<br/>:8082]
        PAYMENT[Payment Service<br/>:8083]
    end

    subgraph "Event Bus"
        KAFKA[Apache Kafka<br/>Event Streaming Platform]
    end

    subgraph "Data Layer"
        DB1[(H2 Database<br/>Booking DB)]
        DB2[(H2 Database<br/>Seat DB)]
        DB3[(H2 Database<br/>Payment DB)]
    end

    CLIENT -->|HTTP/REST| BOOKING
    CLIENT -->|HTTP/REST| SEAT
    CLIENT -->|HTTP/REST| PAYMENT

    BOOKING -->|Publish Events| KAFKA
    SEAT -->|Publish Events| KAFKA
    PAYMENT -->|Publish Events| KAFKA

    KAFKA -->|Consume Events| BOOKING
    KAFKA -->|Consume Events| SEAT
    KAFKA -->|Consume Events| PAYMENT

    BOOKING -->|JPA| DB1
    SEAT -->|JPA| DB2
    PAYMENT -->|JPA| DB3

    style BOOKING fill:#4A90E2
    style SEAT fill:#50C878
    style PAYMENT fill:#F39C12
    style KAFKA fill:#231F20
    style CLIENT fill:#95A5A6
```

## Saga Choreography Sequence Diagram

### Successful Booking Flow

```mermaid
sequenceDiagram
    participant Client
    participant BookingService
    participant Kafka
    participant SeatService
    participant PaymentService
    participant BookingDB
    participant SeatDB
    participant PaymentDB

    Client->>BookingService: POST /api/bookings
    BookingService->>BookingDB: Save Booking (PENDING)
    BookingDB-->>BookingService: Booking Saved
    BookingService->>Kafka: Publish BookingCreatedEvent
    BookingService-->>Client: 201 Created (Booking ID)

    Kafka->>SeatService: Consume BookingCreatedEvent
    SeatService->>SeatDB: Check Seat Availability
    SeatDB-->>SeatService: Seats Available
    SeatService->>SeatDB: Reserve Seats (RESERVED)
    SeatDB-->>SeatService: Seats Reserved
    SeatService->>Kafka: Publish SeatReservedEvent

    Kafka->>PaymentService: Consume SeatReservedEvent
    PaymentService->>PaymentDB: Create Payment Record
    PaymentService->>PaymentService: Process Payment
    PaymentService->>PaymentDB: Update Payment (SUCCESS)
    PaymentDB-->>PaymentService: Payment Completed
    PaymentService->>Kafka: Publish PaymentCompletedEvent

    Kafka->>BookingService: Consume PaymentCompletedEvent
    BookingService->>BookingDB: Update Booking (CONFIRMED)
    BookingDB-->>BookingService: Booking Confirmed

    Note over Client,PaymentDB: Booking Successfully Completed
```

### Compensation Flow - Payment Failure

```mermaid
sequenceDiagram
    participant Client
    participant BookingService
    participant Kafka
    participant SeatService
    participant PaymentService
    participant BookingDB
    participant SeatDB
    participant PaymentDB

    Client->>BookingService: POST /api/bookings
    BookingService->>BookingDB: Save Booking (PENDING)
    BookingService->>Kafka: Publish BookingCreatedEvent
    BookingService-->>Client: 201 Created

    Kafka->>SeatService: Consume BookingCreatedEvent
    SeatService->>SeatDB: Reserve Seats (RESERVED)
    SeatService->>Kafka: Publish SeatReservedEvent

    Kafka->>PaymentService: Consume SeatReservedEvent
    PaymentService->>PaymentDB: Create Payment Record
    PaymentService->>PaymentService: Process Payment
    PaymentService->>PaymentDB: Update Payment (FAILED)
    PaymentService->>Kafka: Publish PaymentFailedEvent

    Kafka->>SeatService: Consume PaymentFailedEvent
    SeatService->>SeatDB: Release Seats (AVAILABLE)
    SeatService->>Kafka: Publish SeatReleasedEvent

    Kafka->>BookingService: Consume PaymentFailedEvent
    BookingService->>BookingDB: Update Booking (FAILED)

    Note over Client,PaymentDB: Compensation Completed - Rollback Successful
```

### Compensation Flow - Seat Reservation Failure

```mermaid
sequenceDiagram
    participant Client
    participant BookingService
    participant Kafka
    participant SeatService
    participant BookingDB
    participant SeatDB

    Client->>BookingService: POST /api/bookings
    BookingService->>BookingDB: Save Booking (PENDING)
    BookingService->>Kafka: Publish BookingCreatedEvent
    BookingService-->>Client: 201 Created

    Kafka->>SeatService: Consume BookingCreatedEvent
    SeatService->>SeatDB: Check Seat Availability
    SeatDB-->>SeatService: Seats NOT Available
    SeatService->>Kafka: Publish SeatReservationFailedEvent

    Kafka->>BookingService: Consume SeatReservationFailedEvent
    BookingService->>BookingDB: Update Booking (FAILED)

    Note over Client,SeatDB: Booking Failed - Seats Unavailable
```

## Event Flow Diagram

```mermaid
graph LR
    subgraph "Booking Service"
        B1[Create Booking]
        B2[Update to CONFIRMED]
        B3[Update to FAILED]
    end

    subgraph "Seat Service"
        S1[Reserve Seats]
        S2[Release Seats]
    end

    subgraph "Payment Service"
        P1[Process Payment]
    end

    subgraph "Kafka Topics"
        T1[booking-created]
        T2[seat-reserved]
        T3[seat-reservation-failed]
        T4[payment-completed]
        T5[payment-failed]
        T6[seat-released]
    end

    B1 -->|Publish| T1
    T1 -->|Consume| S1
    
    S1 -->|Publish Success| T2
    S1 -->|Publish Failure| T3
    
    T2 -->|Consume| P1
    T3 -->|Consume| B3
    
    P1 -->|Publish Success| T4
    P1 -->|Publish Failure| T5
    
    T4 -->|Consume| B2
    T5 -->|Consume| S2
    T5 -->|Consume| B3
    
    S2 -->|Publish| T6

    style T1 fill:#FF6B6B
    style T2 fill:#4ECDC4
    style T3 fill:#FFE66D
    style T4 fill:#95E1D3
    style T5 fill:#F38181
    style T6 fill:#AA96DA
```

## Database Schema

### Booking Service Database

```sql
CREATE TABLE bookings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id VARCHAR(50) NOT NULL,
    seat_numbers VARCHAR(500) NOT NULL,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_booking_status ON bookings(status);
CREATE INDEX idx_movie_id ON bookings(movie_id);
```

### Seat Service Database

```sql
CREATE TABLE seats (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    movie_id VARCHAR(50) NOT NULL,
    seat_number VARCHAR(10) NOT NULL,
    status VARCHAR(20) NOT NULL,
    booking_id BIGINT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_movie_seat UNIQUE (movie_id, seat_number)
);

CREATE INDEX idx_seat_status ON seats(status);
CREATE INDEX idx_movie_id ON seats(movie_id);
CREATE INDEX idx_booking_id ON seats(booking_id);
```

### Payment Service Database

```sql
CREATE TABLE payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    booking_id BIGINT NOT NULL UNIQUE,
    amount DECIMAL(10,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    transaction_id VARCHAR(100),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE INDEX idx_payment_status ON payments(status);
CREATE INDEX idx_booking_id ON payments(booking_id);
```

## Design Patterns & Principles

### 1. Saga Choreography Pattern
- **No central orchestrator**
- **Event-driven coordination**
- **Autonomous services**
- **Compensation transactions**

### 2. SOLID Principles
- **Single Responsibility**: Each service handles one domain
- **Open/Closed**: Services extensible via events
- **Liskov Substitution**: Interface-based design
- **Interface Segregation**: Focused interfaces
- **Dependency Inversion**: Depend on abstractions

### 3. Domain-Driven Design
- **Bounded Contexts**: Each service is a bounded context
- **Aggregates**: Booking, Seat, Payment aggregates
- **Domain Events**: Business events for communication

### 4. Clean Architecture
- **Separation of Concerns**: Controller → Service → Repository
- **Dependency Rule**: Dependencies point inward
- **Framework Independence**: Business logic isolated

## Non-Functional Requirements

### 1. Reliability
- **Idempotent Event Processing**: Handle duplicate events
- **Retry Mechanism**: Automatic retry with exponential backoff
- **Dead Letter Queue**: Failed message handling

### 2. Scalability
- **Stateless Services**: Horizontal scaling
- **Event-Driven**: Asynchronous processing
- **Database per Service**: Independent scaling

### 3. Maintainability
- **Clean Code**: Readable and documented
- **Comprehensive Testing**: Unit + Integration tests
- **API Documentation**: OpenAPI/Swagger

### 4. Observability
- **Structured Logging**: SLF4J with correlation IDs
- **Exception Handling**: Global error handlers
- **Health Checks**: Actuator endpoints

## Kafka Topics Configuration

| Topic Name | Partitions | Replication Factor | Retention |
|-----------|------------|-------------------|------------|
| `booking-created` | 3 | 1 | 7 days |
| `seat-reserved` | 3 | 1 | 7 days |
| `seat-reservation-failed` | 3 | 1 | 7 days |
| `payment-completed` | 3 | 1 | 7 days |
| `payment-failed` | 3 | 1 | 7 days |
| `seat-released` | 3 | 1 | 7 days |

## Future Enhancements

1. **API Gateway** - Single entry point with routing
2. **Service Discovery** - Eureka/Consul for dynamic discovery
3. **Circuit Breaker** - Resilience4j for fault tolerance
4. **Distributed Tracing** - Zipkin/Jaeger for request tracing
5. **Centralized Configuration** - Spring Cloud Config
6. **Security** - OAuth2/JWT authentication
7. **Rate Limiting** - API throttling
8. **Caching** - Redis for performance
9. **Monitoring** - Prometheus + Grafana
10. **Saga Orchestration** - For complex workflows
