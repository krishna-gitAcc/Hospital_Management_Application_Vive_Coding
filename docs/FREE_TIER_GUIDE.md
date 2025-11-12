# 🆓 Free Tier Deployment Guide

Complete guide to deploy the Hospital Management System using **100% free services** suitable for small-scale projects.

## 📊 Free Services Summary

| Service | Provider | Free Tier | Limits |
|---------|----------|-----------|--------|
| **Backend Hosting** | Render | 750 hours/month | Spins down after 15 min |
| **Frontend Hosting** | Vercel | Unlimited projects | 100GB bandwidth/month |
| **Database** | Neon | 0.5GB storage | Unlimited projects |
| **Email** | Mailgun | 5,000 emails/month | First 3 months |
| **Kafka** | Upstash | 10K commands/day | Free forever |
| **CI/CD** | GitHub Actions | Unlimited (public) | 2K min/month (private) |
| **Monitoring** | UptimeRobot | 50 monitors | 5-min intervals |

**Total Monthly Cost: $0** 🎉

---

## 🚀 Step-by-Step Free Deployment

### Step 1: Create Free Accounts (15 minutes)

1. **Render** (Backend)
   - Sign up: https://render.com
   - Connect GitHub account
   - **Free**: 750 hours/month

2. **Vercel** (Frontend)
   - Sign up: https://vercel.com
   - Connect GitHub account
   - **Free**: Unlimited projects

3. **Neon** (Database)
   - Sign up: https://neon.tech
   - Create project
   - **Free**: 0.5GB storage

4. **Mailgun** (Email)
   - Sign up: https://mailgun.com
   - Verify domain (or use sandbox)
   - **Free**: 5,000 emails/month (3 months)

5. **Upstash** (Kafka - Optional)
   - Sign up: https://upstash.com
   - Create Kafka cluster
   - **Free**: 10,000 commands/day

---

### Step 2: Deploy Database (5 minutes)

#### Using Neon (Recommended)

1. **Create Database:**
   - Login to Neon dashboard
   - Click "Create Project"
   - Choose region closest to your Render services
   - Click "Create"

2. **Get Connection String:**
   - Go to "Connection Details"
   - Copy connection string:
     ```
     postgresql://user:password@ep-xxx.region.aws.neon.tech/dbname?sslmode=require
     ```

3. **Test Connection:**
   ```bash
   psql "postgresql://user:password@ep-xxx.region.aws.neon.tech/dbname?sslmode=require"
   ```

---

### Step 3: Deploy Backend Services (2-3 hours)

#### Deploy Discovery Service First

1. **In Render Dashboard:**
   - Click "New +" → "Web Service"
   - Connect GitHub repository
   - Select your repo

2. **Configure Service:**
   ```
   Name: discovery-service
   Environment: Docker
   Region: Oregon (or closest)
   Branch: main
   Root Directory: backend/discovery-service
   ```

3. **Build Settings:**
   ```
   Build Command:
   cd backend/common-libs && mvn clean install &&
   cd ../../backend/discovery-service &&
   mvn clean package -DskipTests

   Start Command: java -jar target/*.jar
   ```

4. **Environment Variables:**
   ```
   SPRING_PROFILES_ACTIVE=production
   ```

5. **Click "Create Web Service"**
6. **Wait for deployment** (~5-10 minutes)
7. **Copy the URL**: `https://discovery-service.onrender.com`

#### Deploy Remaining Services

Repeat for each service, updating:

**Gateway Service:**
```
Name: gateway-service
Root Directory: backend/gateway-service
Environment Variables:
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
```

**Auth Service:**
```
Name: auth-service
Root Directory: backend/auth-service
Environment Variables:
  SPRING_DATASOURCE_URL=jdbc:postgresql://your-neon-connection-string
  SPRING_DATASOURCE_USERNAME=your-username
  SPRING_DATASOURCE_PASSWORD=your-password
  JWT_SECRET=your-secret-key-min-256-bits
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
```

**Patient Service:**
```
Name: patient-service
Root Directory: backend/patient-service
Environment Variables:
  SPRING_DATASOURCE_URL=jdbc:postgresql://your-neon-connection-string
  SPRING_DATASOURCE_USERNAME=your-username
  SPRING_DATASOURCE_PASSWORD=your-password
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
  GRPC_SERVER_PORT=9092
```

