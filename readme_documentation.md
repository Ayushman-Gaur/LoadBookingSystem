# Load & Booking Management System

A robust Spring Boot backend system for managing load and booking operations in the logistics domain. This system provides comprehensive REST APIs for creating, managing, and tracking loads and their associated bookings with proper status management and business rule enforcement.

## 🏗️ Architecture Overview

The system follows a clean layered architecture pattern:
- **Controller Layer**: REST API endpoints with validation
- **Service Layer**: Business logic and transaction management
- **Repository Layer**: Data access with JPA/Hibernate
- **Entity Layer**: Database entities with proper relationships

## 🛠️ Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **PostgreSQL 15+**
- **Flyway** (Database Migration)
- **Swagger/OpenAPI 3** (API Documentation)
- **JUnit 5 & Mockito** (Testing)
- **Maven** (Build Tool)
- **HikariCP** (Connection Pooling)

## 📋 Prerequisites

Before running the application, ensure you have:

- **Java 17** or higher installed
- **Maven 3.8+** installed
- **PostgreSQL 15+** running locally or accessible remotely
- **Git** for cloning the repository

## 🚀 Quick Start

### 1. Clone the Repository
```bash
git clone <repository-url>
cd LoadBookingSystem
```

### 2. Database Setup

#### Option A: Local PostgreSQL Setup
```sql
-- Connect to PostgreSQL as superuser
psql -U postgres

-- Create database and user
CREATE DATABASE loadbooking;
CREATE USER loadbookinguser WITH PASSWORD 'securepassword123';
GRANT ALL PRIVILEGES ON DATABASE loadbooking TO loadbookinguser;

-- Exit psql
\q
```


### 3. Environment Configuration

#### Option A: Environment Variables (Recommended)
```bash
export DB_USERNAME=loadbookinguser
export DB_PASSWORD=securepassword123
export DB_URL=jdbc:postgresql://localhost:5432/loadbooking
```

#### Option B: Update application.yml
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/loadbooking
    username: loadbookinguser
    password: securepassword123
```

### 4. Build and Run
```bash
# Clean and build the project
mvn clean compile

# Run tests
mvn test

# Start the application
mvn spring-boot:run
```

### 5. Verify Installation
- **Application URL**: http://localhost:8080/api/v1
- **Swagger UI**: http://localhost:8080/api/v1/swagger-ui/index.html
- **Health Check**: http://localhost:8080/api/v1/actuator/health (if actuator is enabled)

## 📚 API Documentation

### Base URL
```
http://localhost:8080/api/v1
```

### Authentication
Currently, the system operates without authentication. In production, implement OAuth2/JWT security.

## 🚛 Load Management APIs

### 1. Create Load
**Endpoint:** `POST /load`

**Request Body:**
```json
{
  "shipperId": "SHIPPER001",
  "facility": {
    "loadingPoint": "Mumbai",
    "unloadingPoint": "Delhi", 
    "loadingDate": "2024-12-15T10:00:00",
    "unloadingDate": "2024-12-16T18:00:00"
  },
  "productType": "Electronics",
  "truckType": "Container",
  "noOfTrucks": 2,
  "weight": 1500.5,
  "comment": "Fragile items - handle with care"
}
```

**Response:** `201 Created`
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "shipperId": "SHIPPER001",
  "facility": {
    "loadingPoint": "Mumbai",
    "unloadingPoint": "Delhi",
    "loadingDate": "2024-12-15T10:00:00",
    "unloadingDate": "2024-12-16T18:00:00"
  },
  "productType": "Electronics",
  "truckType": "Container", 
  "noOfTrucks": 2,
  "weight": 1500.5,
  "comment": "Fragile items - handle with care",
  "datePosted": "2024-12-01T14:30:00",
  "status": "POSTED",
  "createdAt": "2024-12-01T14:30:00",
  "updatedAt": "2024-12-01T14:30:00"
}
```

### 2. Get Loads with Filtering
**Endpoint:** `GET /load`

**Query Parameters:**
- `shipperId` (optional): Filter by shipper ID
- `truckType` (optional): Filter by truck type
- `status` (optional): Filter by load status (POSTED, BOOKED, CANCELLED)
- `page` (optional, default=0): Page number (0-based)
- `size` (optional, default=10): Page size

