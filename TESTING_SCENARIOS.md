# Testing Scenarios - Movie Booking System

## Overview

This document outlines comprehensive testing scenarios for the Movie Booking System, covering:
- Successful booking flows
- Failure scenarios
- Compensation transactions
- Concurrent booking requests
- Edge cases
- Integration tests

## Test Scenarios

### 1. Successful Booking Flow (Happy Path)

**Objective**: Verify complete booking flow with successful payment

**Test Steps**:

1. **Check available seats**
   ```bash
   curl http://localhost:8082/api/seats/MOV001
   ```
   **Expected**: List of available seats

2. **Create booking**
   ```bash
   curl -X POST http://localhost:8081/api/bookings \
     -H "Content-Type: application/json" \
     -d '{
       "movieId": "MOV001",
       "seatNumbers": ["A1", "A2"],
       "amount": 25.00
     }'
   ```
   **Expected**: Booking created with status `PENDING`

3. **Wait for saga completion** (2-3 seconds)

4. **Verify booking status**
   ```bash
   curl http://localhost:8081/api/bookings/1
   ```
   **Expected**: Status changed to `CONFIRMED`

5. **Verify seats are reserved**
   ```bash
   curl http://localhost:8082/api/seats/MOV001/all
   ```
   **Expected**: Seats A1 and A2 have status `RESERVED` with booking ID

6. **Verify payment record**
   ```bash
   curl http://localhost:8083/api/payments/booking/1
   ```
   **Expected**: Payment with status `SUCCESS` and transaction ID

**Success Criteria**:
- ✅ Booking status: `CONFIRMED`
- ✅ Seats status: `RESERVED`
- ✅ Payment status: `SUCCESS`
- ✅ Transaction ID generated

---

### 2. Payment Failure Scenario

**Objective**: Verify compensation when payment fails

**Test Steps**:

1. **Create booking with amount > threshold (1000.00)**
   ```bash
   curl -X POST http://localhost:8081/api/bookings \
     -H "Content-Type: application/json" \
     -d '{
       "movieId": "MOV001",
       "seatNumbers": ["A3", "A4"],
       "amount": 1500.00
     }'
   ```
   **Expected**: Booking created with status `PENDING`

2. **Wait for saga completion** (2-3 seconds)

3. **Verify booking failed**
   ```bash
   curl http://localhost:8081/api/bookings/2
   ```
   **Expected**: Status changed to `FAILED`

4. **Verify seats are released**
   ```bash
   curl http://localhost:8082/api/seats/MOV001
   ```
   **Expected**: Seats A3 and A4 have status `AVAILABLE`

5. **Verify payment record**
   ```bash
   curl http://localhost:8083/api/payments/booking/2
   ```
   **Expected**: Payment with status `FAILED`

**Success Criteria**:
- ✅ Booking status: `FAILED`
- ✅ Seats released: `AVAILABLE`
- ✅ Payment status: `FAILED`
- ✅ Compensation executed successfully

---

### 3. Seat Already Reserved

**Objective**: Verify booking fails when seats are unavailable

**Test Steps**:

1. **Book seats A5, A6 successfully**
   ```bash
   curl -X POST http://localhost:8081/api/bookings \
     -H "Content-Type: application/json" \
     -d '{
       "movieId": "MOV001",
       "seatNumbers": ["A5", "A6"],
       "amount": 25.00
     }'
   ```

2. **Wait for confirmation** (2-3 seconds)

3. **Try to book same seats again**
   ```bash
   curl -X POST http://localhost:8081/api/bookings \
     -H "Content-Type: application/json" \
     -d '{
       "movieId": "MOV001",
       "seatNumbers": ["A5", "A6"],
       "amount": 25.00
     }'
   ```

4. **Verify second booking failed**
   ```bash
   curl http://localhost:8081/api/bookings/4
   ```
   **Expected**: Status `FAILED`