**Doctor Service:**
```
Name: doctor-service
Root Directory: backend/doctor-service
Environment Variables:
  SPRING_DATASOURCE_URL=jdbc:postgresql://your-neon-connection-string
  SPRING_DATASOURCE_USERNAME=your-username
  SPRING_DATASOURCE_PASSWORD=your-password
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
  GRPC_SERVER_PORT=9092
```

**Appointment Service:**
```
Name: appointment-service
Root Directory: backend/appointment-service
Environment Variables:
  SPRING_DATASOURCE_URL=jdbc:postgresql://your-neon-connection-string
  SPRING_DATASOURCE_USERNAME=your-username
  SPRING_DATASOURCE_PASSWORD=your-password
  KAFKA_BOOTSTRAP_SERVERS=your-upstash-kafka-url:9092
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
  GRPC_CLIENT_DOCTOR_SERVICE_ADDRESS=static://doctor-service.onrender.com:9092
  GRPC_CLIENT_PATIENT_SERVICE_ADDRESS=static://patient-service.onrender.com:9092
```

**Billing Service:**
```
Name: billing-service
Root Directory: backend/billing-service
Environment Variables:
  SPRING_DATASOURCE_URL=jdbc:postgresql://your-neon-connection-string
  SPRING_DATASOURCE_USERNAME=your-username
  SPRING_DATASOURCE_PASSWORD=your-password
  KAFKA_BOOTSTRAP_SERVERS=your-upstash-kafka-url:9092
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
  GRPC_CLIENT_DOCTOR_SERVICE_ADDRESS=static://doctor-service.onrender.com:9092
```

**Notification Service:**
```
Name: notification-service
Root Directory: backend/notification-service
Environment Variables:
  KAFKA_BOOTSTRAP_SERVERS=your-upstash-kafka-url:9092
  MAILGUN_API_KEY=your-mailgun-api-key
  MAILGUN_DOMAIN=your-mailgun-domain
  MAILGUN_FROM_EMAIL=noreply@hospital.com
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
```

**GraphQL Gateway:**
```
Name: graphql-api-gateway
Root Directory: backend/graphql-api-gateway
Environment Variables:
  EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
```

---

### Step 4: Set Up Kafka (Upstash Free Tier)

1. **Create Kafka Cluster:**
   - Login to Upstash dashboard
   - Click "Create Database" → "Kafka"
   - Choose region
   - Click "Create"

2. **Get Connection Details:**
   - Copy Bootstrap Server URL
   - Copy Username and Password

3. **Update Services:**
   - Add to appointment-service, billing-service, notification-service:
   ```
   KAFKA_BOOTSTRAP_SERVERS=your-upstash-url:9092
   KAFKA_USERNAME=your-username
   KAFKA_PASSWORD=your-password
   ```

**Alternative**: Skip Kafka and use direct REST/gRPC calls for small scale.

---

### Step 5: Deploy Frontend (Vercel - 10 minutes)

1. **In Vercel Dashboard:**
   - Click "Add New" → "Project"
   - Import GitHub repository

2. **Configure Project:**
   ```
   Framework Preset: Create React App
   Root Directory: frontend/react-graphql-app
   Build Command: npm run build
   Output Directory: build
   ```

3. **Environment Variables:**
   ```
   REACT_APP_API_URL=https://gateway-service.onrender.com
   REACT_APP_GRAPHQL_URL=https://gateway-service.onrender.com/graphql
   ```

4. **Click "Deploy"**
5. **Wait for deployment** (~2-3 minutes)
6. **Your app is live!** 🎉

---

## ⚠️ Free Tier Limitations & Workarounds

### Render Free Tier Limitations

**Issue**: Services spin down after 15 minutes of inactivity
- **Impact**: First request takes ~30 seconds (cold start)
- **Workaround**:
  - Use UptimeRobot (free) to ping services every 5 minutes
  - Or accept cold starts for small projects

**Issue**: 750 hours/month limit
- **Impact**: ~1 service running 24/7, or multiple services with spin-down
- **Workaround**:
  - Use spin-down feature (saves hours)
  - Deploy only essential services
  - Use local development for testing

### Neon Free Tier Limitations

