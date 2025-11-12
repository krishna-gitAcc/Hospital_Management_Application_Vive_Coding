# Flow Documentation - Hospital Management System

This document describes the navigation flows and functional workflows for each user role in the system.

## 📋 Table of Contents

1. [Patient Flows](#patient-flows)
2. [Doctor Flows](#doctor-flows)
3. [Admin Flows](#admin-flows)
4. [Receptionist Flows](#receptionist-flows)
5. [System Flows](#system-flows)

---

## 👤 Patient Flows

### 1. Registration & Login Flow

```
Start
  ↓
[Register Page]
  ├── Enter Email, Password
  ├── Select Role: PATIENT
  └── Submit
  ↓
[Auth Service]
  ├── Validate Input
  ├── Hash Password
  ├── Create User Record
  └── Return User ID
  ↓
[Redirect to Login]
  ├── Enter Credentials
  ├── Select Auth Type (JWT/Session)
  └── Submit
  ↓
[Auth Service]
  ├── Validate Credentials
  ├── Generate Token/Session
  └── Return Auth Response
  ↓
[Patient Dashboard]
```

### 2. Book Appointment Flow

```
[Patient Dashboard]
  ↓
Click "Book Appointment"
  ↓
[Appointment Booking Form]
  ├── Select Doctor
  ├── Choose Date & Time
  ├── Enter Reason
  └── Submit
  ↓
[Appointment Service]
  ├── Validate Availability
  ├── Create Appointment Record
  ├── Publish Event to Kafka
  └── Return Appointment ID
  ↓
[Kafka: appointment-events]
  ├── Billing Service (Consumer)
  │   └── Generate Invoice
  └── Notification Service (Consumer)
      └── Send Confirmation Email
  ↓
[Success Message]
  └── Redirect to Appointments List
```

### 3. View Appointment History

```
[Patient Dashboard]
  ↓
Click "My Appointments"
  ↓
[Appointment List Page]
  ├── Fetch Appointments (GraphQL Query)
  │   query {
  │     appointments(patientId: "xxx") {
  │       id
  │       appointmentDate
  │       doctor { name, specialization }
  │       status
  │     }
  │   }
  └── Display in Table
  ↓
[Appointment Details]
  ├── View Details
  ├── Cancel Appointment (if allowed)
  └── Reschedule (if allowed)
```

### 4. View Invoices

```
[Patient Dashboard]
  ↓
Click "Invoices"
  ↓
[Invoice List]
  ├── Fetch Invoices (REST API)
  │   GET /api/billing/invoices/appointment/{id}
  └── Display Invoices
  ↓
[Invoice Details]
  ├── View Amount
  ├── View Status (Pending/Paid)
  └── Download Invoice (if implemented)
```

---

## 👨‍⚕️ Doctor Flows

### 1. Login & Dashboard

```
[Login Page]
  ├── Enter Credentials
  ├── Auth Type: JWT
  └── Submit
  ↓
[Doctor Dashboard]
  ├── View Today's Appointments
  ├── View Total Patients
  └── View Available Slots
```

### 2. View Appointments

```
[Doctor Dashboard]
  ↓
Click "Appointments"
  ↓
[Appointment List]
  ├── Fetch Appointments
  │   GET /api/appointments/doctor/{doctorId}
  └── Display Appointments
  ↓
[Appointment Details]
  ├── View Patient Info
  ├── View Appointment Reason
  ├── Add Medical Notes
  └── Update Status (Confirmed/Completed)
```

### 3. Manage Schedule

```
[Doctor Dashboard]
  ↓
Click "Schedule"
  ↓
[Schedule Management]
  ├── Set Available Days
  ├── Set Available Hours
  ├── Block Time Slots
  └── Update Consultation Fee
  ↓
[Doctor Service]
  ├── Update Doctor Profile
  └── Save Schedule
```

---

## 👑 Admin Flows

### 1. User Management

```
[Admin Dashboard]
  ↓
Click "Users"
  ↓
[User List]
  ├── View All Users
  ├── Filter by Role
  ├── Search Users
  └── Actions:
      ├── Activate/Deactivate
      ├── Change Role
      └── Delete User
```

### 2. Doctor Management

```
[Admin Dashboard]
  ↓
Click "Doctors"
  ↓
[Doctor List]
  ├── View All Doctors
  ├── Add New Doctor
  │   ├── Create User Account
  │   ├── Create Doctor Profile
  │   └── Set Specialization
  ├── Edit Doctor
  └── View Doctor Schedule
```

### 3. Appointment Overview

```
[Admin Dashboard]
  ↓
Click "Appointments"
  ↓
[Appointment List]
  ├── View All Appointments
  ├── Filter by Status
  ├── Filter by Date Range
  └── View Statistics
```

### 4. Invoice Management

```
[Admin Dashboard]
  ↓
Click "Invoices"
  ↓
[Invoice List]
  ├── View All Invoices
  ├── Filter by Status
  ├── Mark as Paid
  └── Generate Reports
```

---

## 🏥 Receptionist Flows

### 1. Register Patient

```
[Receptionist Dashboard]
  ↓
Click "Register Patient"
  ↓
[Patient Registration Form]
  ├── Create User Account
  │   ├── Email
  │   └── Password (auto-generated)
  ├── Create Patient Profile
  │   ├── Name
  │   ├── Age, Gender
  │   ├── Contact
  │   └── Address
  └── Submit
  ↓
[Patient Service]
  ├── Create User (via Auth Service)
  └── Create Patient Record
  ↓
[Success]
  └── Redirect to Patient List
```

### 2. Book Appointment for Patient

```
[Receptionist Dashboard]
  ↓
Click "Book Appointment"
  ↓
[Appointment Booking Form]
  ├── Select Patient (Search/Select)
  ├── Select Doctor
  ├── Choose Date & Time
  ├── Enter Reason
  └── Submit
  ↓
[Appointment Service]
  ├── Create Appointment
  ├── Set bookedBy = Receptionist User ID
  └── Publish Event
  ↓
[Success]
  └── Show Confirmation
```

### 3. View Patients

```
[Receptionist Dashboard]
  ↓
Click "Patients"
  ↓
[Patient List]
  ├── Search Patients
  ├── View Patient Details
  ├── Edit Patient Info
  └── View Patient Appointments
```

---

## ⚙️ System Flows

### 1. Appointment Booking Event Flow

```
[Appointment Created]
  ↓
[Kafka Producer]
  Topic: appointment-events
  Event: {
    appointmentId: "xxx",
    patientId: "xxx",
    doctorId: "xxx",
    eventType: "APPOINTMENT_BOOKED"
  }
  ↓
┌─────────────────┬─────────────────┐
│                 │                 │
[Billing Service] [Notification Service]
│                 │                 │
├─ Consumer       ├─ Consumer       │
├─ Generate       ├─ Send Email     │
│  Invoice        │  to Patient     │
└─────────────────┴─────────────────┘
```

### 2. Invoice Generation Flow

```
[Appointment Event Received]
  ↓
[Billing Service Consumer]
  ├── Extract Appointment Info
  ├── Calculate Amount
  │   └── Fetch Doctor Consultation Fee
  ├── Create Invoice Record
  └── Publish Billing Event
  ↓
[Kafka: billing-events]
  ↓
[Notification Service Consumer]
  └── Send Invoice Email
```

### 3. Authentication Flow (JWT)

```
[Client Request]
  ↓
[API Gateway]
  ├── Check Authorization Header
  └── Extract JWT Token
  ↓
[Auth Service / Gateway Filter]
  ├── Validate Token
  ├── Extract User Info
  └── Set Security Context
  ↓
[Target Service]
  └── Process Request
```

### 4. Authentication Flow (Session)

```
[Login Request]
  ↓
[Auth Service]
  ├── Validate Credentials
  ├── Create Session
  └── Return Session ID
  ↓
[Client]
  └── Store Session Cookie
  ↓
[Subsequent Requests]
  ├── Send Session Cookie
  └── Auth Service Validates Session
```

---

## 🔄 GraphQL Query Examples

### Patient Query with Appointments

```graphql
query GetPatientWithAppointments($patientId: ID!) {
  patient(id: $patientId) {
    id
    name
    age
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

### Doctor Query with Schedule

```graphql
query GetDoctor($doctorId: ID!) {
  doctor(id: $doctorId) {
    id
    name
    specialization
    availableFrom
    availableTo
    availableDays
    consultationFee
  }
}
```

---

## 📊 Sequence Diagrams

### Appointment Booking Sequence

```
Patient          Frontend          Gateway          Appointment Service    Kafka          Billing Service
  │                 │                 │                    │                │                  │
  │──Book Appt──>   │                 │                    │                │                  │
  │                 │──POST /api/appointments──>           │                │                  │
  │                 │                 │                    │                │                  │
  │                 │                 │──Create Appt──>   │                │                  │
  │                 │                 │                    │                │                  │
  │                 │                 │                    │──Publish Event─>│                  │
  │                 │                 │                    │                │                  │
  │                 │                 │                    │                │──Consume Event──>│
  │                 │                 │                    │                │                  │
  │                 │                 │                    │                │                  │──Generate Invoice
  │                 │                 │                    │                │                  │
  │                 │<──Success──────│<──Appt Created─────│                │                  │
  │<──Success───────│                 │                    │                │                  │
```

---

## 🎯 Key Navigation Paths

### Patient:
1. Login → Dashboard → Book Appointment → View Appointments
2. Dashboard → View Invoices → Pay Invoice
3. Dashboard → Profile → Edit Profile

### Doctor:
1. Login → Dashboard → View Appointments → Update Status
2. Dashboard → Schedule → Update Availability

### Admin:
1. Login → Dashboard → Users → Manage Users
2. Dashboard → Doctors → Add/Edit Doctors
3. Dashboard → Appointments → View All
4. Dashboard → Invoices → View Reports

### Receptionist:
1. Login → Dashboard → Register Patient
2. Dashboard → Book Appointment → Select Patient
3. Dashboard → Patients → View/Edit

---

This flow documentation should help you understand how users navigate through the system and how different components interact with each other.

