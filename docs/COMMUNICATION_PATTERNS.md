# Communication Patterns - Hospital Management System

This document explains when and why to use **gRPC**, **Kafka**, and **REST** for inter-service communication in our microservices architecture.

## 📊 Communication Strategy Overview

| Communication Type | Protocol | Use Case | Example |
|-------------------|----------|----------|---------|
| **Synchronous, Request-Response** | **gRPC** | Immediate validation, data fetching | Validate patient before booking |
| **Asynchronous, Event-Driven** | **Kafka** | Decoupled events, eventual consistency | Appointment booked → Generate invoice |
| **External API, Client-Facing** | **REST** | HTTP-based, browser-friendly | Frontend API calls |

---

## 🔵 gRPC - Synchronous Inter-Service Communication

### When to Use gRPC

✅ **Use gRPC when:**
- You need **immediate response** (synchronous)
- **Service-to-service** communication
- **High performance** is required
- **Strong typing** and contract enforcement needed
- **Low latency** is critical

### Benefits
- **Performance**: Binary protocol, HTTP/2 multiplexing
- **Type Safety**: Protocol Buffers provide strong contracts
- **Efficiency**: Smaller payload size than JSON
- **Streaming**: Supports unary, server-streaming, client-streaming, bidirectional

### Examples in Our System

#### 1. Appointment Service → Doctor Service
**Purpose**: Validate doctor availability before booking
```java
// Synchronous validation - need immediate response
AvailabilityResponse availability = doctorGrpcClient.checkAvailability(
    doctorId, date, time);
if (!availability.getAvailable()) {
    throw new RuntimeException("Doctor not available");
}
```

#### 2. Appointment Service → Patient Service
**Purpose**: Validate patient exists before booking
```java
// Synchronous validation - need immediate response
ValidatePatientResponse validation = patientGrpcClient.validatePatient(patientId);
if (!validation.getValid()) {
    throw new RuntimeException("Invalid patient");
}
```

#### 3. Billing Service → Doctor Service
**Purpose**: Get consultation fee synchronously
```java
// Need fee immediately to generate invoice
BigDecimal fee = doctorGrpcClient.getConsultationFee(doctorId);
```

### gRPC Service Definitions

Located in `backend/common-libs/src/main/proto/`:
- `doctor.proto` - Doctor service gRPC definitions
- `patient.proto` - Patient service gRPC definitions
- `auth.proto` - Auth service gRPC definitions

### Configuration

**Server (Doctor/Patient Services)**:
```yaml
grpc:
  server:
    port: 9093  # gRPC port (separate from HTTP port)
```

**Client (Appointment/Billing Services)**:
```yaml
grpc:
  client:
    doctor-service:
      address: 'static://localhost:9093'
      negotiationType: plaintext
```

---

## 🟢 Kafka - Asynchronous Event-Driven Communication

### When to Use Kafka

✅ **Use Kafka when:**
- **Asynchronous** processing is acceptable
- **Decoupling** services is important
- **Eventual consistency** is acceptable
- **Multiple consumers** need the same event
- **Event replay** might be needed

### Benefits
- **Decoupling**: Services don't directly depend on each other
- **Scalability**: Process events asynchronously
- **Resilience**: Events can be replayed if processing fails
- **Multiple Consumers**: Same event can trigger multiple actions

### Examples in Our System

#### 1. Appointment Booked Event
**Flow**:
```
Appointment Service (Producer)
    ↓
Kafka Topic: appointment-events
    ↓
┌─────────────────┬─────────────────┐
│                 │                 │
Billing Service   Notification Service
(Consumer)        (Consumer)
│                 │
├─ Generate       ├─ Send Email
│  Invoice        │  Confirmation
└─────────────────┴─────────────────┘
```

