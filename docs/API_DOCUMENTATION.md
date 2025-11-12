# API Documentation

## Base URLs
- **API Gateway**: `http://localhost:8080`
- **GraphQL Endpoint**: `http://localhost:8080/graphql`

## Authentication

### Register User
```http
POST /api/auth/register?role=PATIENT
Content-Type: application/json

{
  "email": "patient@example.com",
  "password": "password123"
}
```

### Login (JWT)
```http
POST /api/auth/login/jwt
Content-Type: application/json

{
  "email": "patient@example.com",
  "password": "password123"
}

Response:
{
  "userId": "uuid",
  "email": "patient@example.com",
  "role": "PATIENT",
  "token": "jwt-token",
  "refreshToken": "refresh-token"
}
```

### Login (Session-based)
```http
POST /api/auth/login/session
Content-Type: application/json

{
  "email": "patient@example.com",
  "password": "password123"
}
```

### Login (Basic Auth)
```http
POST /api/auth/login/basic
Authorization: Basic base64(email:password)
```

### Refresh Token
```http
POST /api/auth/refresh
Content-Type: application/json

{
  "refreshToken": "refresh-token"
}
```

---

## Patient Service

### Create Patient
```http
POST /api/patients
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": "uuid",
  "name": "John Doe",
  "age": 30,
  "gender": "MALE",
  "contact": "1234567890",
  "address": "123 Main St",
  "dateOfBirth": "1993-01-01",
  "bloodGroup": "O+",
  "medicalHistory": "None"
}
```

### Get Patient by ID
```http
GET /api/patients/{id}
Authorization: Bearer {token}
```

### Get Patient by User ID
```http
GET /api/patients/user/{userId}
Authorization: Bearer {token}
```

### Get All Patients
```http
GET /api/patients
Authorization: Bearer {token}
```

### Update Patient
```http
PUT /api/patients/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "name": "Jane Doe",
  "age": 31,
  ...
}
```

---

## Doctor Service

### Create Doctor
```http
POST /api/doctors
Authorization: Bearer {token}
Content-Type: application/json

{
  "userId": "uuid",
  "name": "Dr. Smith",
  "specialization": "Cardiology",
  "contact": "1234567890",
  "qualification": "MD",
  "experience": 10,
  "availableFrom": "09:00",
  "availableTo": "17:00",
  "availableDays": ["MONDAY", "TUESDAY", "WEDNESDAY"],
  "consultationFee": 500.00
}
```

### Get Doctor by ID
```http
GET /api/doctors/{id}
Authorization: Bearer {token}
```

### Get All Doctors
```http
GET /api/doctors
Authorization: Bearer {token}
```

### Get Doctors by Specialization
```http
GET /api/doctors?specialization=Cardiology
Authorization: Bearer {token}
```

---

## Appointment Service

### Create Appointment
```http
POST /api/appointments
Authorization: Bearer {token}
Content-Type: application/json

{
  "patientId": "uuid",
  "doctorId": "uuid",
  "appointmentDate": "2024-01-15T10:00:00",
  "reason": "Regular checkup",
  "notes": "First visit",
  "bookedBy": "uuid"
}
```

### Get Appointment by ID
```http
GET /api/appointments/{id}
Authorization: Bearer {token}
```

### Get Appointments by Patient
```http
GET /api/appointments/patient/{patientId}
Authorization: Bearer {token}
```

### Get Appointments by Doctor
```http
GET /api/appointments/doctor/{doctorId}
Authorization: Bearer {token}
```

### Update Appointment Status
```http
PUT /api/appointments/{id}/status?status=CONFIRMED
Authorization: Bearer {token}
```

**Status Values**: `BOOKED`, `CONFIRMED`, `CANCELLED`, `COMPLETED`, `RESCHEDULED`

---

## Billing Service

### Get Invoice by ID
```http
GET /api/billing/invoices/{id}
Authorization: Bearer {token}
```

### Get Invoices by Appointment
```http
GET /api/billing/invoices/appointment/{appointmentId}
Authorization: Bearer {token}
```

### Update Invoice Status
```http
PUT /api/billing/invoices/{id}/status?status=PAID
Authorization: Bearer {token}
```

**Status Values**: `PENDING`, `PAID`, `OVERDUE`, `CANCELLED`

---

## GraphQL API

### Query: Get Patient with Appointments
```graphql
query GetPatient($id: ID!) {
  patient(id: $id) {
    id
    name
    age
    gender
    appointments {
      id
      appointmentDate
      status
      doctor {
        name
        specialization
      }
    }
  }
}
```

### Query: Get All Doctors
```graphql
query GetDoctors($specialization: String) {
  doctors(specialization: $specialization) {
    id
    name
    specialization
    availableFrom
    availableTo
    consultationFee
  }
}
```

### Mutation: Create Patient
```graphql
mutation CreatePatient($input: PatientInput!) {
  createPatient(input: $input) {
    id
    name
    age
  }
}
```

### Mutation: Create Appointment
```graphql
mutation CreateAppointment($input: AppointmentInput!) {
  createAppointment(input: $input) {
    id
    appointmentDate
    status
  }
}
```

---

## Error Responses

### 400 Bad Request
```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/patients"
}
```

### 401 Unauthorized
```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid or expired token",
  "path": "/api/patients"
}
```

### 404 Not Found
```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Patient not found",
  "path": "/api/patients/123"
}
```

### 500 Internal Server Error
```json
{
  "timestamp": "2024-01-01T00:00:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An unexpected error occurred",
  "path": "/api/patients"
}
```

---

## Kafka Events

### Appointment Events
**Topic**: `appointment-events`

**Event Structure**:
```json
{
  "appointmentId": "uuid",
  "patientId": "uuid",
  "doctorId": "uuid",
  "appointmentDate": "2024-01-15T10:00:00",
  "status": "BOOKED",
  "eventType": "APPOINTMENT_BOOKED",
  "bookedBy": "uuid"
}
```

**Event Types**:
- `APPOINTMENT_BOOKED`
- `APPOINTMENT_CONFIRMED`
- `APPOINTMENT_CANCELLED`
- `APPOINTMENT_COMPLETED`

### Billing Events
**Topic**: `billing-events`

**Event Structure**:
```json
{
  "invoiceId": "uuid",
  "appointmentId": "uuid",
  "patientId": "uuid",
  "amount": 500.00,
  "eventType": "INVOICE_GENERATED"
}
```

**Event Types**:
- `INVOICE_GENERATED`
- `PAYMENT_RECEIVED`

---

## Rate Limiting

Currently not implemented. Recommended limits:
- **Public Endpoints**: 100 requests/minute
- **Authenticated Endpoints**: 1000 requests/minute
- **GraphQL**: 100 queries/minute

---

## Pagination

For list endpoints, use query parameters:
```http
GET /api/patients?page=0&size=20&sort=name,asc
```

---

## Filtering & Sorting

### Example: Filter Doctors by Specialization
```http
GET /api/doctors?specialization=Cardiology&sort=name,asc
```

### Example: Filter Appointments by Date Range
```http
GET /api/appointments?startDate=2024-01-01&endDate=2024-01-31
```

---

## WebSocket (Future Enhancement)

For real-time updates:
```javascript
const ws = new WebSocket('ws://localhost:8080/ws');
ws.onmessage = (event) => {
  const update = JSON.parse(event.data);
  // Handle real-time update
};
```

