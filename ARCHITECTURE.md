# RideLink - Microservices Architecture & Design Specification

## 1. Executive Overview

RideLink is a distributed backend ride-hailing solution constructed according to microservice architectural best practices. The system strictly separates concerns into four autonomous bounded contexts:
1. **Account Service** (Identity & Access Management)
2. **Driver & Vehicle Service** (Driver Telemetry & Fleet Registry)
3. **Ride Management Service** (Ride Booking & State Lifecycle Orchestrator)
4. **Fare & Payment Service** (Financial Billing & Transaction Settlement)

---

## 2. Interservice Communication & Architectural Trade-offs

The assignment requires at least two meaningful interservice communications, with justification for selecting synchronous (REST) or asynchronous (event-driven / message queue) communication.

### Interaction Breakdown:

```
[ Passenger ]
      │
      ▼ (POST /api/rides)
┌────────────────────────────────────────────────────────┐
│               Ride Management Service                  │
└───────┬────────────────────────────────────────┬───────┘
        │                                        │
        │ 1. Synchronous REST                    │ 2. Synchronous REST
        │ (POST /api/fares/estimate)             │ (GET /api/drivers/available)
        ▼                                        │ (POST /api/drivers/{id}/assign)
┌─────────────────────────┐                      ▼
│  Fare & Payment Service │            ┌─────────────────────────┐
└─────────────────────────┘            │ Driver & Vehicle Service│
        ▲                              └─────────────────────────┘
        │                                        ▲
        │ 3. Synchronous REST                    │ 4. Synchronous REST
        │ (POST /api/fares/calculate)            │ (POST /api/drivers/{id}/release)
        └────────────────────────────────────────┘
                    Upon Ride Completion
```

### Justification & Trade-off Analysis:

#### 1. Ride Creation ➔ Driver Assignment (`POST /api/drivers/{id}/assign`)
- **Protocol Selected**: **Synchronous REST**
- **Justification**:
  - Ride booking requires **immediate consistency** and real-time confirmation for the passenger.
  - When a passenger clicks "Book Ride", they expect immediate feedback indicating whether a driver is assigned or if no drivers are currently available in their vicinity.
  - Asynchronous event queues (such as RabbitMQ or Kafka) introduce eventual consistency and complex compensation transactions (Sagas) that would leave the ride booking in an indeterminate pending state, necessitating long polling or WebSockets on the frontend.
  - Atomic driver assignment prevents race conditions (two passengers booking the same driver concurrently) via atomic status transition (`AVAILABLE` ➔ `BUSY`).

#### 2. Ride Completion ➔ Fare Finalization (`POST /api/fares/calculate`)
- **Protocol Selected**: **Synchronous REST**
- **Justification**:
  - The driver and passenger require an immediate final billing statement when the driver toggles the status to `COMPLETED`.
  - Calling the Fare Service synchronously allows the calculated total fare to be persisted immediately into the `Ride` record before the client response is returned.

#### 3. Ride Completion/Cancellation ➔ Driver Release (`POST /api/drivers/{id}/release`)
- **Protocol Selected**: **Synchronous REST**
- **Justification**:
  - Immediately restores driver availability status to `AVAILABLE` in the Driver Service, making the driver instantly visible to other passengers searching for nearby rides.

#### Future Evolution to Asynchronous Messaging:
For high-throughput production environments with millions of rides, non-critical side effects (such as emitting promotional push notifications, sending email receipts, and generating driver analytics) are ideal candidates for an asynchronous publish-subscribe model (e.g., Apache Kafka / RabbitMQ) using an `OrderCompletedEvent` or `RideCompletedEvent`.

---

## 3. Data Ownership & Isolation Boundary

Each microservice completely owns its persistence boundary:
- **No Shared Databases**: Cross-service database queries (`JOIN`s across service tables) and direct cross-service table updates are strictly forbidden.
- **Independent In-Memory Engines**:
  - Account Service: `jdbc:h2:mem:accountdb`
  - Driver Service: `jdbc:h2:mem:driverdb`
  - Ride Service: `jdbc:h2:mem:ridedb`
  - Fare Service: `jdbc:h2:mem:faredb`
- **Stable Identifiers for References**:
  - `passengerId`: Long identifier representing the user ID from Account Service.
  - `driverId`: Long identifier representing the registered driver in Driver Service.
  - `rideId`: Long identifier uniquely identifying the ride lifecycle instance.
  - `transactionId` & `receiptNumber`: Universally Unique Identifiers (UUID) for auditing and billing.

---

## 4. Ride Lifecycle State Machine

The Ride Management Service strictly enforces valid state transitions according to finite state machine (FSM) semantics:

```
[REQUESTED] ──(Driver Matched)──> [MATCHED] ──(Driver Arrived)──> [DRIVER_ARRIVED]
     │                                │                                    │
     │                                │                                    ▼
     │                                │                            [IN_PROGRESS]
     │                                │                                    │
     ▼                                ▼                                    ▼
[CANCELLED] <────────────────── [CANCELLED]                           [COMPLETED]
```

### Transition Validation Rules:
1. `REQUESTED` ➔ `MATCHED` or `CANCELLED`
2. `MATCHED` ➔ `DRIVER_ARRIVED` or `CANCELLED`
3. `DRIVER_ARRIVED` ➔ `IN_PROGRESS` or `CANCELLED`
4. `IN_PROGRESS` ➔ `COMPLETED`
5. `COMPLETED` ➔ Terminal (no further transitions permitted)
6. `CANCELLED` ➔ Terminal (no further transitions permitted)

Any attempt to execute an invalid transition (e.g., cancelling an already completed ride, or completing an unstarted ride) immediately throws `InvalidStateTransitionException` and returns HTTP `400 Bad Request`.

---

## 5. Security & Role-Based Access Control (RBAC)

1. **Authentication Mechanism**:
   - RFC 7519 HMAC-SHA256 JSON Web Tokens (JWT).
   - Secret key configured via environment variable `JWT_SECRET` with secure production default.
2. **Password Protection**:
   - Industry-standard `BCryptPasswordEncoder` with salt.
3. **Role-Based Authorization**:
   - `PASSENGER`: Access to ride requests, fare estimations, personal ride history, and payment processing.
   - `DRIVER`: Access to driver profile management, vehicle registration, availability toggling, and ride status progression.
   - `ADMIN`: Global inspection, user listing, account suspension (`PUT /api/users/{id}/status`).
4. **Standard Error Schema**:
   All services return consistent, predictable error responses:
   ```json
   {
     "timestamp": "2026-10-06T04:30:00.000",
     "status": 404,
     "error": "Driver Not Available",
     "message": "No available drivers found in service city: Kandy",
     "path": "/api/rides"
   }
   ```