**Code**:
```java
// Producer (Appointment Service)
AppointmentEvent event = AppointmentEvent.builder()
    .appointmentId(appointment.getId())
    .eventType("APPOINTMENT_BOOKED")
    .build();
kafkaTemplate.send("appointment-events", event);

// Consumer (Billing Service)
@KafkaListener(topics = "appointment-events")
public void consumeAppointmentEvent(AppointmentEvent event) {
    if ("APPOINTMENT_BOOKED".equals(event.getEventType())) {
        billingService.processAppointmentBooking(event);
    }
}
```

#### 2. Invoice Generated Event
**Flow**:
```
Billing Service (Producer)
    ↓
Kafka Topic: billing-events
    ↓
Notification Service (Consumer)
    └─ Send Invoice Email
```

### Kafka Topics

- `appointment-events` - Appointment lifecycle events
- `billing-events` - Invoice and payment events

---

## 🟡 REST - External API Communication

### When to Use REST

✅ **Use REST when:**
- **Client-facing** APIs (Frontend, Mobile)
- **HTTP-based** communication
- **Browser compatibility** required
- **Standard HTTP methods** (GET, POST, PUT, DELETE)
- **Human-readable** responses needed

### Benefits
- **Universal**: Works everywhere (browsers, mobile, etc.)
- **Stateless**: Each request is independent
- **Caching**: HTTP caching mechanisms
- **Tooling**: Rich ecosystem (Postman, Swagger, etc.)

### Examples in Our System

#### 1. Frontend → API Gateway → Services
```
React App
    ↓ (HTTP REST)
API Gateway (Port 8080)
    ↓ (HTTP REST)
Patient Service (Port 8082)
Doctor Service (Port 8083)
Appointment Service (Port 8084)
```

**Example Request**:
```http
POST /api/patients
Authorization: Bearer {jwt-token}
Content-Type: application/json

{
  "name": "John Doe",
  "age": 30
}
```

#### 2. GraphQL Gateway
GraphQL is exposed via REST endpoint:
```http
POST /graphql
Content-Type: application/json

{
  "query": "{ patients { id name } }"
}
```

---

## 🎯 Decision Matrix

### Scenario 1: Validate Patient Before Booking
**Question**: Do you need immediate response?
- ✅ **Yes** → Use **gRPC** (synchronous)
- ❌ **No** → Use **Kafka** (asynchronous)

**Our Choice**: **gRPC** - We need to know if patient is valid before creating appointment.

### Scenario 2: Send Email After Appointment Booking
**Question**: Does email need to be sent immediately?
- ✅ **Yes** → Use **gRPC** (synchronous)
- ❌ **No** → Use **Kafka** (asynchronous)

**Our Choice**: **Kafka** - Email can be sent asynchronously, decouples services.

### Scenario 3: Frontend Needs Patient Data
**Question**: Who is the consumer?
- **Frontend/Browser** → Use **REST**
- **Another Service** → Use **gRPC**

**Our Choice**: **REST** - Frontend uses HTTP, REST is standard.

### Scenario 4: Generate Invoice After Appointment
**Question**: Can invoice be generated later?
- ✅ **Yes** → Use **Kafka** (asynchronous)
- ❌ **No** → Use **gRPC** (synchronous)

**Our Choice**: **Kafka** - Invoice generation can happen asynchronously, but we use gRPC to get consultation fee synchronously.

---

## 📐 Architecture Diagram

```
┌─────────────┐
│   Frontend  │
│   (React)   │
└──────┬──────┘
       │ REST (HTTP)
       ↓
┌──────────────┐
│ API Gateway  │
│  (Port 8080) │
└──────┬───────┘
       │ REST (HTTP)
       ↓
   ┌───┴───┬──────────┬──────────┐
   │       │          │          │
┌──▼──┐ ┌──▼──┐  ┌───▼───┐  ┌───▼───┐
│Auth │ │Patient│ │Doctor │ │Appoint│
│     │ │(8082) │ │(8083) │ │(8084) │
└─────┘ └───┬──┘ └───┬───┘ └───┬───┘
            │        │         │
            │ gRPC   │ gRPC    │ gRPC
            │(9092)  │(9093)   │
            │        │         │
            └────────┴─────────┘
                   │
            ┌──────▼──────┐
            │  Kafka     │
            │  (Port 9092)│
            └──────┬──────┘
                   │ Events
        ┌──────────┴──────────┐
        │                     │
┌───────▼────┐        ┌───────▼────┐
│  Billing   │        │Notification│
│  Service   │        │  Service   │
│  (8085)    │        │  (8086)    │
└────────────┘        └────────────┘
```

