# RideLink - Student Service Ownership & Evaluation Matrix

**Course**: IT3130 - Application Development  
**Total Marks**: 30 (15 Marks Group Component + 15 Marks Individual Component)

---

## 1. Group Member Ownership Matrix

| Member No. | Assigned Microservice | Core Domain & Responsibilities | Key Java Classes Implemented | Feature Branch Name |
|---|---|---|---|---|
| **Member 1** | **Account Service** | Registration, JWT login, RBAC security (`PASSENGER`, `DRIVER`, `ADMIN`), account status management, password hashing. | `UserAccount`, `AccountService`, `AuthController`, `UserController`, `JwtTokenProvider`, `SecurityConfig`, `AccountServiceTest` | `feature/account-service` |
| **Member 2** | **Driver & Vehicle Service** | Driver profile onboarding, vehicle specs, availability management (`AVAILABLE`, `BUSY`, `OFFLINE`), GPS location tracking, interservice driver assign/release. | `DriverProfile`, `Vehicle`, `DriverService`, `DriverController`, `DriverProfileRepository`, `DriverServiceTest` | `feature/driver-service` |
| **Member 3** | **Ride Management Service** | Ride booking coordinator, state machine transitions, synchronous interservice driver matching, lifecycle tracking, cancellation rules. | `Ride`, `RideService`, `RideController`, `DriverServiceClient`, `FareServiceClient`, `RideServiceTest` | `feature/ride-service` |
| **Member 4** | **Fare & Payment Service** | Upfront fare estimation, dynamic completion fare calculation, payment processing (`CARD`, `CASH`, `WALLET`), failed card simulation, receipt issuance. | `FareEstimate`, `Payment`, `Receipt`, `FareCalculationService`, `PaymentService`, `FareController`, `PaymentController`, `PaymentServiceTest` | `feature/fare-service` |

---

## 2. Evaluation Breakdown (30 Marks Total)

### A. Group Component (15 Marks)
1. **Architecture & Service Boundaries (4 Marks)**:
   - Exactly 4 autonomous microservices.
   - Complete persistence boundary isolation (no direct cross-service database access).
   - Independent H2 database schemas.
2. **Interservice Communication (4 Marks)**:
   - At least 2 meaningful interservice interactions implemented.
   - Clear justification and documentation of Synchronous REST vs Asynchronous queues.
3. **End-to-End Testing & Negative Scenarios (4 Marks)**:
   - Postman Collection testing the full end-to-end ride lifecycle.
   - At least 2 explicit negative test scenarios (RideLink includes 4 negative scenarios).
4. **CI Pipeline & Version Control (3 Marks)**:
   - GitHub Actions CI workflow building and testing all 4 services automatically.
   - Feature branching, clean git history, and branch protection strategies.

### B. Individual Component (15 Marks per Member)
1. **Microservice Domain Implementation (6 Marks)**:
   - Correct business logic implementation for the assigned service.
   - Entity modeling, repositories, service layer, and REST controllers.
2. **Security & Input Validation (3 Marks)**:
   - Input validation annotations (`@Valid`, `@NotNull`, `@NotBlank`, etc.).
   - Secure secrets handling using environment variables.
   - Role-Based Access Control enforcement.
3. **Unit & Integration Testing (3 Marks)**:
   - Unit tests covering happy path and domain-specific negative edge cases.
   - Mocking of dependencies and external services using Mockito.
4. **API Contract & OpenAPI Documentation (3 Marks)**:
   - Comprehensive Swagger UI / OpenAPI annotations on endpoints.
   - Standardized error response structure.

---

## 3. Git Branching & Collaboration Workflow

### Branch Strategy:
- `main`: Production-ready, fully integrated code. Protected branch.
- `develop`: Integration branch where feature PRs are merged after CI checks pass.
- `feature/account-service`: Member 1 feature branch.
- `feature/driver-service`: Member 2 feature branch.
- `feature/ride-service`: Member 3 feature branch.
- `feature/fare-service`: Member 4 feature branch.

### Code Review & PR Process:
1. Each member works within their isolated service on their designated feature branch.
2. Pull requests require at least one peer approval before merging into `develop`.
3. Automated GitHub Actions CI must pass 100% of unit tests before PR merge is permitted.
