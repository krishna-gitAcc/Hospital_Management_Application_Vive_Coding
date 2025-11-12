# Quick Start Guide

## Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- Maven 3.8 or higher
- Docker and Docker Compose
- PostgreSQL (or use Docker)

## Step 1: Start Infrastructure Services

```bash
# Start PostgreSQL, Kafka, and Zookeeper
docker-compose up -d postgres zookeeper kafka
```

Wait for services to be ready (about 30 seconds).

## Step 2: Build Common Libraries

```bash
cd backend/common-libs
mvn clean install
```

## Step 3: Start Discovery Service

```bash
cd backend/discovery-service
mvn spring-boot:run
```

Wait for Eureka to start (check http://localhost:8761).

## Step 4: Start API Gateway

```bash
cd backend/gateway-service
mvn spring-boot:run
```

## Step 5: Start Microservices

Open multiple terminal windows and run:

**Terminal 1 - Auth Service:**
```bash
cd backend/auth-service
mvn spring-boot:run
```

**Terminal 2 - Patient Service:**
```bash
cd backend/patient-service
mvn spring-boot:run
```

**Terminal 3 - Doctor Service:**
```bash
cd backend/doctor-service
mvn spring-boot:run
```

**Terminal 4 - Appointment Service:**
```bash
cd backend/appointment-service
mvn spring-boot:run
```

**Terminal 5 - Billing Service:**
```bash
cd backend/billing-service
mvn spring-boot:run
```

**Terminal 6 - Notification Service:**
```bash
cd backend/notification-service
mvn spring-boot:run
```

**Terminal 7 - GraphQL Gateway:**
```bash
cd backend/graphql-api-gateway
mvn spring-boot:run
```

## Step 6: Start Frontend

```bash
cd frontend/react-graphql-app
npm install
npm start
```

Frontend will be available at http://localhost:3000

## Step 7: Verify Services

1. **Eureka Dashboard**: http://localhost:8761
   - Username: `admin`
   - Password: `admin123`

2. **API Gateway**: http://localhost:8080

3. **Frontend**: http://localhost:3000

## Step 8: Test the Application

### 1. Register a User

```bash
curl -X POST http://localhost:8080/api/auth/register?role=PATIENT \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "password123"
  }'
```

### 2. Login

```bash
curl -X POST http://localhost:8080/api/auth/login/jwt \
  -H "Content-Type: application/json" \
  -d '{
    "email": "patient@example.com",
    "password": "password123"
  }'
```

Save the token from the response.

### 3. Create a Patient Profile

```bash
curl -X POST http://localhost:8080/api/patients \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "userId": "USER_ID_FROM_LOGIN",
    "name": "John Doe",
    "age": 30,
    "gender": "MALE",
    "contact": "1234567890"
  }'
```

### 4. Access Frontend

1. Open http://localhost:3000
2. Click "Register" to create an account
3. Login with your credentials
4. Explore the dashboard

## Troubleshooting

### Port Already in Use

If a port is already in use, you can:
1. Stop the service using that port
2. Change the port in `application.yml`

### Database Connection Error

Ensure PostgreSQL is running:
```bash
docker ps | grep postgres
```

If not running:
```bash
docker-compose up -d postgres
```

### Kafka Connection Error

Ensure Kafka is running:
```bash
docker ps | grep kafka
```

If not running:
```bash
docker-compose up -d kafka zookeeper
```

### Service Not Registering with Eureka

1. Check Eureka is running at http://localhost:8761
2. Verify service configuration in `application.yml`
3. Check service logs for errors

## Next Steps

1. Read [LEARNING_GUIDE.md](./LEARNING_GUIDE.md) to understand concepts
2. Read [FLOW_DOCUMENTATION.md](./FLOW_DOCUMENTATION.md) for navigation flows
3. Read [API_DOCUMENTATION.md](./API_DOCUMENTATION.md) for API details
4. Run tests: `mvn test` in each service directory

## Development Tips

1. **Use IDE**: IntelliJ IDEA or VS Code for better development experience
2. **Hot Reload**: Spring Boot DevTools enables hot reload
3. **Logs**: Check console logs for debugging
4. **Postman**: Import API collection for testing
5. **GraphQL Playground**: Use GraphQL playground for testing queries

## Production Deployment

See deployment documentation for:
- Environment variables
- Database migrations
- SSL/TLS configuration
- Monitoring and logging
- Scaling strategies

Happy Coding! 🚀

