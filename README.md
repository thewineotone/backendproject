Markdown
# Enterprise Hotel Operations & Core Management Backend

A high-performance, secure, and production-ready RESTful API built with Spring Boot 3.4.0, Java 17+, and PostgreSQL. This system implements a granular role-enforced security perimeter, highly optimized data persistence boundaries, and resilient third-party microservice integrations tailored to hospitality workflows.

---

## 🏗️ Architectural Pattern & Directory Layout

The application strictly implements the layered architecture pattern (Controller-Service-Repository) to enforce a decoupled **Separation of Concerns (SoC)**. Core business domains are strictly isolated from stateless security filters and external network infrastructure utilities.

src/main/java/com/example/miobackend/
│
├── controller/                   # REST API Layer (HTTP Request/Response Handling)
│   ├── AuthController.java       # User Registration & Authentication Operations
│   ├── RoomController.java       # Room Catalog Management & Custom Query Gateways
│   ├── ExternalApiController.java# Third-Party Microservice Integration Routing
│   └── UserController.java       # User Asset & Metadata Operations
│
├── service/                      # Business Logic Layer (Decoupled Subsystems)
│   ├── RoomService.java          # Service Layer Core Contract Interface
│   ├── ExternalApiService.java   # External Web Token & Protocol Logic
│   └── impl/
│       └── RoomServiceImpl.java  # Concrete Service Implementation
│
├── repository/                   # Data Access Layer (JPA & Relational Mappings)
│   └── RoomRepository.java       # High-Performance JPQL & Native SQL Boundaries
│
└── security/                     # Security Perimeter Layer (JWT & Cryptography)
├── SecurityConfig.java       # Filter Chain Pipeline & RBAC Declarative Matrix
├── JwtAuthenticationFilter.java# Stateless Token Interception & Thread Verification
└── JwtUtil.java              # Cryptographic Key Hashing & Payload Operations


---

## 📋 Comprehensive Feature Map & Request Lifecycle Mechanics

Below is the exhaustive mapping of the project requirements specified in the delivery guidelines and their structural implementation details.

### 1. Complete User Management & Profile Assets
* **Requirement:** Storage of comprehensive personal details, registration metadata, and an image asset subsystem allowing post-registration binary updates.
* **Implementation & Architecture:** * User accounts store domain-specific personal details including full name, verified unique email strings, and internal auditing markers such as corporate enrollment tracking (`hire_date`).
    * **Target File:** `UserController.java`
    * **Lifecycle Process:** Multi-part binary image streams are processed via the `/api/users/profile-image` endpoint. The controller isolates the data stream, validates file configurations, and commits the profile image asset directly to the localized filesystem storage, updating the corresponding user entity record.

### 2. JWT Authentication & Role-Based Access Control (RBAC)
* **Requirement:** Stateless authentication and security filtering enforcing at least three distinct roles with dedicated permission rules.
* **Request Lifecycle Process:**
[Inbound HTTP Request] ──► [JwtAuthenticationFilter] ──► [SecurityContext (ThreadLocal)] ──► [SecurityConfig Rules] ──► [Target Controller]

1. **Extraction:** Every protected incoming HTTP request is intercepted by `JwtAuthenticationFilter.java` (extending `OncePerRequestFilter`). It extracts the cryptographic string appended to the `Authorization: Bearer ` header.
2. **Cryptographic Validation:** The filter delegates processing to `JwtUtil.java`. Utilizing a localized symmetric key (`jwt.secret`), the **HMAC-SHA256** signature verification engine checks the validity of the claims. Altered or expired tokens instantly trigger an unhandled security block, terminating the request with an HTTP `401 Unauthorized` status.
3. **Hydration:** Upon successful token parsing, the unique user identifier (`Subject`) and granted roles (`Authorities`) are extracted from the payload. An `UsernamePasswordAuthenticationToken` is instantiated and injected into the `SecurityContextHolder` within an isolated `ThreadLocal` storage space allocated per unique request.
4. **RBAC Evaluation:** The request hits `SecurityConfig.java`. Spring Security evaluates the runtime thread's credentials against the defined endpoint permissions using an explicit three-tier hierarchy:
    * **`ROLE_GUEST`:** Authorized exclusively for non-destructive catalog read operations (`GET /api/rooms/**`).
    * **`ROLE_RECEPTIONIST`:** Authorized for search indexing, conditional lookups, and access to internal data summary analytics.
    * **`ROLE_ADMIN`:** Root authority. Granted absolute operational control over destructive data modifications (`POST`, `PUT`, `DELETE`). Boundary violations automatically cancel downstream routing, issuing an HTTP `403 Forbidden` code.

