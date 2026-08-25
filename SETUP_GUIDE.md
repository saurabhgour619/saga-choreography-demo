# Movie Booking System - Setup & Run Guide

## Prerequisites

### Required Software

1. **Java Development Kit (JDK) 21**
   - Download: https://www.oracle.com/java/technologies/downloads/#java21
   - Verify installation: `java -version`

2. **Apache Maven 3.8+**
   - Download: https://maven.apache.org/download.cgi
   - Verify installation: `mvn -version`

3. **Docker Desktop** (Optional - for Kafka)
   - Download: https://www.docker.com/products/docker-desktop
   - Verify installation: `docker --version`

### Optional Tools

- **Postman** - For API testing
- **VS Code** or **IntelliJ IDEA** - For code editing
- **Git** - For version control

## Step 1: Clone or Navigate to Project

```bash
cd c:\Projects\movie-booking-system
```

## Step 2: Start Kafka (Choose One Option)

### Option A: Using Docker (Recommended)

```bash
# Start Kafka and Zookeeper using Docker Compose
docker-compose up -d

# Verify containers are running
docker ps

# You should see:
# - zookeeper (port 2181)
# - kafka (port 9092)
# - kafka-ui (port 8090)
```

**Access Kafka UI**: http://localhost:8090

### Option B: Using Embedded Kafka (No Docker Required)

The services are already configured to work with an external Kafka at `localhost:9092`. If Kafka is not running, you'll see connection errors, but the services will start.

For testing without Kafka, you can modify each service's `application.yml` to use an embedded Kafka or mock the Kafka integration in tests.

## Step 3: Build All Services

### Build Booking Service

```bash
cd booking-service
mvn clean install
cd ..
```

### Build Seat Service

```bash
cd seat-service
mvn clean install
cd ..
```

### Build Payment Service

```bash
cd payment-service
mvn clean install
cd ..
```

## Step 4: Start All Services

Open **3 separate terminal windows** and start each service:

### Terminal 1 - Booking Service

```bash
cd booking-service
mvn spring-boot:run
```

**Service URL**: http://localhost:8081
**Swagger UI**: http://localhost:8081/swagger-ui.html
**H2 Console**: http://localhost:8081/h2-console

### Terminal 2 - Seat Service

```bash
cd seat-service
mvn spring-boot:run
```

**Service URL**: http://localhost:8082
**Swagger UI**: http://localhost:8082/swagger-ui.html
**H2 Console**: http://localhost:8082/h2-console

### Terminal 3 - Payment Service

```bash
cd payment-service
mvn spring-boot:run
```

**Service URL**: http://localhost:8083
**Swagger UI**: http://localhost:8083/swagger-ui.html
**H2 Console**: http://localhost:8083/h2-console

## Step 5: Verify Services Are Running

### Health Checks

```bash
# Booking Service
curl http://localhost:8081/actuator/health

# Seat Service
curl http://localhost:8082/actuator/health

# Payment Service
curl http://localhost:8083/actuator/health
```

All services should return: `{"status":"UP"}`

## Step 6: Access H2 Database Consoles

### Booking Service Database

- URL: http://localhost:8081/h2-console
- JDBC URL: `jdbc:h2:mem:bookingdb`
- Username: `sa`
- Password: (leave empty)

### Seat Service Database

- URL: http://localhost:8082/h2-console
- JDBC URL: `jdbc:h2:mem:seatdb`
- Username: `sa`
- Password: (leave empty)

**Note**: Seat service has pre-loaded sample seat data for movies MOV001 and MOV002.

### Payment Service Database

- URL: http://localhost:8083/h2-console
- JDBC URL: `jdbc:h2:mem:paymentdb`
- Username: `sa`
- Password: (leave empty)

## Step 7: Test the System

### Test 1: Successful Booking Flow

```bash
# Create a booking
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1", "A2"],
    "amount": 25.00
  }'
```

**Expected Response**: Booking created with status `PENDING`

```json
{
  "id": 1,
  "movieId": "MOV001",
  "seatNumbers": ["A1", "A2"],
  "amount": 25.00,
  "status": "PENDING",
  "createdAt": "2026-08-25T...",
  "updatedAt": "2026-08-25T..."
}
```