**Success Criteria**:
- ✅ First booking: `CONFIRMED`
- ✅ Second booking: `FAILED`
- ✅ No payment processed for failed booking
- ✅ Seats remain reserved for first booking

---

### 4. Concurrent Booking Requests (Race Condition)

**Objective**: Verify system handles concurrent bookings correctly

**Test Steps**:

1. **Create two concurrent requests for same seats**
   
   Open two terminal windows and execute simultaneously:
   
   **Terminal 1**:
   ```bash
   curl -X POST http://localhost:8081/api/bookings \
     -H "Content-Type: application/json" \
     -d '{
       "movieId": "MOV001",
       "seatNumbers": ["A7", "A8"],
       "amount": 25.00
     }'
   ```
   
   **Terminal 2** (execute immediately):
   ```bash
   curl -X POST http://localhost:8081/api/bookings \
     -H "Content-Type: application/json" \
     -d '{
       "movieId": "MOV001",
       "seatNumbers": ["A7", "A8"],
       "amount": 25.00
     }'
   ```

2. **Check both booking statuses**

**Success Criteria**:
- ✅ Only ONE booking should be `CONFIRMED`
- ✅ Other booking should be `FAILED`
- ✅ Seats reserved only once
- ✅ Pessimistic locking prevented double booking

---

### 5. Invalid Input Validation

**Objective**: Verify input validation works correctly

**Test 5.1: Empty Movie ID**
```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "",
    "seatNumbers": ["A1"],
    "amount": 25.00
  }'
```
**Expected**: `400 Bad Request` with validation error

**Test 5.2: Empty Seat Numbers**
```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": [],
    "amount": 25.00
  }'
```
**Expected**: `400 Bad Request` with validation error

**Test 5.3: Negative Amount**
```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1"],
    "amount": -10.00
  }'
```
**Expected**: `400 Bad Request` with validation error

**Test 5.4: Too Many Seats (> 10)**
```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A1","A2","A3","A4","A5","A6","A7","A8","A9","A10","B1"],
    "amount": 100.00
  }'
```
**Expected**: `400 Bad Request` with validation error

---

### 6. Idempotent Event Processing

**Objective**: Verify duplicate events don't cause side effects

**Note**: This requires manually publishing duplicate events to Kafka or using integration tests.

**Test Steps**:

1. Create a booking (ID: 1)
2. Manually publish duplicate `PaymentCompletedEvent` for booking ID 1
3. Verify booking status remains `CONFIRMED` (not updated again)
4. Verify no duplicate payment records created

**Success Criteria**:
- ✅ Duplicate events ignored
- ✅ Status not changed from final state
- ✅ No duplicate database records

---

### 7. Booking for Non-Existent Seat

**Objective**: Verify system handles invalid seat numbers

**Test Steps**:

```bash
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["Z99"],
    "amount": 25.00
  }'
```

**Expected Behavior**:
1. Booking created with status `PENDING`
2. Seat service cannot find seat Z99
3. Seat reservation fails
4. Booking status changes to `FAILED`

---

### 8. Multiple Movies Booking

**Objective**: Verify bookings work for different movies

**Test Steps**:

```bash
# Movie MOV001
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV001",
    "seatNumbers": ["A9"],
    "amount": 15.00
  }'

# Movie MOV002
curl -X POST http://localhost:8081/api/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "movieId": "MOV002",
    "seatNumbers": ["C1"],
    "amount": 20.00
  }'
```

**Success Criteria**:
- ✅ Both bookings succeed
- ✅ Seats isolated per movie
- ✅ Independent reservations

---

### 9. Get All Bookings

**Objective**: Verify listing all bookings

```bash
curl http://localhost:8081/api/bookings
```

**Expected**: Array of all bookings with different statuses

---

### 10. Health Checks & Actuator Endpoints

**Objective**: Verify monitoring endpoints

```bash
# Health check
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health

# Metrics
curl http://localhost:8081/actuator/metrics
curl http://localhost:8082/actuator/metrics
curl http://localhost:8083/actuator/metrics

# Info
curl http://localhost:8081/actuator/info
```

