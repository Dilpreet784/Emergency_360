# 🚨 Emergency 360 Management System – Backend

A fully functional Spring Boot REST API for managing emergency incidents with role-based access control.

---

## 📁 Project Structure

```
emergency360/
├── pom.xml
└── src/main/java/com/emergency360/
    ├── Emergency360Application.java       ← Entry point
    ├── config/
    │   └── SecurityConfig.java            ← Spring Security (Basic Auth + roles)
    ├── controller/
    │   ├── AuthController.java            ← POST /auth/register, /auth/login
    │   ├── IncidentController.java        ← All /incidents/* endpoints
    │   └── PanicController.java           ← POST /panic
    ├── dto/                               ← Request/Response objects
    │   ├── RegisterRequest.java
    │   ├── LoginRequest.java
    │   ├── AuthResponse.java
    │   ├── CreateIncidentRequest.java
    │   ├── UpdateStatusRequest.java
    │   ├── AssignResponderRequest.java
    │   ├── PanicRequest.java
    │   ├── IncidentResponse.java
    │   ├── DashboardResponse.java
    │   └── DailySummaryResponse.java
    ├── entity/
    │   ├── User.java                      ← User table
    │   └── Incident.java                  ← Incident + history log tables
    ├── enums/
    │   ├── Role.java                      ← USER | RESPONDER | ADMIN
    │   ├── Priority.java                  ← HIGH | MEDIUM | LOW
    │   └── IncidentStatus.java            ← REPORTED → ASSIGNED → IN_PROGRESS → RESOLVED → CLOSED
    ├── exception/
    │   ├── GlobalExceptionHandler.java    ← Central error handling
    │   ├── ResourceNotFoundException.java
    │   ├── BadRequestException.java
    │   └── UnauthorizedException.java
    ├── repository/
    │   ├── UserRepository.java
    │   └── IncidentRepository.java
    └── service/
        ├── UserService.java               ← Register & login logic
        └── IncidentService.java           ← All incident business logic
```

---

## ⚙️ Setup

### Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8+

### 1. Configure Database

Open `src/main/resources/application.properties` and update:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/emergency360?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 2. Run the Application
```bash
mvn spring-boot:run
```

The server starts at **http://localhost:8080**

---

## 🔐 Authentication

This API uses **HTTP Basic Authentication**.

After registering, include credentials in every request:
```
Authorization: Basic base64(email:password)
```

Example using curl:
```bash
curl -u alice@example.com:secret123 http://localhost:8080/incidents
```

### Roles & Permissions

| Role       | Permissions                                                  |
|------------|--------------------------------------------------------------|
| USER       | Register, login, create incidents, list incidents, panic     |
| RESPONDER  | All USER permissions + update status, view dashboard         |
| ADMIN      | All RESPONDER permissions + assign responders, daily summary |

---

## 📡 API Reference

### Auth

#### Register
```http
POST /auth/register
Content-Type: application/json

{
  "name":     "Alice",
  "email":    "alice@example.com",
  "password": "secret123",
  "role":     "USER"
}
```

#### Login
```http
POST /auth/login
Content-Type: application/json

{
  "email":    "alice@example.com",
  "password": "secret123"
}
```

---

### Incidents

#### Create Incident
```http
POST /incidents
Authorization: Basic ...

{
  "category": "FIRE",
  "location": "Building A, Floor 3",
  "priority": "HIGH"
}
```

#### List Incidents (all filters optional)
```http
GET /incidents?category=FIRE&status=REPORTED&priority=HIGH&responderId=2
Authorization: Basic ...
```

#### Update Status
```http
PUT /incidents/{id}/status
Authorization: Basic ...   ← RESPONDER or ADMIN

{
  "status": "IN_PROGRESS"
}
```
Valid statuses: `REPORTED` → `ASSIGNED` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`

#### Assign Responder
```http
PUT /incidents/{id}/assign
Authorization: Basic ...   ← ADMIN only

{
  "responderId": 5
}
```

#### Dashboard
```http
GET /incidents/dashboard
Authorization: Basic ...   ← RESPONDER or ADMIN
```

Response:
```json
{
  "totalIncidents": 12,
  "activeIncidents": 8,
  "resolvedIncidents": 3,
  "closedIncidents": 1,
  "byPriority": { "HIGH": 5, "MEDIUM": 4, "LOW": 3 },
  "byStatus":   { "REPORTED": 3, "IN_PROGRESS": 5, "RESOLVED": 3, "CLOSED": 1 }
}
```

#### Daily Summary
```http
GET /incidents/daily-summary?date=2025-04-15
Authorization: Basic ...   ← ADMIN only
```
Omit `date` to default to today.

---

### Panic Button

```http
POST /panic
Authorization: Basic ...

{
  "location": "Lat: 30.7046, Lng: 76.7179"
}
```

Auto-creates: `category=PANIC`, `priority=HIGH`, `status=REPORTED`.

---

## 📋 Incident History Log

Every incident tracks its full lifecycle. Each status change appends a timestamped entry:

```json
"historyLog": [
  "2025-04-15T10:00:00 | Incident created with status REPORTED",
  "2025-04-15T10:05:00 | Responder assigned: Bob (id=3)",
  "2025-04-15T10:05:00 | Status auto-changed to ASSIGNED",
  "2025-04-15T10:30:00 | Status changed from ASSIGNED to IN_PROGRESS",
  "2025-04-15T11:00:00 | Status changed from IN_PROGRESS to RESOLVED"
]
```

---

## 🗄️ Database Tables

| Table              | Description                           |
|--------------------|---------------------------------------|
| `users`            | All users (USER / RESPONDER / ADMIN)  |
| `incidents`        | All incidents                         |
| `incident_history` | History log entries per incident      |

Tables are auto-created by Hibernate on first run (`ddl-auto=update`).

---

## 🧪 Testing with curl

```bash
# 1. Register an admin
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Admin","email":"admin@e360.com","password":"admin123","role":"ADMIN"}'

# 2. Register a responder
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Bob","email":"bob@e360.com","password":"bob123","role":"RESPONDER"}'

# 3. Register a regular user
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Alice","email":"alice@e360.com","password":"alice123","role":"USER"}'

# 4. Create an incident (as USER)
curl -X POST http://localhost:8080/incidents \
  -u alice@e360.com:alice123 \
  -H "Content-Type: application/json" \
  -d '{"category":"MEDICAL","location":"Gate 2","priority":"HIGH"}'

# 5. Assign a responder (as ADMIN)
curl -X PUT http://localhost:8080/incidents/1/assign \
  -u admin@e360.com:admin123 \
  -H "Content-Type: application/json" \
  -d '{"responderId":2}'

# 6. Update status (as RESPONDER)
curl -X PUT http://localhost:8080/incidents/1/status \
  -u bob@e360.com:bob123 \
  -H "Content-Type: application/json" \
  -d '{"status":"IN_PROGRESS"}'

# 7. Trigger panic button
curl -X POST http://localhost:8080/panic \
  -u alice@e360.com:alice123 \
  -H "Content-Type: application/json" \
  -d '{"location":"Parking Lot B"}'

# 8. View dashboard (as ADMIN)
curl -u admin@e360.com:admin123 http://localhost:8080/incidents/dashboard

# 9. View daily summary (as ADMIN)
curl -u admin@e360.com:admin123 "http://localhost:8080/incidents/daily-summary?date=2025-04-15"
```
