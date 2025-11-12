# ⚡ Quick Deploy - Free Tier (30 Minutes)

Fast deployment guide using 100% free services for small-scale projects.

## 🎯 Prerequisites

- GitHub account (free)
- 30 minutes
- All code pushed to GitHub

---

## 🚀 5-Step Deployment

### Step 1: Create Free Accounts (5 min)

1. **Render**: https://render.com → Sign up → Connect GitHub
2. **Vercel**: https://vercel.com → Sign up → Connect GitHub
3. **Neon**: https://neon.tech → Sign up → Create project
4. **Mailgun**: https://mailgun.com → Sign up (optional)

---

### Step 2: Deploy Database (2 min)

**Neon:**
1. Create project
2. Copy connection string
3. Done! ✅

---

### Step 3: Deploy Backend Services (15 min)

**For each service in Render:**

1. "New +" → "Web Service"
2. Connect GitHub repo
3. Configure:
   - Name: `service-name`
   - Root Directory: `backend/service-name`
   - Build Command: `cd backend/common-libs && mvn clean install && cd ../../backend/service-name && mvn clean package -DskipTests`
   - Start Command: `java -jar target/*.jar`
4. Add environment variables (see below)
5. Deploy

**Services to deploy:**
- discovery-service (deploy first!)
- gateway-service
- auth-service
- patient-service
- doctor-service
- appointment-service
- billing-service
- notification-service
- graphql-api-gateway

**Environment Variables Template:**
```
SPRING_DATASOURCE_URL=jdbc:postgresql://your-neon-connection-string
SPRING_DATASOURCE_USERNAME=your-username
SPRING_DATASOURCE_PASSWORD=your-password
JWT_SECRET=your-secret-key
EUREKA_CLIENT_SERVICE_URL_DEFAULTZONE=https://discovery-service.onrender.com/eureka/
```

---

### Step 4: Deploy Frontend (5 min)

**Vercel:**
1. "Add New" → "Project"
2. Import GitHub repo
3. Configure:
   - Root Directory: `frontend/react-graphql-app`
   - Build Command: `npm run build`
   - Output: `build`
4. Environment Variables:
   ```
   REACT_APP_API_URL=https://gateway-service.onrender.com
   REACT_APP_GRAPHQL_URL=https://gateway-service.onrender.com/graphql
   ```
5. Deploy

---

### Step 5: Test (3 min)

1. Open frontend URL
2. Test registration
3. Test login
4. Test appointment booking
5. Done! 🎉

---

## 💰 Total Cost: $0/month

**Free Tier Limits:**
- Render: 750 hours/month (services spin down after 15 min)
- Vercel: Unlimited projects, 100GB bandwidth
- Neon: 0.5GB storage
- Mailgun: 5,000 emails/month (3 months)

---

## ⚠️ Important Notes

1. **Cold Starts**: First request after 15 min takes ~30 seconds
2. **Service Order**: Deploy discovery-service first
3. **Environment Variables**: Update Eureka URL in all services
4. **Database**: Use Neon connection string with SSL

---

## 🆘 Quick Troubleshooting

**Service not starting?**
- Check Render logs
- Verify environment variables
- Check build logs

**Database connection failed?**
- Verify Neon connection string
- Check SSL mode is enabled

**Frontend can't connect?**
- Check CORS settings
- Verify API Gateway URL
- Check environment variables

---

**For detailed instructions, see [FREE_TIER_GUIDE.md](./FREE_TIER_GUIDE.md)**

Happy deploying! 🚀