**Expected**: Proper JSON responses with service status

---

## Integration Test Scenarios

### Test 1: Complete Saga Flow with Kafka

**Objective**: End-to-end integration test

**Steps**:
1. Start all services + Kafka
2. Create booking
3. Monitor Kafka topics for events
4. Verify event sequence:
   - `booking-created`
   - `seat-reserved`
   - `payment-completed`
5. Verify final state in all databases

### Test 2: Compensation Flow Integration

**Objective**: Test complete compensation

**Steps**:
1. Create booking with high amount
2. Monitor Kafka topics
3. Verify event sequence:
   - `booking-created`
   - `seat-reserved`
   - `payment-failed`
   - `seat-released`
4. Verify compensated state

---

## Performance Testing

### Load Test: 100 Concurrent Bookings

**Tools**: Apache JMeter or k6

**Test Configuration**:
- 100 concurrent users
- Each creates 1 booking
- Monitor response times
- Check for failures

**Success Criteria**:
- ✅ All valid bookings processed
- ✅ No duplicate reservations
- ✅ Average response time < 2 seconds
- ✅ No database deadlocks

---

## Database Verification Queries

### Booking Service Database

```sql
-- Check all bookings
SELECT * FROM bookings;

-- Count by status
SELECT status, COUNT(*) FROM bookings GROUP BY status;

-- Recent bookings
SELECT * FROM bookings ORDER BY created_at DESC LIMIT 10;
```

### Seat Service Database

```sql
-- Check all seats
SELECT * FROM seats;

-- Available seats for MOV001
SELECT * FROM seats WHERE movie_id = 'MOV001' AND status = 'AVAILABLE';

-- Reserved seats
SELECT * FROM seats WHERE status = 'RESERVED';
```

### Payment Service Database

```sql
-- Check all payments
SELECT * FROM payments;

-- Successful payments
SELECT * FROM payments WHERE status = 'SUCCESS';

-- Failed payments
SELECT * FROM payments WHERE status = 'FAILED';
```

---

## Test Checklist

### Functional Tests
- [ ] Successful booking flow
- [ ] Payment failure compensation
- [ ] Seat already reserved
- [ ] Invalid input validation
- [ ] Non-existent seat handling
- [ ] Multiple movies support
- [ ] Get all bookings
- [ ] Get booking by ID
- [ ] Get payment by booking ID
- [ ] Health checks

### Non-Functional Tests
- [ ] Concurrent booking handling
- [ ] Idempotent event processing
- [ ] Duplicate event handling
- [ ] Performance under load
- [ ] Database transaction integrity
- [ ] Saga timeout handling (if implemented)

### Integration Tests
- [ ] Kafka event flow
- [ ] Complete saga execution
- [ ] Compensation flow
- [ ] All services communication
- [ ] Database consistency

---

## Troubleshooting Failed Tests

### Issue: Booking stuck in PENDING

**Possible Causes**:
- Kafka not running
- Event consumer not processing
- Service not started

**Solution**:
1. Check Kafka is running: `docker ps`
2. Check service logs for errors
3. Verify all services are running

### Issue: Seats not reserved

**Possible Causes**:
- Seat doesn't exist in database
- Seat already reserved
- Event not consumed

**Solution**:
1. Check H2 console for seat data
2. Verify event published to `booking-created` topic
3. Check seat-service logs

### Issue: Payment always fails

**Possible Causes**:
- Amount exceeds threshold (1000.00)
- Configuration issue

**Solution**:
1. Use amount < 1000.00
2. Check `payment.failure-threshold` in `application.yml`

---

## Test Report Template

```
Test Scenario: [Name]
Date: [Date]
Tester: [Name]

Test Steps:
1. [Step 1]
2. [Step 2]
...

Expected Result:
[Description]

Actual Result:
[Description]

Status: [PASS/FAIL]

Evidence:
[Screenshots/Logs]

Notes:
[Additional information]
```