**Example:**
```bash
curl "http://localhost:8080/api/v1/load?shipperId=SHIPPER001&status=POSTED&page=0&size=10"
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": "123e4567-e89b-12d3-a456-426614174000",
      "shipperId": "SHIPPER001",
      // ... other load fields
    }
  ],
  "pageNumber": 0,
  "pageSize": 10,
  "totalElements": 25,
  "totalPages": 3,
  "first": true,
  "last": false,
  "empty": false
}
```

### 3. Get Load by ID
**Endpoint:** `GET /load/{loadId}`

**Example:**
```bash
curl http://localhost:8080/api/v1/load/123e4567-e89b-12d3-a456-426614174000
```

### 4. Update Load
**Endpoint:** `PUT /load/{loadId}`

**Request Body:** Same as create load
**Note:** Cannot update cancelled loads

### 5. Delete Load
**Endpoint:** `DELETE /load/{loadId}`

**Response:** `204 No Content`

## 📦 Booking Management APIs

### 1. Create Booking
**Endpoint:** `POST /booking`

**Request Body:**
```json
{
  "loadId": "123e4567-e89b-12d3-a456-426614174000",
  "transporterId": "TRANS001", 
  "proposedRate": 75000.0,
  "comment": "Competitive rate with insurance included"
}
```

**Response:** `201 Created`
```json
{
  "id": "987e6543-e21c-34d5-b678-123456789abc",
  "loadId": "123e4567-e89b-12d3-a456-426614174000",
  "transporterId": "TRANS001",
  "proposedRate": 75000.0,
  "comment": "Competitive rate with insurance included",
  "status": "PENDING",
  "requestedAt": "2024-12-01T15:45:00",
  "createdAt": "2024-12-01T15:45:00",
  "updatedAt": "2024-12-01T15:45:00"
}
```

**Business Rules:**
- Creating a booking automatically changes load status from `POSTED` to `BOOKED`
- Cannot create bookings for `CANCELLED` loads

### 2. Get Bookings with Filtering
**Endpoint:** `GET /booking`

**Query Parameters:**
- `loadId` (optional): Filter by load ID
- `transporterId` (optional): Filter by transporter ID  
- `status` (optional): Filter by booking status (PENDING, ACCEPTED, REJECTED)
- `page` (optional, default=0): Page number
- `size` (optional, default=10): Page size

**Example:**
```bash
curl "http://localhost:8080/api/v1/booking?loadId=123e4567-e89b-12d3-a456-426614174000&status=PENDING"
```

### 3. Get Booking by ID
**Endpoint:** `GET /booking/{bookingId}`

### 4. Update Booking
**Endpoint:** `PUT /booking/{bookingId}`

**Status Transition Rules:**
- `PENDING` → `ACCEPTED` ✅
- `PENDING` → `REJECTED` ✅  
- `ACCEPTED` → `PENDING/REJECTED` ❌ (Invalid)
- `REJECTED` → `ACCEPTED` ❌ (Invalid)

**Example - Accept Booking:**
```json
{
  "loadId": "123e4567-e89b-12d3-a456-426614174000",
  "transporterId": "TRANS001",
  "proposedRate": 75000.0,
  "comment": "Rate accepted",
  "status": "ACCEPTED"
}
```

### 5. Delete Booking
**Endpoint:** `DELETE /booking/{bookingId}`

**Business Rules:**
- If all bookings for a load are deleted/rejected, load status reverts to `POSTED`

## 🔄 Status Management Flow

```
Load Status Flow:
POSTED → BOOKED → CANCELLED
   ↑        ↓
   └────────┘ (when all bookings deleted/rejected)

Booking Status Flow:
PENDING → ACCEPTED (final)
   ↓
REJECTED (final)
```

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Tests with Coverage Report
```bash
mvn clean test jacoco:report
```

### View Coverage Report
```bash
open target/site/jacoco/index.html
```

### Test Categories
- **Unit Tests**: Service layer business logic
- **Integration Tests**: Controller layer with MockMvc
- **Validation Tests**: Input validation scenarios
- **Error Handling Tests**: Exception scenarios

**Current Test Coverage: >60%**

## 🐛 Error Handling

The system provides comprehensive error handling with appropriate HTTP status codes:

### Common Error Responses

**400 Bad Request - Validation Error:**
```json
{
  "status": 400,
  "error": "Validation Failed",
  "message": "Invalid input parameters",
  "validationErrors": {
    "shipperId": "Shipper ID is required",
    "weight": "Weight must be positive"
  },
  "timestamp": "2024-12-01T15:30:00"
}
```

