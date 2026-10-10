# RideLink - Distributed Microservices Ride-Hailing Platform

RideLink is a backend microservices solution engineered for a 4-member software development team. It provides a complete ride-hailing backend supporting user authentication, driver management, real-time ride matching, fare calculation, and payment processing.

---

## 👥 Service Ownership & Student Breakdown (30 Marks Total)

| Member | Microservice | Port | Database (Isolated) | Primary Ownership & Responsibilities |
|---|---|---|---|---|
| **Member 1 - M. M. D. C. Manthilaka** | **Account Service** | `8081` | `jdbc:h2:mem:accountdb` | User registration, JWT login/token issuance, BCrypt password hashing, RBAC roles (`PASSENGER`, `DRIVER`, `ADMIN`), account status management (`ACTIVE`, `SUSPENDED`). |
| **Member 2 - O. H. K. Dissanayake** | **Driver & Vehicle Service** | `8082` | `jdbc:h2:mem:driverdb` | Driver profile management, vehicle registration/specifications, availability tracking (`AVAILABLE`, `BUSY`, `OFFLINE`), simulated GPS tracking, interservice driver assignment & release. |
| **Member 3 - P. M. K. G. K. B. Nawarathna** | **Ride Management Service** | `8083` | `jdbc:h2:mem:ridedb` | Ride booking coordinator, state machine lifecycle management (`REQUESTED` ➔ `MATCHED` ➔ `DRIVER_ARRIVED` ➔ `IN_PROGRESS` ➔ `COMPLETED` / `CANCELLED`), synchronous interservice driver matching, and fare coordination. |
| **Member 4 - M. P. S. Sinhalage** | **Fare & Payment Service** | `8084` | `jdbc:h2:mem:faredb` | Upfront fare estimation, dynamic completion fare calculation (distance + time + surge), payment gateway simulation (`CARD`, `CASH`, `WALLET`), failed payment simulation, and official receipt generation. |

---

## 🏛️ System Architecture & Port Mapping

```
   [ Client / Postman / Swagger UI ]
                   │
      ┌────────────┼────────────┬────────────┐
      ▼            ▼            ▼            ▼
┌───────────┐┌───────────┐┌───────────┐┌───────────┐
│  Account  ││  Driver   ││   Ride    ││  Fare &   │
│  Service  ││  Service  ││  Service  ││  Payment  │
│ (Port 8081││ (Port 8082││ (Port 8083││ (Port 8084│
└─────┬─────┘└─────┬─────┘└─────┬─────┘└─────┬─────┘
      │            │            │            │
   [H2 DB]      [H2 DB]      [H2 DB]      [H2 DB]
 (accountdb)   (driverdb)   (ridedb)     (faredb)
```

Each microservice runs independently, maintains its own in-memory persistence boundary, and communicates over standardized HTTP REST contracts.

---

## 🔗 Swagger UI / OpenAPI Interfaces

Once services are running, interactive Swagger documentation is available at:
- **Account Service**: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) (OpenAPI JSON: `/v3/api-docs`)
- **Driver Service**: [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html) (OpenAPI JSON: `/v3/api-docs`)
- **Ride Service**: [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) (OpenAPI JSON: `/v3/api-docs`)
- **Fare Service**: [http://localhost:8084/swagger-ui.html](http://localhost:8084/swagger-ui.html) (OpenAPI JSON: `/v3/api-docs`)

---

## 🚀 Getting Started

### Prerequisites
- **Java Development Kit (JDK)**: Version 21 (LTS)
- **Maven**: Handled automatically via `./mvnw` / `.\mvnw.cmd` wrapper in each service directory.

### Running All Services
Run the included PowerShell helper script to launch all 4 services concurrently in separate console windows:
```powershell
.\start-all-services.ps1
```
Or start each service individually:
```powershell
# In terminal 1:
cd account-service; .\mvnw.cmd spring-boot:run

# In terminal 2:
cd driver-service; .\mvnw.cmd spring-boot:run

# In terminal 3:
cd fare-service; .\mvnw.cmd spring-boot:run

# In terminal 4:
cd ride-service; .\mvnw.cmd spring-boot:run
```

---

## 🧪 Automated Testing & CI Pipeline

### Running Unit & Integration Tests Locally
Run the test suite across all 4 services:
```powershell
.\test-all-services.ps1
```
Or per service:
```powershell
cd account-service; .\mvnw.cmd test
cd driver-service; .\mvnw.cmd test
cd ride-service; .\mvnw.cmd test
cd fare-service; .\mvnw.cmd test
```

### Continuous Integration (GitHub Actions)
The repository includes `.github/workflows/ci.yml` that triggers on `push` and `pull_request` against `main` and `develop`. It builds all 4 services matrix-parallel on Ubuntu runners with JDK 21 and validates that all unit tests pass before merge.

---

## 📮 Postman End-to-End Test Suite

Import the two included Postman files into Postman:
1. **Collection**: `Postman/RideLink_E2E.postman_collection.json`
2. **Environment**: `Postman/RideLink_Environment.postman_environment.json`

### Test Suite Structure:
- **1. Happy Path - Full Ride Lifecycle**:
  - `01 - Register Passenger`: Registers passenger, auto-stores `passengerToken` & `passengerId`.
  - `02 - Login Passenger`: Validates JWT login.
  - `03 - Register Driver Account`: Creates driver account.
  - `04 - Onboard Driver & Vehicle Profile`: Registers vehicle, sets status to `AVAILABLE`.
  - `05 - Check Available Drivers`: Searches available drivers in Colombo.
  - `06 - Request Fare Estimate`: Calls Fare Service (`/api/fares/estimate`).
  - `07 - Book Ride`: Ride Service matches and assigns driver atomically, status becomes `MATCHED`.
  - `08 - Driver Arrived`: State transition to `DRIVER_ARRIVED`.
  - `09 - Start Ride`: State transition to `IN_PROGRESS` (records timestamp).
  - `10 - Complete Ride`: State transition to `COMPLETED` (calculates final fare, releases driver).
  - `11 - Verify Driver Released`: Driver status verified as `AVAILABLE`.
  - `12 - Pay for Completed Ride`: Settles fare with simulated card, generates `receiptNumber`.
  - `13 - Retrieve Official Receipt`: Verifies receipt details against ride and payment.
- **2. Negative Scenario 1 - No Available Drivers**:
  - Requesting a ride in an unserved city (`Kandy`) returns `404 Not Found` with `"Driver Not Available"`.
- **3. Negative Scenario 2 - Invalid State Transition**:
  - Attempting to cancel an already `COMPLETED` ride returns `400 Bad Request` with `"Invalid State Transition"`.
- **4. Negative Scenario 3 - Simulated Payment Failure**:
  - Processing card payment with card ending in `0000` simulates gateway decline, returning `402 Payment Required` with `"Payment Failed"`.
- **5. Negative Scenario 4 - Authentication Failure**:
  - Attempting login with incorrect password returns `401 Unauthorized`.