**Issue**: 0.5GB storage limit
- **Impact**: Limited data storage
- **Workaround**:
  - Optimize database (indexes, cleanup)
  - Archive old data
  - Upgrade to paid ($19/month for 10GB) when needed

### Mailgun Free Tier Limitations

**Issue**: 5,000 emails/month for 3 months only
- **Impact**: Need alternative after 3 months
- **Workaround**:
  - Switch to SendGrid (100 emails/day free)
  - Or Resend (3,000 emails/month free)
  - Or use SMTP with Gmail (free, but limited)

---

## 🔧 Optimizing for Free Tier

### 1. Reduce Service Count

Combine services if possible:
- Merge notification-service into appointment-service
- Use single database connection pool

### 2. Optimize Cold Starts

- Reduce startup time
- Use health checks to keep services warm
- Use UptimeRobot to ping services

### 3. Database Optimization

- Use indexes
- Limit query results
- Archive old data
- Use connection pooling

### 4. Caching

- Cache API responses
- Use Vercel's edge caching
- Implement Redis (free tier available)

---

## 📊 Monitoring Free Services

### Free Monitoring Tools

1. **UptimeRobot** (Free)
   - 50 monitors
   - 5-minute intervals
   - Email alerts
   - Sign up: https://uptimerobot.com

2. **Better Uptime** (Free)
   - Unlimited monitors
   - 1-minute intervals
   - Sign up: https://betteruptime.com

3. **Render Dashboard** (Built-in)
   - Service logs
   - Metrics
   - Deployment history

4. **Vercel Analytics** (Built-in)
   - Page views
   - Performance metrics
   - Error tracking

---

## 🎯 Deployment Checklist (Free Tier)

### Pre-Deployment
- [ ] All free accounts created
- [ ] Database created (Neon)
- [ ] Kafka cluster created (Upstash) or skipped
- [ ] Email service configured (Mailgun)
- [ ] Environment variables documented

### Deployment
- [ ] Discovery service deployed
- [ ] Gateway service deployed
- [ ] All microservices deployed
- [ ] Frontend deployed (Vercel)
- [ ] Environment variables set

### Post-Deployment
- [ ] All services healthy
- [ ] Database connected
- [ ] Kafka working (if used)
- [ ] Email sending works
- [ ] Frontend connects to backend
- [ ] Monitoring set up (UptimeRobot)

---

## 💡 Tips for Free Tier Success

1. **Start Small**: Deploy one service at a time
2. **Monitor Usage**: Check Render dashboard weekly
3. **Optimize Early**: Reduce cold starts, optimize queries
4. **Use Spin-Down**: Accept 15-min spin-down to save hours
5. **Cache Everything**: Reduce API calls and database queries
6. **Archive Data**: Keep database under 0.5GB
7. **Test Locally**: Use Docker Compose for development

---

## 🆘 Troubleshooting Free Tier Issues

### Service Not Starting
- Check Render logs
- Verify environment variables
- Check build logs for errors

### Cold Start Too Slow
- Use UptimeRobot to keep services warm
- Or accept 30-second delay for free tier

### Database Connection Failed
- Verify Neon connection string
- Check firewall settings
- Ensure SSL mode is enabled

### Out of Hours
- Check Render usage dashboard
- Optimize service count
- Use spin-down feature

---

## 📈 When to Upgrade

Consider upgrading when:

- **>750 hours/month needed**: Render paid ($7/service/month)
- **>0.5GB database**: Neon paid ($19/month for 10GB)
- **>5,000 emails/month**: Mailgun paid or switch to SendGrid
- **High traffic**: Vercel Pro ($20/month) for more bandwidth
- **Need faster cold starts**: Render paid (no spin-down)

**But for learning and small projects, free tier is perfect!** 🎉

---

## 🎓 Learning Resources (All Free)

- [Render Free Tier Guide](https://render.com/docs/free)
- [Vercel Free Tier](https://vercel.com/docs/concepts/limits/overview)
- [Neon Free Tier](https://neon.tech/docs/introduction/free-tier)
- [Upstash Free Tier](https://docs.upstash.com/kafka)

---

**Remember**: Free tier is perfect for learning, portfolio projects, and small-scale applications. You can always upgrade later when you need more resources!

Good luck with your free deployment! 🚀

