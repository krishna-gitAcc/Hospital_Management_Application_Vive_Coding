# 🛠️ Complete Build Guide - Step by Step

This guide provides detailed step-by-step instructions to build the Hospital Management System from scratch.

## 📋 Prerequisites Checklist

Before starting, ensure you have:

- [ ] Java 17 or higher installed
- [ ] Maven 3.8+ installed
- [ ] Node.js 18+ and npm installed
- [ ] Docker Desktop installed and running
- [ ] Git installed
- [ ] IDE (IntelliJ IDEA, VS Code, or Eclipse)
- [ ] Postman (for API testing)
- [ ] Basic knowledge of:
  - Java and Spring Boot
  - React and JavaScript
  - REST APIs
  - SQL/PostgreSQL

---

## 🏗️ Phase 1: Project Setup (Day 1)

### Step 1.1: Create Project Structure

```bash
# Create root directory
mkdir hospital-management-system
cd hospital-management-system

# Create backend structure
mkdir -p backend/{auth-service,patient-service,doctor-service,appointment-service,billing-service,notification-service,discovery-service,gateway-service,graphql-api-gateway,common-libs}

# Create frontend structure
mkdir -p frontend/react-graphql-app

# Create docs directory
mkdir -p docs
```

### Step 1.2: Initialize Git Repository

```bash
git init
git branch -M main

# Create .gitignore
cat > .gitignore << EOF
# Maven
backend/**/target/
backend/**/.mvn/

# Node
frontend/**/node_modules/
frontend/**/build/

# IDE
.idea/
*.iml
.vscode/

# OS
.DS_Store
Thumbs.db
EOF

git add .
git commit -m "Initial project structure"
```

### Step 1.3: Create Docker Compose

Create `docker-compose.yml`:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: hospital_db
      POSTGRES_USER: hospital_user
      POSTGRES_PASSWORD: hospital_pass
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
    ports:
      - "2181:2181"

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    ports:
      - "9092:9092"
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://localhost:9092

volumes:
  postgres_data:
```

Test Docker setup:
```bash
docker-compose up -d
docker-compose ps  # Verify all services are running
```

---

## 🏗️ Phase 2: Common Libraries (Day 2)

### Step 2.1: Create Maven Project

```bash
cd backend/common-libs

# Create pom.xml (copy from codebase)
# Or use Maven archetype
mvn archetype:generate \
  -DgroupId=com.hospital \
  -DartifactId=common-libs \
  -DarchetypeArtifactId=maven-archetype-quickstart \
  -DinteractiveMode=false
```

### Step 2.2: Configure pom.xml

Add dependencies:
- Spring Boot Starter Validation
- Lombok
- Jackson
- gRPC dependencies
- Protobuf plugin

### Step 2.3: Create DTOs

```bash
mkdir -p src/main/java/com/hospital/common/dto
mkdir -p src/main/java/com/hospital/common/enums
```

Create DTOs:
- UserDTO.java
- PatientDTO.java
- DoctorDTO.java
- AppointmentDTO.java
- InvoiceDTO.java
- AuthRequest.java
- AuthResponse.java

Create Enums:
- UserRole.java
- AppointmentStatus.java
- InvoiceStatus.java
- Gender.java

### Step 2.4: Create Proto Files

```bash
mkdir -p src/main/proto
```

Create:
- doctor.proto
- patient.proto
- auth.proto

### Step 2.5: Build Common Libraries

```bash
mvn clean install
```

**Verify**: Check `target/` directory for generated classes.

---

## 🏗️ Phase 3: Discovery Service (Day 3)

### Step 3.1: Create Spring Boot Project

```bash
cd backend/discovery-service

# Create pom.xml with Eureka Server dependency
```

### Step 3.2: Create Application Class

```java
@SpringBootApplication
@EnableEurekaServer
public class DiscoveryServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(DiscoveryServiceApplication.class, args);
    }
}
```

### Step 3.3: Configure application.yml

```yaml
server:
  port: 8761

spring:
  application:
    name: discovery-service

eureka:
  client:
    register-with-eureka: false
    fetch-registry: false
