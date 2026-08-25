# API Reference - Movie Booking System

## Base URLs

- **Booking Service**: `http://localhost:8081`
- **Seat Service**: `http://localhost:8082`
- **Payment Service**: `http://localhost:8083`

## Swagger/OpenAPI Documentation

- **Booking Service**: http://localhost:8081/swagger-ui.html
- **Seat Service**: http://localhost:8082/swagger-ui.html
- **Payment Service**: http://localhost:8083/swagger-ui.html

---

## Booking Service APIs

### 1. Create Booking

**Endpoint**: `POST /api/bookings`

**Description**: Creates a new movie ticket booking and initiates the saga workflow.

**Request Body**:
```json
{
  "movieId": "string (required, max 50 chars)",
  "seatNumbers": ["string"] (required, 1-10 seats),
  "amount": number (required, 0.01-10000.00)
}
```

**Example Request**:
```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1", "A2"],
    "amount": 25.00
  }'
```

**Success Response** (`201 Created`):
```json
{
  "id": 1,
  "movieId": "MOV001",
  "seatNumbers": ["A1", "A2"],
  "amount": 25.00,
  "status": "PENDING",
  "createdAt": "2026-08-25T10:30:00",
  "updatedAt": "2026-08-25T10:30:00"
}
```

**Status Values**:
- `PENDING` - Initial state
- `CONFIRMED` - Booking successful
- `FAILED` - Booking failed
- `CANCELLED` - Booking cancelled

**Error Response** (`400 Bad Request`):
```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request data",
  "path": "/api/bookings",
  "validationErrors": {
    "movieId": "Movie ID is required",
    "amount": "Amount must be greater than zero"
  }
}
```

---

### 2. Get Booking by ID

**Endpoint**: `GET /api/bookings/{id}`

**Description**: Retrieves booking details by booking ID.

**Path Parameters**:
- `id` (Long) - Booking ID

**Example Request**:
```bash
curl http://localhost:8081/api/bookings/1
```

**Success Response** (`200 OK`):
```json
{
  "id": 1,
  "movieId": "MOV001",
  "seatNumbers": ["A1", "A2"],
  "amount": 25.00,
  "status": "CONFIRMED",
  "createdAt": "2026-08-25T10:30:00",
  "updatedAt": "2026-08-25T10:30:15"
}
```

**Error Response** (`404 Not Found`):
```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Booking not found with ID: 999",
  "path": "/api/bookings/999"
}
```

---

### 3. Get All Bookings

**Endpoint**: `GET /api/bookings`

**Description**: Retrieves all movie ticket bookings.

**Example Request**:
```bash
curl http://localhost:8081/api/bookings
```

**Success Response** (`200 OK`):
```json
[
  {
    "id": 1,
    "movieId": "MOV001",
    "seatNumbers": ["A1", "A2"],
    "amount": 25.00,
    "status": "CONFIRMED",
    "createdAt": "2026-08-25T10:30:00",
    "updatedAt": "2026-08-25T10:30:15"
  },
  {
    "id": 2,
    "movieId": "MOV001",
    "seatNumbers": ["B1", "B2"],
    "amount": 1500.00,
    "status": "FAILED",
    "createdAt": "2026-08-25T10:35:00",
    "updatedAt": "2026-08-25T10:35:10"
  }
]
```

---

## Seat Service APIs

### 4. Get Available Seats by Movie

**Endpoint**: `GET /api/seats/{movieId}`

**Description**: Retrieves all available seats for a specific movie.

**Path Parameters**:
- `movieId` (String) - Movie ID

**Example Request**:
```bash
curl http://localhost:8082/api/seats/MOV001
```

