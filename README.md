# Movie Booking System - Microservices Architecture

## Overview

A distributed Movie Booking System built using **Spring Boot 3.x**, **Java 21**, and **Saga Choreography Pattern** for managing distributed transactions across microservices.

## Architecture

This system implements a **microservices architecture** with **event-driven choreography** using **Apache Kafka** for inter-service communication.

### Services

1. **booking-service** - Manages movie ticket bookings
2. **seat-service** - Handles seat reservations and releases
3. **payment-service** - Processes payments

### Technology Stack

- **Java 21**
- **Spring Boot 3.x**
- **Spring Web** - REST API development
- **Spring Data JPA** - Data persistence
- **H2 Database** - In-memory database
- **Spring Kafka** - Event streaming
- **Lombok** - Boilerplate code reduction
- **Bean Validation** - Request validation
- **OpenAPI/Swagger** - API documentation
- **JUnit 5** - Unit testing
- **Testcontainers** - Integration testing
- **Maven** - Build tool

## Business Flow

### Movie Ticket Booking Workflow

```
1. User requests booking → booking-service creates PENDING booking
2. booking-service publishes BookingCreatedEvent
3. seat-service reserves seats
   → Success: Publishes SeatReservedEvent
   → Failure: Publishes SeatReservationFailedEvent
4. payment-service processes payment (on SeatReservedEvent)
   → Success: Publishes PaymentCompletedEvent → booking CONFIRMED
   → Failure: Publishes PaymentFailedEvent → seats released → booking FAILED
```

## Saga Choreography Pattern

### Events

| Event | Publisher | Consumer | Purpose |
|-------|-----------|----------|----------|
| `BookingCreatedEvent` | booking-service | seat-service | Initiate seat reservation |
| `SeatReservedEvent` | seat-service | payment-service | Trigger payment |
| `SeatReservationFailedEvent` | seat-service | booking-service | Mark booking as failed |
| `PaymentCompletedEvent` | payment-service | booking-service | Confirm booking |
| `PaymentFailedEvent` | payment-service | seat-service, booking-service | Compensate transaction |
| `SeatReleasedEvent` | seat-service | booking-service | Notify seat release |

## Project Structure

```
movie-booking-system/
├── booking-service/
│   ├── src/main/java/com/moviebooking/booking/
│   │   ├── controller/
│   │   ├── service/
│   │   ├── repository/
│   │   ├── entity/
│   │   ├── dto/
│   │   ├── event/
│   │   ├── consumer/
│   │   ├── producer/
│   │   ├── config/
│   │   ├── exception/
│   │   └── mapper/
│   └── pom.xml
├── seat-service/
│   └── (same structure)
├── payment-service/
│   └── (same structure)
└── README.md
```

## Running the System Locally

### Prerequisites

- Java 21
- Maven 3.8+
- Docker (for Kafka - optional, can use embedded)

### Step 1: Start Kafka (Optional - Using Docker)

```bash
docker-compose up -d
```

### Step 2: Start All Services

```bash
# Terminal 1 - Booking Service
cd booking-service
mvn spring-boot:run

# Terminal 2 - Seat Service
cd seat-service
mvn spring-boot:run

# Terminal 3 - Payment Service
cd payment-service
mvn spring-boot:run
```

### Service Ports

- **booking-service**: http://localhost:8081
- **seat-service**: http://localhost:8082
- **payment-service**: http://localhost:8083

### API Documentation (Swagger)

- Booking Service: http://localhost:8081/swagger-ui.html
- Seat Service: http://localhost:8082/swagger-ui.html
- Payment Service: http://localhost:8083/swagger-ui.html

## API Endpoints

### Booking Service

```bash
# Create Booking
POST http://localhost:8081/api/bookings
Content-Type: application/json
{
  "movieId": "MOV001",
  "seatNumbers": ["A1", "A2"],
  "amount": 25.00
}

# Get Booking
GET http://localhost:8081/api/bookings/{id}
```

### Seat Service

```bash
# Get Available Seats
GET http://localhost:8082/api/seats/{movieId}
```

### Payment Service

```bash
# Get Payment
GET http://localhost:8083/api/payments/{id}
```

## Testing Scenarios

### 1. Successful Booking Flow
```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1", "A2"],
    "amount": 25.00
  }'
```

### 2. Seat Reservation Failure
- Book seats that are already reserved
- Verify booking status becomes FAILED

### 3. Payment Failure
- Use amount > 1000 to simulate payment failure
- Verify seats are released and booking fails

## Database Access

### H2 Console

- Booking Service: http://localhost:8081/h2-console
  - JDBC URL: `jdbc:h2:mem:bookingdb`
  - Username: `sa`
  - Password: (empty)

- Seat Service: http://localhost:8082/h2-console
  - JDBC URL: `jdbc:h2:mem:seatdb`

- Payment Service: http://localhost:8083/h2-console
  - JDBC URL: `jdbc:h2:mem:paymentdb`

## Key Features

✅ **Saga Choreography** - Distributed transaction management  
✅ **Event-Driven Architecture** - Kafka-based messaging  
✅ **Eventual Consistency** - No distributed locks  
✅ **Compensation Transactions** - Automatic rollback on failures  
✅ **Idempotent Event Processing** - Duplicate event handling  
✅ **Clean Architecture** - SOLID principles  
✅ **Comprehensive Testing** - Unit & Integration tests  
✅ **API Documentation** - OpenAPI/Swagger  
✅ **Exception Handling** - Global error handling  

## Architecture Diagrams

See [ARCHITECTURE.md](./ARCHITECTURE.md) for detailed architecture diagrams and sequence flows.

## License

MIT License