```

### Step 3.4: Test Discovery Service

```bash
mvn spring-boot:run
# Open http://localhost:8761
# Should see Eureka dashboard
```

---

## 🏗️ Phase 4: Gateway Service (Day 3)

### Step 4.1: Create Gateway Project

Add Spring Cloud Gateway dependency to pom.xml

### Step 4.2: Configure Routes

In `application.yml`:
```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: auth-service
          uri: lb://auth-service
          predicates:
            - Path=/api/auth/**
```

### Step 4.3: Test Gateway

Start gateway and test routing to services.

---

## 🏗️ Phase 5: Auth Service (Days 4-5)

### Step 5.1: Create Auth Service Structure

```bash
cd backend/auth-service
# Create standard Maven structure
```

### Step 5.2: Create User Entity

```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    private UserRole role;

    // Getters and setters
}
```

### Step 5.3: Implement JWT

1. Create JwtConfig class
2. Add JWT dependencies
3. Implement token generation
4. Implement token validation

### Step 5.4: Create AuthService

```java
@Service
public class AuthService {
    public AuthResponse loginJwt(AuthRequest request) {
        // Validate credentials
        // Generate JWT token
        // Return response
    }
}
```

### Step 5.5: Create AuthController

```java
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    @PostMapping("/login/jwt")
    public ResponseEntity<AuthResponse> loginJwt(@RequestBody AuthRequest request) {
        // Handle login
    }
}
```

### Step 5.6: Test Auth Service

Use Postman to test:
- Register endpoint
- Login endpoints (JWT, Basic, Session)
- Token validation

---

## 🏗️ Phase 6: Patient & Doctor Services (Day 6)

### Step 6.1: Create Patient Service

1. Create Patient entity
2. Create PatientRepository
3. Create PatientService
4. Create PatientController
5. Implement CRUD operations

### Step 6.2: Add gRPC Server

1. Implement PatientGrpcService
2. Configure gRPC port in application.yml
3. Test gRPC endpoints

### Step 6.3: Create Doctor Service

Follow same pattern as Patient Service.

### Step 6.4: Test Services

- Test REST endpoints
- Test gRPC endpoints
- Verify service registration with Eureka

---

## 🏗️ Phase 7: Appointment Service (Day 7)

### Step 7.1: Create Appointment Service

1. Create Appointment entity
2. Create AppointmentRepository
3. Create AppointmentService

### Step 7.2: Add gRPC Clients

```java
@GrpcClient("doctor-service")
private DoctorServiceGrpc.DoctorServiceBlockingStub doctorServiceStub;
```

### Step 7.3: Implement Validation

```java
// Validate patient
ValidatePatientResponse response = patientGrpcClient.validatePatient(patientId);

// Check doctor availability
AvailabilityResponse availability = doctorGrpcClient.checkAvailability(doctorId, date, time);
```

### Step 7.4: Set Up Kafka Producer

```java
@Autowired
private KafkaTemplate<String, AppointmentEvent> kafkaTemplate;

// Publish event
kafkaTemplate.send("appointment-events", event);
```

### Step 7.5: Test Appointment Booking

Test complete flow:
1. Book appointment
2. Verify validation (gRPC)
3. Verify Kafka event published

---

## 🏗️ Phase 8: Billing & Notification Services (Day 8)

### Step 8.1: Create Billing Service

1. Create Invoice entity
2. Create InvoiceRepository
3. Create BillingService

### Step 8.2: Implement Kafka Consumer

```java
@KafkaListener(topics = "appointment-events")
public void consumeAppointmentEvent(AppointmentEvent event) {
    if ("APPOINTMENT_BOOKED".equals(event.getEventType())) {
        billingService.processAppointmentBooking(event);
    }
}
```

### Step 8.3: Add gRPC Client

```java
// Get consultation fee
BigDecimal fee = doctorGrpcClient.getConsultationFee(doctorId);
```

### Step 8.4: Create Notification Service

1. Create EmailService
2. Implement Kafka consumer
3. Configure Mailgun (or mock)

### Step 8.5: Test Event Flow

1. Book appointment
2. Verify invoice generated
3. Verify email sent

---

## 🏗️ Phase 9: GraphQL Gateway (Day 9)

### Step 9.1: Create GraphQL Gateway

Add GraphQL dependencies to pom.xml

### Step 9.2: Create Schema

Create `schema.graphqls`:
```graphql
type Query {
  patient(id: ID!): Patient
  patients: [Patient]
}

type Mutation {
  createPatient(input: PatientInput!): Patient
}
```

### Step 9.3: Implement Resolvers

```java
@Component
public class PatientResolver implements GraphQLQueryResolver {
    public Patient patient(String id) {
        // Fetch patient
    }
}
```

### Step 9.4: Test GraphQL

Use GraphQL Playground or Postman to test queries.

---

## 🏗️ Phase 10: Frontend Setup (Day 10)

### Step 10.1: Create React App

```bash
cd frontend
npx create-react-app react-graphql-app
cd react-graphql-app
```

### Step 10.2: Install Dependencies

```bash
npm install antd @ant-design/icons @apollo/client graphql react-router-dom axios
```

### Step 10.3: Set Up Project Structure

```
src/
  components/
    auth/
    common/
    layout/
  pages/
    admin/
    doctor/
    patient/
    receptionist/
  hooks/
  context/
  config/
```

### Step 10.4: Configure Apollo Client

Create `src/config/apollo.js`:
```javascript
export const apolloClient = new ApolloClient({
  link: authLink.concat(httpLink),
  cache: new InMemoryCache(),
});
```

### Step 10.5: Create Auth Context

Create `src/context/AuthContext.js` for authentication state management.

---

## 🏗️ Phase 11: Frontend Pages (Day 11)

### Step 11.1: Create Layout Component

```javascript
const AppLayout = ({ children }) => {
  return (
    <Layout>
      <Sider>Navigation</Sider>
      <Content>{children}</Content>
    </Layout>
  );
};
```

### Step 11.2: Create Dashboards

1. Patient Dashboard
2. Doctor Dashboard
3. Admin Dashboard
4. Receptionist Dashboard

### Step 11.3: Create Forms

1. Login form
2. Register form
3. Appointment booking form

### Step 11.4: Test Frontend

Start React app and test all pages.

---

## 🏗️ Phase 12: React Optimization (Day 12)

### Step 12.1: Implement Code Splitting

```javascript
const PatientDashboard = React.lazy(() => import('./pages/patient/Dashboard'));

<Suspense fallback={<Spin />}>
  <PatientDashboard />
</Suspense>
```

### Step 12.2: Add Memoization

```javascript
const MemoizedTable = React.memo(({ data }) => {
  return <Table dataSource={data} />;
});
```

### Step 12.3: Create Custom Hooks

- useDebounce
- useThrottle
- useMemo hooks

### Step 12.4: Add Error Boundaries

```javascript
<ErrorBoundary>
  <App />
</ErrorBoundary>
```

---

## 🏗️ Phase 13: Testing (Day 13)

### Step 13.1: Write Unit Tests

```java
@ExtendWith(MockitoExtension.class)
class PatientServiceTest {
    @Test
    void testCreatePatient() {
        // Test implementation
    }
}
```

### Step 13.2: Write Integration Tests

Test service interactions and Kafka consumers.

### Step 13.3: Test Frontend

Write React component tests.

---

## 🏗️ Phase 14: Documentation & Deployment (Day 14)

### Step 14.1: Complete Documentation

- API documentation
- Architecture diagrams
- Deployment guide

### Step 14.2: Create README

Document setup, running, and architecture.

### Step 14.3: Prepare for Deployment

- Docker configurations
- Environment variables
- Build scripts

---

## 🧪 Testing Checklist

After each phase, test:

- [ ] Service starts without errors
- [ ] Service registers with Eureka
- [ ] REST endpoints work
- [ ] gRPC endpoints work (if applicable)
- [ ] Kafka events published/consumed (if applicable)
- [ ] Database connections work
- [ ] Authentication works
- [ ] Frontend connects to backend

---

## 🐛 Common Issues & Solutions

### Issue: Maven Build Fails
**Solution**:
```bash
mvn clean install -U
# -U forces update of dependencies
```

### Issue: Port Already in Use
**Solution**: Change port in application.yml or kill process:
```bash
lsof -ti:8080 | xargs kill -9
```

### Issue: gRPC Code Not Generated
**Solution**:
```bash
cd backend/common-libs
mvn clean install
# This generates gRPC code
```

### Issue: Services Not Communicating
**Solution**:
1. Check Eureka is running
2. Verify service names match
3. Check network connectivity

---

## 📚 Reference Commands

### Maven Commands
```bash
mvn clean install        # Build and install
mvn spring-boot:run      # Run Spring Boot app
mvn test                 # Run tests
mvn clean                # Clean build
```

### Docker Commands
```bash
docker-compose up -d     # Start services
docker-compose down      # Stop services
docker-compose ps        # Check status
docker-compose logs      # View logs
```

### Git Commands
```bash
git add .                # Stage changes
git commit -m "message"  # Commit
git push                 # Push to remote
git pull                 # Pull from remote
```

### React Commands
```bash
npm install              # Install dependencies
npm start                # Start dev server
npm run build            # Build for production
npm test                 # Run tests
```

---

## ✅ Final Checklist

Before considering the project complete:

- [ ] All services running
- [ ] All tests passing
- [ ] Frontend working
- [ ] Authentication working
- [ ] gRPC communication working
- [ ] Kafka events working
- [ ] GraphQL working
- [ ] Documentation complete
- [ ] Code committed to Git
- [ ] README updated

---

## 🎓 Learning Path

As you build, learn:

1. **Week 1**: Focus on backend, understand microservices
2. **Week 2**: Focus on frontend, understand React patterns
3. **After**: Optimize, deploy, add features

---

## 🚀 Next Steps After Completion

1. Add more features
2. Improve UI/UX
3. Add more tests
4. Deploy to cloud
5. Add monitoring
6. Add CI/CD

---

**Remember**: Building is learning. Don't rush, understand each step!

Good luck! 🎉