---

## 🔄 Complete Flow Example: Book Appointment

### Step-by-Step Communication

1. **Frontend → API Gateway** (REST)
   ```
   POST /api/appointments
   Authorization: Bearer {token}
   ```

2. **API Gateway → Appointment Service** (REST)
   ```
   POST /api/appointments
   ```

3. **Appointment Service → Patient Service** (gRPC - Synchronous)
   ```java
   ValidatePatientResponse response = patientGrpcClient.validatePatient(patientId);
   ```

4. **Appointment Service → Doctor Service** (gRPC - Synchronous)
   ```java
   AvailabilityResponse response = doctorGrpcClient.checkAvailability(doctorId, date, time);
   ```

5. **Appointment Service → Kafka** (Asynchronous)
   ```java
   kafkaTemplate.send("appointment-events", event);
   ```

6. **Kafka → Billing Service** (Event Consumer)
   ```java
   @KafkaListener(topics = "appointment-events")
   public void consume(AppointmentEvent event) {
       // Process event
   }
   ```

7. **Billing Service → Doctor Service** (gRPC - Synchronous)
   ```java
   BigDecimal fee = doctorGrpcClient.getConsultationFee(doctorId);
   ```

8. **Billing Service → Kafka** (Asynchronous)
   ```java
   kafkaTemplate.send("billing-events", billingEvent);
   ```

9. **Kafka → Notification Service** (Event Consumer)
   ```java
   @KafkaListener(topics = "billing-events")
   public void consume(BillingEvent event) {
       // Send email
   }
   ```

---

## 🛠️ Implementation Guidelines

### Adding a New gRPC Service

1. **Define Proto File** in `common-libs/src/main/proto/`
2. **Build common-libs**: `mvn clean install`
3. **Implement Server** in service that exposes gRPC
4. **Implement Client** in service that consumes gRPC
5. **Configure** in `application.yml`

### Adding a New Kafka Event

1. **Define Event DTO** in `common-libs`
2. **Create Producer** in source service
3. **Create Consumer** in target service(s)
4. **Configure Topic** in `application.yml`

### Adding a New REST Endpoint

1. **Create Controller** in service
2. **Add Route** in API Gateway `application.yml`
3. **Document** in API documentation

---

## 📚 Best Practices

### gRPC
- ✅ Use for **synchronous** service-to-service calls
- ✅ Keep proto files in **common-libs** for sharing
- ✅ Use **meaningful error messages**
- ✅ Handle **timeouts** appropriately

### Kafka
- ✅ Use for **asynchronous** event processing
- ✅ Make events **idempotent** when possible
- ✅ Use **event versioning** for schema evolution
- ✅ Handle **consumer failures** gracefully

### REST
- ✅ Use for **external** APIs
- ✅ Follow **RESTful** conventions
- ✅ Use **proper HTTP status codes**
- ✅ Implement **authentication/authorization**

---

## 🎓 Summary

| Protocol | Synchronous | Asynchronous | Use Case |
|----------|-------------|--------------|----------|
| **gRPC** | ✅ | ❌ | Service-to-service, immediate response needed |
| **Kafka** | ❌ | ✅ | Event-driven, decoupled processing |
| **REST** | ✅ | ❌ | External APIs, client-facing |

**Key Principle**: Choose the right tool for the right job based on your requirements for latency, coupling, and consistency.