**404 Not Found:**
```json
{
  "status": 404,
  "error": "Resource Not Found",
  "message": "Load not found with ID: 123e4567-e89b-12d3-a456-426614174000",
  "timestamp": "2024-12-01T15:30:00"
}
```

**400 Bad Request - Business Rule Violation:**
```json
{
  "status": 400,
  "error": "Invalid Status Transition", 
  "message": "Cannot change status from ACCEPTED",
  "timestamp": "2024-12-01T15:30:00"
}
```

## 📊 Database Schema

### Tables Overview

#### **loads** table
- Primary key: `id` (UUID)
- Foreign keys: None
- Indexes: `shipper_id`, `status`, `truck_type`, `date_posted`

#### **bookings** table  
- Primary key: `id` (UUID)
- Foreign keys: `load_id` → `loads(id)` (CASCADE DELETE)
- Indexes: `load_id`, `transporter_id`, `status`

### Entity Relationships
- **One Load** can have **Many Bookings** (1:N relationship)
- Cascading delete: Deleting a load removes all associated bookings

## 🔧 Configuration

### Application Properties (application.yml)
```yaml
# Database Configuration
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/loadbooking
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD:password}

# JPA/Hibernate Settings  
  jpa:
    hibernate:
      ddl-auto: validate
    show-sql: false

# Server Configuration
server:
  port: 8080
  servlet:
    context-path: /api/v1
```

### Environment Variables
```bash
# Required
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password

# Optional
DB_URL=jdbc:postgresql://localhost:5432/loadbooking
SERVER_PORT=8080
```

## 📈 Performance Considerations

### Database Optimizations
- **Connection Pooling**: HikariCP with optimized settings
- **Indexes**: Strategic indexes on frequently queried columns
- **Batch Processing**: Hibernate batch operations enabled
- **Query Optimization**: Efficient JPA queries with proper joins

### API Performance
- **Pagination**: All list endpoints support pagination
- **Filtering**: Database-level filtering to reduce data transfer
- **Caching**: Ready for Redis/Hazelcast integration
- **Lazy Loading**: Optimized entity loading strategies

## 🔒 Security Features

### Input Validation
- **Bean Validation**: Comprehensive input validation
- **SQL Injection Prevention**: JPA/Hibernate parameterized queries
- **XSS Protection**: Input sanitization
- **Business Rule Validation**: Service-layer rule enforcement


## 🧪 Testing Strategy

### Test Coverage Areas
- ✅ **Service Layer**: Business logic and edge cases
- ✅ **Controller Layer**: API endpoints and validation
- ✅ **Repository Layer**: Data access operations
- ✅ **Exception Handling**: Error scenarios
- ✅ **Status Transitions**: Business rule validation

### Running Specific Test Categories
```bash
# Unit tests only
mvn test -Dtest="*ServiceTest"

# Integration tests only  
mvn test -Dtest="*ControllerTest"

# Generate detailed coverage report
mvn clean test jacoco:report
```

## 🚀 Deployment

### Local Development
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=development
```


## 📋 Business Rules & Assumptions

### Load Management Rules
1. **Load Creation**: Status defaults to `POSTED`
2. **Date Validation**: Loading date must be before unloading date and not in the past
3. **Weight & Trucks**: Must be positive values
4. **Status Updates**: Cancelled loads cannot be updated
5. **Deletion**: Loads can be deleted (cascades to bookings)

### Booking Management Rules
1. **Booking Creation**: 
   - Status defaults to `PENDING`
   - Automatically changes load status to `BOOKED`
   - Cannot create bookings for `CANCELLED` loads
2. **Status Transitions**:
   - `PENDING` can change to `ACCEPTED` or `REJECTED`
   - `ACCEPTED` status is final (cannot be changed)
   - `REJECTED` cannot be changed to `ACCEPTED`
3. **Load Status Reversion**:
   - When all bookings are deleted/rejected, load status reverts to `POSTED`

### System Assumptions
1. **Shipper/Transporter IDs**: Assumed to be managed by external systems
2. **Rate Currency**: All rates assumed to be in a single currency (no conversion)
3. **Time Zone**: All timestamps stored in UTC
4. **Concurrency**: Basic optimistic locking (can be enhanced with versioning)
5. **Authentication**: Not implemented (assume external authentication gateway)
6. **File Uploads**: Not supported in current version
7. **Notifications**: Not implemented (can be added via messaging queue)

### Data Validation Rules
- **UUIDs**: All entity IDs are UUID format for better scalability
- **Positive Values**: Weight, number of trucks, and rates must be positive
- **Required Fields**: All non-nullable fields must be provided
- **Date Logic**: Loading date < Unloading date, both must be future dates
- **String Lengths**: Reasonable limits on text fields (enforced by database)

## 🔍 Monitoring & Observability

### Logging
- **SLF4J/Logback**: Structured logging with appropriate levels
- **Request Tracking**: All API calls logged with parameters
- **Error Logging**: Detailed error logging with stack traces
- **Business Events**: Important status changes logged

### Metrics (Ready for Integration)
```java
// Add to pom.xml for production monitoring
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
```

### Health Checks
```bash
# Application health
GET /actuator/health