### 3. High-Performance Relational Queries & Analytics
* **Requirement:** Optimized database lookups supporting practical hospitality use cases, covering dynamic filtering, sorting, and dataset aggregations using JPQL or Native SQL.
* **Implementation & Optimization Processes:**
    * **Multi-Condition Search (JPQL):** Handled via `RoomRepository.java` inside the method `findByRoomTypeAndMaxPrice()`. At runtime, Hibernate parses the dynamic query parameters passed via `@RequestParam`. It compiles a secure parameterized *PreparedStatement* (natively preventing SQL Injection attacks) and offloads sorting criteria directly to the PostgreSQL engine using the `ORDER BY r.maxPrice ASC` construct. This approach minimizes JVM Heap memory allocation by leveraging database B-Tree index structures.
    * **Operational Dashboard Telemetry (Native SQL):** Implemented via the `/api/stats/rooms-summary` endpoint. To completely bypass the computational overhead of Object-Relational Mapping (ORM) and entity instantiation, the repository executes a raw Native SQL query:
      ```sql
      SELECT COUNT(*) as total_rooms, COALESCE(AVG(price), 0) as average_price FROM rooms;
      ```
      The data is written directly into lightweight projection maps (`Map<String, Object>`), fetching heavy database metrics in $O(1)$ space complexity relative to Hibernate's memory context.

### 4. Robust REST Endpoints & Unified Error Handling
* **Requirement:** Consistent pattern enforcement for handling request models, data validation, and capturing both expected and unexpected runtime anomalies.
* **Implementation:** The controller layout relies on Spring's `ResponseEntity<T>` wrappers to enforce predictable, structured JSON structures across every network interaction. Data type binding errors or unauthorized operations are captured within structural validation logic, returning clear, contextual HTTP status responses to the client client framework.

### 5. Multi-Service Third-Party API Integration
* **Requirement:** Integration with at least two distinct external web APIs incorporated directly into the system's operational logic.
* **Implementation & Network Architecture:**
    * **Target Files:** `ExternalApiService.java` and `ExternalApiController.java`
    * To ensure decoupled system availability, external REST integrations utilize Spring's `RestTemplate` client, completely separate from the core JPA database transactions.
    * **Integration 1 (Open-Meteo REST API):** Connects to decentralized weather data networks using the hotel's static latitudinal and longitudinal coordinates. This incorporates live meteorology tracking data directly into the application interface.
    * **Integration 2 (ExchangeRate REST API):** Polls live global exchange markets to pull current currency conversion variables against a baseline Euro (`EUR`) denomination. This embeds instant foreign-exchange conversion calculations ($ USD, £ GBP) into the room inventory pricing structure.
    * **Fault Tolerance & Resilience:** Both connections are wrapped within robust `try-catch` structures. If an external service experiences network downtime or latency timeouts, a structural fallback engine catches the exception. Instead of crashing or returning an unformatted timeout block, it returns a safe, descriptive JSON response payload, guaranteeing system resilience.

---

## ⚙️ Configuration Properties

Configure the following variables inside your localized `src/main/resources/application.properties` configuration file before launching the compilation phase:

```properties
server.port=8081

# Relational Database Properties
spring.datasource.url=jdbc:postgresql://localhost:5432/your_database_name
spring.datasource.username=your_postgres_username
spring.datasource.password=your_postgres_password

# JPA Lifecycle Configurations
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

# Cryptographic Token Configurations
jwt.secret=YourMinimum32CharacterSecureCryptographicSecretSigningKeyString
jwt.expiration=86400000