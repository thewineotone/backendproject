Markdown
# Hotel Management Enterprise Application (miobackend)

A high-performance, robust backend engine designed for a modern hospitality platform. Built using **Spring Boot 3.4.0**, **Hibernate 6**, and **PostgreSQL 18.4**, this enterprise application showcases strict adherence to software engineering patterns, Role-Based Access Control (RBAC), complex relational data mapping, and predictable RESTful API specifications.

---

## 🏛️ Project Architecture & Directory Structure

The project strictly follows the Layered Architecture Pattern (Controller-Service-Repository), ensuring high separation of concerns and maintainability.

```text
miobackend/
├── .gitignore
├── .project
├── env.properties                 # Externalized Environment Properties
├── pom.xml                        # Maven Dependencies & Lifecycle Configuration
├── postmancollection.json         # Complete Postman Integration Tests
├── README.md                      # Technical Documentation
├── src/
│   └── main/
│       ├── java/
│       │   └── com/example/miobackend/
│       │       ├── MiobackendApplication.java   # Spring Boot Application Entrypoint
│       │       ├── config/
│       │       │   └── AppConfig.java
│       │       ├── controller/                  # REST Controllers & DTO Mappings
│       │       │   ├── AuthController.java
│       │       │   ├── BookingController.java
│       │       │   ├── ExternalApiController.java
│       │       │   ├── LoginRequest.java
│       │       │   ├── RegisterRequest.java
│       │       │   ├── RoomController.java
│       │       │   ├── StatsController.java
│       │       │   └── UserController.java
│       │       ├── dto/                         # Data Transfer Objects Layer
│       │       ├── entity/                      # Relational Domain Models (JPA)
│       │       │   ├── Booking.java
│       │       │   ├── BookingStatus.java
│       │       │   ├── Guest.java
│       │       │   ├── HousekeepingTask.java
│       │       │   ├── Invoice.java
│       │       │   ├── Person.java
│       │       │   ├── Role.java
│       │       │   ├── Room.java
│       │       │   └── User.java
│       │       ├── exception/                   # Global Exceptional Handlers
│       │       ├── repository/                  # Spring Data JPA Repositories Layer
│       │       │   ├── BookingRepository.java
│       │       │   ├── RoleRepository.java
│       │       │   ├── RoomRepository.java
│       │       │   └── UserRepository.java
│       │       ├── security/                    # Authentication & Authorization Context
│       │       │   ├── CustomUserDetailsService.java
│       │       │   ├── JwtAuthenticationFilter.java
│       │       │   ├── JwtUtils.java
│       │       │   └── SecurityConfig.java
│       │       └── service/                     # Core Business Logic Layer
│       │           ├── BookingService.java
│       │           ├── ExternalApiService.java
│       │           ├── RoomService.java
│       │           ├── StatsService.java
│       │           ├── UserService.java
│       │           └── impl/                    # Concrete Service Implementations
│       │               ├── BookingServiceImpl.java
│       │               ├── ExternalApiServiceImpl.java
│       │               ├── RoomServiceImpl.java
│       │               ├── StatsServiceImpl.java
│       │               └── UserServiceImpl.java
│       └── resources/
│           └── application.properties           # Application Configurations (HikariCP, JPA)
└── target/                                      # Compiled Output Artifacts
📑 Mandated Hand-Over Requirements Compliance
1. Domain Model Hierarchy & Relational Completeness
The relational mapping database comprises 8 interconnected tables fulfilling systemic domain interactions.

Inheritance Strategy: Implements the InheritanceType.JOINED strategy mapped between Person (Base class) and User (Subclass). This structure encapsulates common personal details inside the base table while isolating access credentials and contractual attributes within the specialized relational hierarchy.

Domain Tables Schema Mapping: User, Person, Guest, Role, Booking, BookingStatus, Invoice, and HousekeepingTask.

2. Comprehensive User Management System
Fulfills all domain-specific auditing and user identity constraints:

Core Credentials: Implements secure email indexing (@Column(unique = true)) and cryptographic password management.

Profile Mutability: Includes an upload subsystem allowing runtime updates to the profileImage string location mapped inside UserServiceImpl.

Personal & Contractual Details: Embeds inherited common details (firstName, lastName) alongside enterprise constraints such as employeeId and hireDate.

3. JWT Authentication & Role-Based Access Control (RBAC)
State-aware request routing is filtered by JwtAuthenticationFilter and locked down inside SecurityConfig via three distinct systemic authorities: ROLE_GUEST, ROLE_RECEPTIONIST, and ROLE_ADMIN.

Public Endpoints: /api/auth/ and /actuator/ bypass authorization filters entirely.

Granular Rule Access Layering:

Guest Profile Operations: /api/users/profile-image requires valid authentication token.

External Interface Integration: /api/external/ demands token matching ROLE_GUEST, ROLE_RECEPTIONIST, or ROLE_ADMIN.

Analytics Tracking Layer: /api/stats/ requires executive/operational clearance (ROLE_RECEPTIONIST, ROLE_ADMIN).

RBAC Room Inventory Resource Protections:

GET /api/rooms/ ➔ Accessible by all roles (GUEST, RECEPTIONIST, ADMIN).

POST / PUT /api/rooms/ ➔ Limited to internal staff (RECEPTIONIST, ADMIN).

DELETE /api/rooms/ ➔ Restrained strictly to platform administrators (ADMIN).

4. Advanced Persistence, Queries & Aggregations
Data manipulation logic uses Spring Data JPA query abstractions combined with declarative repository mechanisms (BookingRepository, UserRepository, RoomRepository).

Complex Data Criteria: Supports runtime multi-conditional expressions, sorting routines, and granular filters.

Business Analytics Tracking: StatsServiceImpl uses custom database extraction layers and aggregations to monitor room occupancy matrices, scheduling anomalies, and billing calculations mapped directly to realistic operations.

🛠️ Data Integrity & Cryptographic Implementations
Cryptographic Inversion & Bean IoC Lifecycle
To maintain absolute loose-coupling across the service architecture, BCryptPasswordEncoder is declared globally as a managed context instance inside SecurityConfig. This approach avoids manual instantiation inside services, ensuring automated lifecycle injection across controllers and implementations via clean constructor injection mechanics.

Relational Temporal Constraints Handling
The user domain model registers the contractual date field (hireDate) as a robust temporal instance (java.time.LocalDateTime). To satisfy the explicit database structural constraint (NOT NULL), UserServiceImpl injects a current monotonic system clock timestamp (LocalDateTime.now()) right into the pipeline during user entity instantiation before hitting the database mapping engine.

🚀 Environment Initialization & Bootstrapping
1. Database Connectivity Parameters
Create or update your env.properties file in the root package directory to inject localized infrastructure variables:

Properties
PG_DATABASE_URL=jdbc:postgresql://localhost:5432/hotel_db
PG_USERNAME=postgres
PG_PASSWORD=YourSecurePassword123!
2. Maven Lifecycle Pipeline
Execute a complete directory cache flush and module recompilation to clear conflicting binary artifacts:

Bash
mvn clean compile
Bootstrap the Tomcat server instance on port 8081:

Bash
mvn spring-boot:run
🧪 Postman Integration & Request Validation Suite
The complete automated validation suite is embedded locally inside postmancollection.json.

1. User Registration Contract (POST)
Endpoint: http://localhost:8081/api/auth/register

Content-Type: application/json

Payload:

JSON
{
  "email": "reception@hotel.com",
  "password": "PasswordHotel2026!",
  "firstName": "Mario",
  "lastName": "Rossi",
  "role": "ROLE_RECEPTIONIST"
}
System Response: 200 OK (with the persistent entity schema containing mapped constraints like employeeId and automatic hireDate).

2. Authentication and Identity Assertion Contract (POST)
Endpoint: http://localhost:8081/api/auth/login

Content-Type: application/json

Payload:

JSON
{
  "email": "reception@hotel.com",
  "password": "PasswordHotel2026!"
}
System Response: 200 OK presenting a signed cryptographic Bearer JWT Token containing specific user role metadata required to sign future REST API transactions.