# Database connectivity
GET /actuator/health/db
```

## 🚨 Common Issues & Troubleshooting

### Database Connection Issues
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Test connection
psql -h localhost -U loadbookinguser -d loadbooking -c "SELECT 1;"
```

### Application Startup Issues
```bash
# Check logs for detailed error messages
mvn spring-boot:run -Dspring-boot.run.arguments="--logging.level.com.loadbooking=DEBUG"
```

### Test Failures
```bash
# Run tests with detailed output
mvn test -Dtest.failure.ignore=false -Dmaven.test.failure.ignore=false
```

## 📞 API Usage Examples

### Complete Workflow Example

#### Step 1: Create a Load
```bash
curl -X POST http://localhost:8080/api/v1/load \
  -H "Content-Type: application/json" \
  -d '{
    "shipperId": "SHIP123",
    "facility": {
      "loadingPoint": "Mumbai Port",
      "unloadingPoint": "Delhi Warehouse", 
      "loadingDate": "2024-12-20T08:00:00",
      "unloadingDate": "2024-12-21T17:00:00"
    },
    "productType": "Automotive Parts",
    "truckType": "Flatbed",
    "noOfTrucks": 1,
    "weight": 2500.0,
    "comment": "Temperature sensitive cargo"
  }'
```

#### Step 2: Create Multiple Bookings
```bash
# Booking 1
curl -X POST http://localhost:8080/api/v1/booking \
  -H "Content-Type: application/json" \
  -d '{
    "loadId": "YOUR_LOAD_ID_FROM_STEP_1",
    "transporterId": "TRANS001",
    "proposedRate": 85000.0,
    "comment": "Express delivery available"
  }'

# Booking 2  
curl -X POST http://localhost:8080/api/v1/booking \
  -H "Content-Type: application/json" \
  -d '{
    "loadId": "YOUR_LOAD_ID_FROM_STEP_1", 
    "transporterId": "TRANS002",
    "proposedRate": 80000.0,
    "comment": "Standard delivery"
  }'
```

#### Step 3: Accept a Booking
```bash
curl -X PUT http://localhost:8080/api/v1/booking/BOOKING_ID \
  -H "Content-Type: application/json" \
  -d '{
    "loadId": "YOUR_LOAD_ID",
    "transporterId": "TRANS001", 
    "proposedRate": 85000.0,
    "comment": "Booking confirmed",
    "status": "ACCEPTED"
  }'
```

#### Step 4: View Load Status
```bash
curl http://localhost:8080/api/v1/load/YOUR_LOAD_ID
# Load status should now be "BOOKED"
```

## 🔮 Future Enhancements

### Phase 2 Features
- **Authentication & Authorization** (JWT/OAuth2)
- **Real-time Notifications** (WebSocket/Server-Sent Events)
- **File Upload Support** (Documents, images)
- **Advanced Search** (Elasticsearch integration)
- **Audit Trail** (Complete change history)
- **Rate Negotiation** (Bidding system)

### Performance Enhancements
- **Redis Caching** for frequently accessed data
- **Database Read Replicas** for scaling reads
- **Connection Pool Monitoring** 
- **API Rate Limiting**
- **Response Compression**


### Development Guidelines
- **Code Style**: Follow Google Java Style Guide
- **Testing**: Maintain >60% test coverage
- **Documentation**: Update API docs for new endpoints
- **Migrations**: Use Flyway for all schema changes