**Success Response** (`200 OK`):
```json
[
  {
    "id": 3,
    "movieId": "MOV001",
    "seatNumber": "A3",
    "status": "AVAILABLE",
    "bookingId": null,
    "createdAt": "2026-08-25T09:00:00",
    "updatedAt": "2026-08-25T09:00:00"
  },
  {
    "id": 4,
    "movieId": "MOV001",
    "seatNumber": "A4",
    "status": "AVAILABLE",
    "bookingId": null,
    "createdAt": "2026-08-25T09:00:00",
    "updatedAt": "2026-08-25T09:00:00"
  }
]
```

**Status Values**:
- `AVAILABLE` - Seat can be booked
- `RESERVED` - Seat is booked
- `BLOCKED` - Seat is unavailable

---

### 5. Get All Seats by Movie

**Endpoint**: `GET /api/seats/{movieId}/all`

**Description**: Retrieves all seats (available and reserved) for a specific movie.

**Example Request**:
```bash
curl http://localhost:8082/api/seats/MOV001/all
```

**Success Response** (`200 OK`):
```json
[
  {
    "id": 1,
    "movieId": "MOV001",
    "seatNumber": "A1",
    "status": "RESERVED",
    "bookingId": 1,
    "createdAt": "2026-08-25T09:00:00",
    "updatedAt": "2026-08-25T10:30:05"
  },
  {
    "id": 2,
    "movieId": "MOV001",
    "seatNumber": "A2",
    "status": "RESERVED",
    "bookingId": 1,
    "createdAt": "2026-08-25T09:00:00",
    "updatedAt": "2026-08-25T10:30:05"
  },
  {
    "id": 3,
    "movieId": "MOV001",
    "seatNumber": "A3",
    "status": "AVAILABLE",
    "bookingId": null,
    "createdAt": "2026-08-25T09:00:00",
    "updatedAt": "2026-08-25T09:00:00"
  }
]
```

---

## Payment Service APIs

### 6. Get Payment by ID

**Endpoint**: `GET /api/payments/{id}`

**Description**: Retrieves payment details by payment ID.

**Example Request**:
```bash
curl http://localhost:8083/api/payments/1
```

**Success Response** (`200 OK`):
```json
{
  "id": 1,
  "bookingId": 1,
  "amount": 25.00,
  "status": "SUCCESS",
  "transactionId": "TXN-A1B2C3D4",
  "createdAt": "2026-08-25T10:30:10",
  "updatedAt": "2026-08-25T10:30:12"
}
```

**Status Values**:
- `PENDING` - Payment processing
- `SUCCESS` - Payment successful
- `FAILED` - Payment failed

---

### 7. Get Payment by Booking ID

**Endpoint**: `GET /api/payments/booking/{bookingId}`

**Description**: Retrieves payment by booking ID.

**Example Request**:
```bash
curl http://localhost:8083/api/payments/booking/1
```

**Success Response** (`200 OK`):
```json
{
  "id": 1,
  "bookingId": 1,
  "amount": 25.00,
  "status": "SUCCESS",
  "transactionId": "TXN-A1B2C3D4",
  "createdAt": "2026-08-25T10:30:10",
  "updatedAt": "2026-08-25T10:30:12"
}
```

**Error Response** (`404 Not Found`):
```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Payment not found for booking ID: 999",
  "path": "/api/payments/booking/999"
}
```

---

## Actuator Health Check APIs

### 8. Booking Service Health

**Endpoint**: `GET /actuator/health`

**Example Request**:
```bash
curl http://localhost:8081/actuator/health
```

**Success Response** (`200 OK`):
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "H2"
      }
    },
    "diskSpace": {
      "status": "UP"
    },
    "ping": {
      "status": "UP"
    }
  }
}
```

### 9. Seat Service Health

```bash
curl http://localhost:8082/actuator/health
```

### 10. Payment Service Health

```bash
curl http://localhost:8083/actuator/health
```

---

## Complete Workflow Example

### Scenario: Book 2 Seats for Movie MOV001

#### Step 1: Check Available Seats

```bash
curl http://localhost:8082/api/seats/MOV001
```

**Response**: List of available seats

#### Step 2: Create Booking

```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1", "A2"],
    "amount": 25.00
  }'