**Wait 2-3 seconds** for saga to complete, then check booking status:

```bash
# Get booking details
curl http://localhost:8081/api/bookings/1
```

**Expected Status**: `CONFIRMED` (after successful payment)

### Test 2: Payment Failure Scenario

```bash
# Create booking with amount > 1000 (configured failure threshold)
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["B1", "B2"],
    "amount": 1500.00
  }'
```

**Expected Behavior**:
1. Booking created with status `PENDING`
2. Seats reserved successfully
3. Payment fails (amount > threshold)
4. Seats released (compensation)
5. Booking status changes to `FAILED`

### Test 3: Seat Already Reserved

```bash
# Try to book same seats again
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1", "A2"],
    "amount": 25.00
  }'
```

**Expected Behavior**:
1. Booking created with status `PENDING`
2. Seat reservation fails (already reserved)
3. Booking status changes to `FAILED`

### Test 4: Check Available Seats

```bash
# Get available seats for movie
curl http://localhost:8082/api/seats/MOV001
```

**Expected Response**: List of available seats (excluding reserved ones)

### Test 5: Check Payment Status

```bash
# Get payment by booking ID
curl http://localhost:8083/api/payments/booking/1
```

**Expected Response**: Payment details with transaction ID

## Step 8: Import Postman Collection

1. Open Postman
2. Click **Import**
3. Select `postman_collection.json` from the project root
4. All API endpoints will be available in the collection

## Monitoring & Debugging

### View Logs

Each service logs to console. Monitor the terminal windows for:
- Event publishing
- Event consumption
- Database operations
- Business logic execution

### Kafka Topics

If using Kafka UI (http://localhost:8090), you can view:
- `booking-created`
- `seat-reserved`
- `seat-reservation-failed`
- `payment-completed`
- `payment-failed`
- `seat-released`

### Common Issues

#### Issue 1: Port Already in Use

```bash
# Windows
netstat -ano | findstr :8081
taskkill /PID <PID> /F

# Linux/Mac
lsof -i :8081
kill -9 <PID>
```

#### Issue 2: Kafka Connection Error

**Solution**: Ensure Kafka is running on `localhost:9092`

```bash
docker ps  # Verify Kafka container is running
docker-compose restart  # Restart if needed
```

#### Issue 3: Build Failures

**Solution**: Clean and rebuild

```bash
mvn clean install -U
```

#### Issue 4: Database Not Initialized

**Solution**: Check `data.sql` is being executed. Enable SQL logging in `application.yml`:

```yaml
spring:
  jpa:
    show-sql: true
```

## Stopping Services

### Stop Spring Boot Services

Press `Ctrl+C` in each terminal window

### Stop Kafka

```bash
docker-compose down
```

## Running Tests

### Run All Tests

```bash
# Booking Service
cd booking-service
mvn test

# Seat Service
cd seat-service
mvn test

# Payment Service
cd payment-service
mvn test
```

### Run Specific Test

```bash
mvn test -Dtest=BookingServiceTest
```

## Production Considerations

### Before Deploying to Production:

1. **Replace H2 with PostgreSQL/MySQL**
2. **Use external Kafka cluster** (not embedded)
3. **Configure proper security** (OAuth2/JWT)
4. **Add API Gateway** (Spring Cloud Gateway)
5. **Implement distributed tracing** (Zipkin/Jaeger)
6. **Add monitoring** (Prometheus + Grafana)
7. **Configure proper logging** (ELK stack)
8. **Implement rate limiting**
9. **Add circuit breakers** (Resilience4j)
10. **Configure proper retry mechanisms**

## Next Steps

1. **Explore Swagger UI** for each service
2. **Run different test scenarios** using Postman
3. **Monitor Kafka topics** using Kafka UI
4. **Inspect database** using H2 Console
5. **Review application logs** for saga flow

## Support

For issues or questions:
- Review the architecture documentation in `ARCHITECTURE.md`
- Check service logs in terminal windows
- Inspect database state using H2 Console
- Monitor Kafka events using Kafka UI
