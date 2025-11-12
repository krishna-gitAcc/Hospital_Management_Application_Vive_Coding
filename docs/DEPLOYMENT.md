# 🚀 Deployment Guide - Hospital Management System

Complete deployment guide for local, cloud, and containerized environments.

> **💡 For Free Tier Deployment**: See [FREE_TIER_GUIDE.md](./FREE_TIER_GUIDE.md) for step-by-step instructions using 100% free services (Render, Vercel, Neon, etc.)

## 📋 Table of Contents

1. [Prerequisites](#prerequisites)
2. [Local Deployment](#local-deployment)
3. [Docker Deployment](#docker-deployment)
4. [Cloud Deployment](#cloud-deployment)
5. [Environment Variables](#environment-variables)
6. [Database Setup](#database-setup)
7. [CI/CD Pipeline](#cicd-pipeline)
8. [Monitoring & Logging](#monitoring--logging)
9. [Troubleshooting](#troubleshooting)

---

## 🔧 Prerequisites

Before deployment, ensure you have:

- [ ] Docker and Docker Compose installed
- [ ] Cloud account (Render, Vercel, AWS, etc.)
- [ ] Domain name (optional)
- [ ] SSL certificates (for production)
- [ ] Environment variables configured
- [ ] Database credentials
- [ ] API keys (Mailgun, Cloudinary, etc.)

---

## 🏠 Local Deployment

### Step 1: Start Infrastructure Services

```bash
# Start PostgreSQL, Kafka, Zookeeper
docker-compose up -d postgres zookeeper kafka

# Verify services are running
docker-compose ps
```

### Step 2: Build Common Libraries

```bash
cd backend/common-libs
mvn clean install
```

### Step 3: Start Services in Order

**Terminal 1 - Discovery Service:**
```bash
cd backend/discovery-service
mvn spring-boot:run
# Wait for Eureka to start (check http://localhost:8761)
```

**Terminal 2 - Gateway Service:**
```bash
cd backend/gateway-service
mvn spring-boot:run
```

**Terminal 3-9 - Microservices:**
```bash
# Auth Service
cd backend/auth-service && mvn spring-boot:run

# Patient Service
cd backend/patient-service && mvn spring-boot:run

# Doctor Service
cd backend/doctor-service && mvn spring-boot:run

# Appointment Service
cd backend/appointment-service && mvn spring-boot:run

# Billing Service
cd backend/billing-service && mvn spring-boot:run

# Notification Service
cd backend/notification-service && mvn spring-boot:run

# GraphQL Gateway
cd backend/graphql-api-gateway && mvn spring-boot:run
```

### Step 4: Start Frontend

```bash
cd frontend/react-graphql-app
npm install
npm start
```

### Step 5: Verify Deployment

- Eureka Dashboard: http://localhost:8761
- API Gateway: http://localhost:8080
- Frontend: http://localhost:3000

---

## 🐳 Docker Deployment

### Step 1: Create Dockerfile for Each Service

**Example: auth-service/Dockerfile**
```dockerfile
FROM maven:3.8.7-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8081
ENTRYPOINT ["java", "-jar", "app.jar"]
```

### Step 2: Create docker-compose.yml for Production

```yaml
version: '3.8'

services:
  postgres:
    image: postgres:15-alpine
    environment:
      POSTGRES_DB: ${DB_NAME}
      POSTGRES_USER: ${DB_USER}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
    volumes:
      - postgres_data:/var/lib/postgresql/data
    networks:
      - hospital-network

  zookeeper:
    image: confluentinc/cp-zookeeper:7.5.0
    environment:
      ZOOKEEPER_CLIENT_PORT: 2181
    networks:
      - hospital-network

  kafka:
    image: confluentinc/cp-kafka:7.5.0
    depends_on:
      - zookeeper
    environment:
      KAFKA_BROKER_ID: 1
      KAFKA_ZOOKEEPER_CONNECT: zookeeper:2181
      KAFKA_ADVERTISED_LISTENERS: PLAINTEXT://kafka:29092
    networks:
      - hospital-network

  discovery-service:
    build: ./backend/discovery-service
    ports:
      - "8761:8761"
    networks:
      - hospital-network

  gateway-service:
    build: ./backend/gateway-service
    ports:
      - "8080:8080"
    depends_on:
      - discovery-service
    environment:
      EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: http://discovery-service:8761/eureka/
    networks:
      - hospital-network

  auth-service:
    build: ./backend/auth-service
    depends_on:
      - postgres
      - discovery-service
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/${DB_NAME}
      SPRING_DATASOURCE_USERNAME: ${DB_USER}
      SPRING_DATASOURCE_PASSWORD: ${DB_PASSWORD}
      EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE: http://discovery-service:8761/eureka/
    networks:
      - hospital-network

  # Add other services similarly...

volumes:
  postgres_data:

networks:
  hospital-network:
    driver: bridge
```

### Step 3: Build and Deploy

```bash
# Build all services
docker-compose build

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

---

## ☁️ Cloud Deployment (Free Tier Services)

### 🆓 Free Services Overview

**Backend Hosting:**
- **Render** - Free tier: 750 hours/month, spins down after 15 min inactivity
- **Railway** - Free tier: $5 credit/month
- **Fly.io** - Free tier: 3 shared VMs

**Frontend Hosting:**
- **Vercel** - Free tier: Unlimited projects, 100GB bandwidth
- **Netlify** - Free tier: 100GB bandwidth, 300 build minutes/month

**Database:**
- **Neon** - Free tier: 0.5GB storage, unlimited projects
- **Supabase** - Free tier: 500MB database, 2GB bandwidth
- **Render PostgreSQL** - Free tier: 90 days, then $7/month

**Message Queue:**
- **Upstash Kafka** - Free tier: 10K commands/day
- **CloudKarafka** - Free tier: 1 broker, 5MB storage
- **Local Kafka** (Docker) - Free, self-hosted

**Email:**
- **Mailgun** - Free tier: 5,000 emails/month for 3 months
- **SendGrid** - Free tier: 100 emails/day
- **Resend** - Free tier: 3,000 emails/month

### Backend Deployment (Render Free Tier)

#### Step 1: Create Render Account

1. Sign up at https://render.com (free)
2. Connect your GitHub account
3. Verify email

**Free Tier Limits:**
- 750 hours/month (enough for ~1 service running 24/7)
- Services spin down after 15 minutes of inactivity
- First request after spin-down takes ~30 seconds (cold start)

#### Step 2: Deploy Discovery Service

1. **Push code to GitHub** (public repo recommended for free tier)
2. **In Render Dashboard:**
   - Click "New +" → "Web Service"
   - Connect your GitHub repository
   - Select the repository
3. **Configure Service:**
   - **Name**: `discovery-service`
   - **Environment**: `Docker`
   - **Region**: Choose closest (Oregon, Frankfurt, Singapore)
   - **Branch**: `main`
   - **Root Directory**: `backend/discovery-service`
   - **Dockerfile Path**: `Dockerfile` (or use build command)
4. **Build & Start:**
   - **Build Command**: `cd backend/common-libs && mvn clean install && cd ../../backend/discovery-service && mvn clean package -DskipTests`
   - **Start Command**: `java -jar target/*.jar`
   - **Dockerfile Path**: Leave empty (using build command)
5. **Environment Variables** (add these):
   ```
   SPRING_PROFILES_ACTIVE=production
   ```
6. **Click "Create Web Service"**
7. **Wait for deployment** (~5-10 minutes)
8. **Note the URL**: `https://discovery-service.onrender.com`

#### Step 3: Deploy Other Services

Repeat Step 2 for each service:
- `gateway-service`
- `auth-service`
- `patient-service`
- `doctor-service`
- `appointment-service`
- `billing-service`
- `notification-service`
- `graphql-api-gateway`

**Important**: Update Eureka URL in each service:
```yaml
eureka:
  client:
    service-url:
      defaultZone: https://discovery-service.onrender.com/eureka/
```

#### Step 4: Set Up Free PostgreSQL Database

**Option 1: Neon (Recommended - Free Forever)**
1. Sign up at https://neon.tech (free)
2. Create new project
3. Get connection string (looks like):
   ```
   postgresql://user:password@ep-xxx.us-east-2.aws.neon.tech/dbname?sslmode=require
   ```
4. **Free Tier**: 0.5GB storage, unlimited projects

**Option 2: Supabase (Free Tier)**
1. Sign up at https://supabase.com (free)
2. Create new project
3. Get connection string from Settings → Database
4. **Free Tier**: 500MB database, 2GB bandwidth

**Option 3: Render PostgreSQL (90-day free trial)**
1. In Render dashboard: "New +" → "PostgreSQL"
2. Create database
3. Get connection string from dashboard
4. **Note**: Free for 90 days, then $7/month

#### Step 5: Configure Environment Variables

For each service in Render, add:

```
# Database (use Neon connection string)
SPRING_DATASOURCE_URL=jdbc:postgresql://ep-xxx.us-east-2.aws.neon.tech/dbname?sslmode=require
SPRING_DATASOURCE_USERNAME=your-username
SPRING_DATASOURCE_PASSWORD=your-password

# JWT
JWT_SECRET=your-super-secret-key-min-256-bits
JWT_EXPIRATION=86400000

# Eureka
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/

# Kafka (if using Upstash - see below)
KAFKA_BOOTSTRAP_SERVERS=your-upstash-kafka-url:9092
```

#### Step 6: Set Up Free Kafka (Optional)

**Option 1: Upstash Kafka (Free Tier)**
1. Sign up at https://upstash.com (free)
2. Create Kafka cluster
3. Get bootstrap server URL
4. **Free Tier**: 10,000 commands/day

**Option 2: Use Local Kafka (Docker)**
- Keep Kafka running locally or on a free VPS
- Update bootstrap servers to your VPS IP

**Option 3: Skip Kafka for Small Scale**
- For very small deployments, you can use synchronous calls instead
- Modify services to call each other directly via REST/gRPC

---

### Frontend Deployment (Vercel Free Tier)

#### Step 1: Prepare Frontend

Create `vercel.json` in root:
```json
{
  "version": 2,
  "builds": [
    {
      "src": "frontend/react-graphql-app/package.json",
      "use": "@vercel/static-build",
      "config": {
        "distDir": "build"
      }
    }
  ],
  "routes": [
    {
      "src": "/(.*)",
      "dest": "/frontend/react-graphql-app/$1"
    }
  ]
}
```

#### Step 2: Deploy to Vercel (Free Tier)

**Method 1: Via Vercel Dashboard (Recommended)**
1. Sign up at https://vercel.com (free)
2. Click "Add New" → "Project"
3. Import your GitHub repository
4. **Configure:**
   - **Framework Preset**: Create React App
   - **Root Directory**: `frontend/react-graphql-app`
   - **Build Command**: `npm run build`
   - **Output Directory**: `build`
5. **Environment Variables** (add these):
   ```
   REACT_APP_API_URL=https://gateway-service.onrender.com
   REACT_APP_GRAPHQL_URL=https://gateway-service.onrender.com/graphql
   ```
6. Click "Deploy"
7. **Free Tier**: Unlimited projects, 100GB bandwidth/month

**Method 2: Via CLI**
```bash
# Install Vercel CLI
npm i -g vercel

# Login
vercel login

# Deploy (from project root)
cd frontend/react-graphql-app
vercel --prod
```

#### Step 3: Configure Environment Variables

In Vercel Dashboard → Project → Settings → Environment Variables:
- `REACT_APP_API_URL`: `https://gateway-service.onrender.com`
- `REACT_APP_GRAPHQL_URL`: `https://gateway-service.onrender.com/graphql`

**Note**: After adding variables, redeploy for changes to take effect.

#### Alternative: Netlify (Free Tier)

If you prefer Netlify:
1. Sign up at https://netlify.com (free)
2. Connect GitHub repo
3. **Build settings:**
   - Base directory: `frontend/react-graphql-app`
   - Build command: `npm run build`
   - Publish directory: `frontend/react-graphql-app/build`
4. Add environment variables
5. **Free Tier**: 100GB bandwidth, 300 build minutes/month

---

### Alternative Free Options

#### Option 1: Railway (Free $5 Credit/Month)

1. Sign up at https://railway.app (free $5 credit/month)
2. Connect GitHub repo
3. Create new project
4. Add services (each service is a separate deployment)
5. Configure environment variables
6. **Free Tier**: $5 credit/month (enough for small projects)

#### Option 2: Fly.io (Free Tier)

1. Sign up at https://fly.io (free)
2. Install flyctl: `curl -L https://fly.io/install.sh | sh`
3. Create app: `fly launch`
4. Deploy: `fly deploy`
5. **Free Tier**: 3 shared VMs, 3GB storage

#### Option 3: Self-Hosted (Completely Free)

Use a free VPS:
- **Oracle Cloud Free Tier**: 2 VMs, 200GB storage (forever free)
- **Google Cloud Free Tier**: $300 credit for 90 days
- **AWS Free Tier**: 12 months free, then pay-as-you-go

Deploy using Docker Compose on your VPS.

---

## 🔐 Environment Variables

### Backend Services

Create `.env` file or set in deployment platform:

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/hospital_db
SPRING_DATASOURCE_USERNAME=hospital_user
SPRING_DATASOURCE_PASSWORD=hospital_pass

# JWT
JWT_SECRET=your-super-secret-key-change-in-production
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Eureka
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=http://localhost:8761/eureka/

# Email Service (Free Options)
# Option 1: Mailgun (Free: 5,000 emails/month for 3 months)
MAILGUN_API_KEY=your-mailgun-api-key
MAILGUN_DOMAIN=your-mailgun-domain
MAILGUN_FROM_EMAIL=noreply@hospital.com

# Option 2: SendGrid (Free: 100 emails/day)
SENDGRID_API_KEY=your-sendgrid-api-key
SENDGRID_FROM_EMAIL=noreply@hospital.com

# Option 3: Resend (Free: 3,000 emails/month)
RESEND_API_KEY=your-resend-api-key
RESEND_FROM_EMAIL=noreply@hospital.com

# Cloudinary (if using)
CLOUDINARY_CLOUD_NAME=your-cloud-name
CLOUDINARY_API_KEY=your-api-key
CLOUDINARY_API_SECRET=your-api-secret
```

### Frontend

Create `.env.production`:
```bash
REACT_APP_API_URL=https://your-gateway.onrender.com
REACT_APP_GRAPHQL_URL=https://your-gateway.onrender.com/graphql
REACT_APP_WS_URL=wss://your-gateway.onrender.com/ws
```

---

## 🗄️ Database Setup

### Local PostgreSQL

```bash
# Using Docker
docker run -d \
  --name postgres \
  -e POSTGRES_DB=hospital_db \
  -e POSTGRES_USER=hospital_user \
  -e POSTGRES_PASSWORD=hospital_pass \
  -p 5432:5432 \
  postgres:15-alpine

# Or use docker-compose
docker-compose up -d postgres
```

### Production Database (Neon/Cloud)

1. **Create Database:**
   - Sign up at https://neon.tech
   - Create new project
   - Get connection string

2. **Run Migrations:**
   ```bash
   # Using Flyway or Liquibase
   mvn flyway:migrate
   ```

3. **Seed Data (Optional):**
   ```sql
   -- Insert admin user
   INSERT INTO users (id, email, password, role, active)
   VALUES (gen_random_uuid(), 'admin@hospital.com', '$2a$10$...', 'ADMIN', true);
   ```

---

## 🔄 CI/CD Pipeline (Free with GitHub Actions)

### GitHub Actions (Free for Public Repos)

**Free Tier**: Unlimited minutes for public repos, 2,000 minutes/month for private repos

Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy to Production

on:
  push:
    branches: [ main ]

jobs:
  build-backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3

      - name: Set up JDK 17
        uses: actions/setup-java@v3
        with:
          java-version: '17'
          distribution: 'temurin'

      - name: Build with Maven
        run: |
          cd backend/common-libs
          mvn clean install
          cd ../..
          mvn clean package -DskipTests

      - name: Build Docker images
        run: |
          docker build -t hospital-auth-service ./backend/auth-service
          # Build other services...

      - name: Push to Registry
        run: |
          echo "${{ secrets.DOCKER_PASSWORD }}" | docker login -u "${{ secrets.DOCKER_USERNAME }}" --password-stdin
          docker push hospital-auth-service:latest

  build-frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3

      - name: Set up Node.js
        uses: actions/setup-node@v3
        with:
          node-version: '18'

      - name: Install dependencies
        run: |
          cd frontend/react-graphql-app
          npm ci

      - name: Build
        run: |
          cd frontend/react-graphql-app
          npm run build

      - name: Deploy to Vercel
        uses: amondnet/vercel-action@v20
        with:
          vercel-token: ${{ secrets.VERCEL_TOKEN }}
          vercel-org-id: ${{ secrets.ORG_ID }}
          vercel-project-id: ${{ secrets.PROJECT_ID }}

  deploy-backend:
    needs: build-backend
    runs-on: ubuntu-latest
    steps:
      - name: Deploy to Render
        uses: johnbeynon/render-deploy-action@v0.0.8
        with:
          service-id: ${{ secrets.RENDER_SERVICE_ID }}
          api-key: ${{ secrets.RENDER_API_KEY }}
```

### GitLab CI/CD

Create `.gitlab-ci.yml`:

```yaml
stages:
  - build
  - test
  - deploy

build-backend:
  stage: build
  image: maven:3.8.7-eclipse-temurin-17
  script:
    - cd backend/common-libs && mvn clean install
    - cd ../.. && mvn clean package
  artifacts:
    paths:
      - backend/*/target/*.jar

deploy-backend:
  stage: deploy
  script:
    - docker-compose up -d
  only:
    - main
```

---

## 📊 Monitoring & Logging (Free Options)

### Application Monitoring

**Spring Boot Actuator (Free - Built-in):**
```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  metrics:
    export:
      prometheus:
        enabled: true
```

**Free Monitoring Tools:**
- **Render Dashboard**: Built-in logs and metrics (free)
- **Vercel Analytics**: Built-in (free)
- **UptimeRobot**: Free tier - 50 monitors, 5-minute intervals
- **Better Uptime**: Free tier - Unlimited monitors

### Logging

**Logback Configuration (Free - Built-in):**
```xml
<configuration>
    <appender name="STDOUT" class="ch.qos.logback.core.ConsoleAppender">
        <encoder>
            <pattern>%d{yyyy-MM-dd HH:mm:ss} - %msg%n</pattern>
        </encoder>
    </appender>

    <root level="INFO">
        <appender-ref ref="STDOUT" />
    </root>
</configuration>
```

**Free Logging Services:**
- **Render Logs**: Built-in (free)
- **Vercel Logs**: Built-in (free)
- **Axiom**: Free tier - 500MB/month
- **Logtail**: Free tier - 1GB/month

**Self-Hosted Logging (Free):**
```yaml
# docker-compose.yml - Free ELK Stack
services:
  elasticsearch:
    image: docker.elastic.co/elasticsearch/elasticsearch:8.0.0
    environment:
      - discovery.type=single-node
      - xpack.security.enabled=false
    ports:
      - "9200:9200"

  kibana:
    image: docker.elastic.co/kibana/kibana:8.0.0
    ports:
      - "5601:5601"
    depends_on:
      - elasticsearch
```

---

## 🐛 Troubleshooting

### Common Deployment Issues

**Issue: Services not starting**
```bash
# Check logs
docker-compose logs <service-name>

# Check if ports are available
lsof -i :8080

# Verify environment variables
docker-compose config
```

**Issue: Database connection failed**
```bash
# Test database connection
psql -h localhost -U hospital_user -d hospital_db

# Check database is running
docker-compose ps postgres
```

**Issue: Kafka connection errors**
```bash
# Check Kafka is running
docker-compose ps kafka

# Test Kafka connection
kafka-console-producer --bootstrap-server localhost:9092 --topic test
```

**Issue: Frontend can't connect to backend**
- Check CORS configuration
- Verify API Gateway is running
- Check environment variables
- Verify network connectivity

### Health Check Endpoints

```bash
# Service health
curl http://localhost:8080/actuator/health

# Service info
curl http://localhost:8080/actuator/info

# Metrics
curl http://localhost:8080/actuator/metrics
```

---

## 🔒 Security Checklist

Before production deployment:

- [ ] Change default passwords
- [ ] Use strong JWT secret
- [ ] Enable HTTPS/SSL
- [ ] Configure CORS properly
- [ ] Set up firewall rules
- [ ] Enable rate limiting
- [ ] Set up monitoring alerts
- [ ] Configure backup strategy
- [ ] Review security logs
- [ ] Update dependencies

---

## 📈 Scaling Strategy

### Horizontal Scaling

```yaml
# docker-compose.yml
services:
  auth-service:
    deploy:
      replicas: 3
      resources:
        limits:
          cpus: '0.5'
          memory: 512M
```

### Load Balancing

Use Nginx or AWS ALB:
```nginx
upstream backend {
    server auth-service-1:8081;
    server auth-service-2:8081;
    server auth-service-3:8081;
}

server {
    listen 80;
    location / {
        proxy_pass http://backend;
    }
}
```

---

## 📝 Deployment Checklist

### Pre-Deployment

- [ ] All tests passing
- [ ] Code reviewed
- [ ] Environment variables configured
- [ ] Database migrations ready
- [ ] SSL certificates obtained
- [ ] Monitoring set up
- [ ] Backup strategy defined

### Deployment

- [ ] Infrastructure services running
- [ ] Backend services deployed
- [ ] Frontend deployed
- [ ] Database connected
- [ ] Kafka connected
- [ ] Health checks passing

### Post-Deployment

- [ ] Smoke tests passing
- [ ] Monitoring active
- [ ] Logs being collected
- [ ] Alerts configured
- [ ] Documentation updated

---

## 💰 Cost Breakdown (Free Tier)

### Monthly Costs: $0

**Backend (Render Free Tier):**
- 9 services × ~83 hours each = 750 hours/month ✅
- Note: Services spin down after 15 min inactivity (cold starts)

**Frontend (Vercel Free Tier):**
- Unlimited projects ✅
- 100GB bandwidth/month ✅

**Database (Neon Free Tier):**
- 0.5GB storage ✅
- Unlimited projects ✅

**Email (Mailgun Free Tier):**
- 5,000 emails/month (first 3 months) ✅
- Then use SendGrid (100/day) or Resend (3,000/month)

**Kafka (Upstash Free Tier):**
- 10,000 commands/day ✅
- Or self-host on free VPS

**CI/CD (GitHub Actions):**
- Unlimited for public repos ✅
- 2,000 minutes/month for private repos ✅

**Total: $0/month** 🎉

### Tips to Stay Within Free Limits

1. **Optimize Service Startup**: Reduce cold start time
2. **Use Service Spinning**: Accept 15-min spin-down (saves hours)
3. **Monitor Usage**: Check Render dashboard regularly
4. **Optimize Database**: Use indexes, limit queries
5. **Cache Aggressively**: Reduce API calls
6. **Use CDN**: Vercel provides free CDN

### When You Might Need to Upgrade

- **>750 hours/month**: Upgrade Render ($7/service/month)
- **>0.5GB database**: Upgrade Neon ($19/month for 10GB)
- **>5,000 emails/month**: Use SendGrid free (100/day) or upgrade
- **High traffic**: Vercel Pro ($20/month) for more bandwidth

## 🎓 Additional Resources (Free)

- [Render Documentation](https://render.com/docs) - Free tier guide
- [Vercel Documentation](https://vercel.com/docs) - Free tier limits
- [Neon Documentation](https://neon.tech/docs) - Free tier guide
- [Docker Documentation](https://docs.docker.com/) - Free
- [GitHub Actions](https://docs.github.com/en/actions) - Free for public repos

---

## 🚀 Quick Deploy Commands

```bash
# Local deployment
docker-compose up -d

# Build and deploy
docker-compose build && docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Update and redeploy
git pull && docker-compose up -d --build
```

---

**Remember**: Always test in staging before production deployment!

Good luck with your deployment! 🎉