```

**Response**:
```json
{
  "id": 1,
  "movieId": "MOV001",
  "seatNumbers": ["A1", "A2"],
  "amount": 25.00,
  "status": "PENDING",
  "createdAt": "2026-08-25T10:30:00",
  "updatedAt": "2026-08-25T10:30:00"
}
```

#### Step 3: Wait 2-3 seconds for saga to complete

#### Step 4: Check Booking Status

```bash
curl http://localhost:8081/api/bookings/1
```

**Response**:
```json
{
  "id": 1,
  "movieId": "MOV001",
  "seatNumbers": ["A1", "A2"],
  "amount": 25.00,
  "status": "CONFIRMED",
  "createdAt": "2026-08-25T10:30:00",
  "updatedAt": "2026-08-25T10:30:15"
}
```

#### Step 5: Verify Seats Reserved

```bash
curl http://localhost:8082/api/seats/MOV001/all | jq '.[] | select(.seatNumber == "A1" or .seatNumber == "A2")'
```

**Response**:
```json
{
  "id": 1,
  "movieId": "MOV001",
  "seatNumber": "A1",
  "status": "RESERVED",
  "bookingId": 1,
  "createdAt": "2026-08-25T09:00:00",
  "updatedAt": "2026-08-25T10:30:05"
}
```

#### Step 6: Check Payment

```bash
curl http://localhost:8083/api/payments/booking/1
```

**Response**:
```json
{
  "id": 1,
  "bookingId": 1,
  "amount": 25.00,
  "status": "SUCCESS",
  "transactionId": "TXN-A1B2C3D4",
  "createdAt": "2026-08-25T10:30:10",
  "updatedAt": "2026-08-25T10:30:12"
}
```

---

## Error Handling

### Common Error Responses

#### 400 Bad Request - Validation Error

```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid request data",
  "path": "/api/bookings",
  "validationErrors": {
    "movieId": "Movie ID is required",
    "seatNumbers": "At least one seat must be selected",
    "amount": "Amount must be greater than zero"
  }
}
```

#### 404 Not Found

```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Booking not found with ID: 999",
  "path": "/api/bookings/999"
}
```

#### 409 Conflict - Seat Already Reserved

```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 409,
  "error": "Conflict",
  "message": "Seat A1 is already reserved",
  "path": "/api/seats"
}
```

#### 500 Internal Server Error

```json
{
  "timestamp": "2026-08-25T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/bookings"
}
```

---

## Payment Failure Simulation

### Configure Failure Threshold

Edit `payment-service/src/main/resources/application.yml`:

```yaml
payment:
  failure-threshold: 1000.00  # Payments > this amount will fail
```

### Test Payment Failure

```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["B1"],
    "amount": 1500.00
  }'
```

**Expected Flow**:
1. Booking created: `PENDING`
2. Seats reserved: `RESERVED`
3. Payment fails: amount > threshold
4. Seats released: `AVAILABLE`
5. Booking status: `FAILED`

---

## Rate Limiting (Future Enhancement)

To implement rate limiting, add Spring Cloud Gateway or use Resilience4j:

```java
@RateLimiter(name = "bookingRateLimiter")
public BookingResponse createBooking(BookingRequest request) {
    // Implementation
}
```

---

## Authentication & Authorization (Future Enhancement)

Add Spring Security with JWT:

```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIs..." \
  -d '{...}'
```

---

## Additional Resources

- **OpenAPI Specification**: Available at `/api-docs` endpoint
- **Swagger UI**: Available at `/swagger-ui.html`
- **H2 Console**: Available at `/h2-console`
- **Actuator Endpoints**: Available at `/actuator/*`

---

## Support

For API issues or questions:
- Review Swagger documentation
- Check application logs
- Verify service health endpoints
- Inspect database using H2 Console
