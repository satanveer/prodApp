# ProductiveFlow - Complete Setup Guide

This guide provides step-by-step instructions for setting up the ProductiveFlow application from scratch.

## 📋 Step-by-Step Setup Instructions

### Step 1: System Requirements

Ensure you have the following installed:

- **Node.js v16+**: Download from [nodejs.org](https://nodejs.org)
- **Java 17+**: Download from [Oracle](https://www.oracle.com/java/technologies/downloads/) or use OpenJDK
- **Maven 3.6+**: Download from [maven.apache.org](https://maven.apache.org/download.cgi)
- **Git**: Download from [git-scm.com](https://git-scm.com)

Verify installations:
```bash
node --version
java --version
mvn --version
git --version
```

### Step 2: MongoDB Atlas Setup

1. **Create MongoDB Atlas Account**
   - Go to [MongoDB Atlas](https://www.mongodb.com/atlas)
   - Sign up for a free account
   - Verify your email address

2. **Create a New Cluster**
   - Click "Create a New Cluster"
   - Choose the free tier (M0)
   - Select your preferred cloud provider and region
   - Name your cluster (e.g., "productiveflow-cluster")
   - Click "Create Cluster"

3. **Configure Database Access**
   - Go to "Database Access" in the sidebar
   - Click "Add New Database User"
   - Choose "Password" authentication
   - Create username and password (save these!)
   - Set privileges to "Read and write to any database"
   - Click "Add User"

4. **Configure Network Access**
   - Go to "Network Access" in the sidebar
   - Click "Add IP Address"
   - For development: Click "Allow Access from Anywhere" (0.0.0.0/0)
   - For production: Add your specific IP addresses
   - Click "Confirm"

5. **Get Connection String**
   - Go to "Clusters" and click "Connect"
   - Choose "Connect your application"
   - Select "Node.js" and version "4.1 or later"
   - Copy the connection string
   - Replace `<password>` with your database user password

### Step 3: Project Setup

1. **Create Project Directory**
   ```bash
   mkdir ProductiveFlow
   cd ProductiveFlow
   ```

2. **Initialize Git Repository**
   ```bash
   git init
   ```

3. **Create Project Structure**
   ```bash
   mkdir frontend backend docs
   ```

### Step 4: Backend Setup (Spring Boot)

1. **Navigate to Backend Directory**
   ```bash
   cd backend
   ```

2. **Create Maven Project Structure**
   ```bash
   mkdir -p src/main/java/com/productiveflow
   mkdir -p src/main/resources
   mkdir -p src/test/java/com/productiveflow
   ```

3. **Create the `pom.xml` file** (Copy from the provided pom.xml above)

4. **Create Application Properties**
   ```bash
   touch src/main/resources/application.properties
   touch src/main/resources/application-dev.properties
   ```

5. **Update Application Properties**
   - Replace MongoDB connection string with your Atlas connection string
   - Update the database name to your preferred name
   - Generate a secure JWT secret for production

6. **Create Main Application Class**
   - Create `ProductiveFlowApplication.java` (Copy from above)

7. **Create Package Structure**
   ```bash
   mkdir -p src/main/java/com/productiveflow/{config,controller,model,repository,service,security}
   ```

8. **Install Dependencies and Test**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

   The backend should start on `http://localhost:8080`

### Step 5: Frontend Setup (React TypeScript)

1. **Navigate to Project Root**
   ```bash
   cd ..
   ```

2. **Create React App with TypeScript**
   ```bash
   npx create-react-app frontend --template typescript
   ```

3. **Install Additional Dependencies**
   ```bash
   cd frontend
   npm install axios react-router-dom @types/react-router-dom
   ```

4. **Create Environment File**
   ```bash
   cp .env.example .env
   ```

5. **Create Service Directory Structure**
   ```bash
   mkdir -p src/{services,components,pages,hooks,context,types,utils}
   ```

6. **Test Frontend**
   ```bash
   npm start
   ```

   The frontend should start on `http://localhost:3000`

### Step 6: Configuration Verification

1. **Test Backend Health**
   ```bash
   curl http://localhost:8080/api/actuator/health
   ```

2. **Test Frontend-Backend Connection**
   - Open browser developer tools
   - Check for CORS errors in console
   - Ensure API calls reach the backend

### Step 7: Git Configuration

1. **Add All Files**
   ```bash
   cd ..  # Back to project root
   git add .
   ```

2. **Create Initial Commit**
   ```bash
   git commit -m "Initial project setup with React TypeScript frontend and Spring Boot backend"
   ```

3. **Add Remote Repository** (if you have one)
   ```bash
   git remote add origin <your-repository-url>
   git push -u origin main
   ```

## 🔧 Common Setup Issues and Solutions

### Issue 1: MongoDB Connection Failed

**Problem**: `MongoTimeoutException` or connection errors

**Solution**:
- Verify your MongoDB Atlas connection string
- Check if your IP is whitelisted in Network Access
- Ensure database user has correct permissions
- Verify the database name in the connection string

### Issue 2: JWT Errors

**Problem**: JWT token validation fails

**Solution**:
- Ensure JWT secret is properly configured
- Check token expiration time
- Verify token format in API requests

### Issue 3: CORS Errors

**Problem**: Browser blocks API requests

**Solution**:
- Verify CORS configuration in `application.properties`
- Check allowed origins include your frontend URL
- Ensure preflight requests are handled

### Issue 4: Port Conflicts

**Problem**: Port 8080 or 3000 already in use

**Solution**:
- Backend: Change port in `application.properties`
- Frontend: Set `PORT=3001` in `.env` file
- Kill existing processes using the ports

### Issue 5: Maven Build Failures

**Problem**: Maven dependencies fail to download

**Solution**:
- Check internet connection
- Clear Maven cache: `mvn dependency:purge-local-repository`
- Update Maven settings if behind corporate firewall

## 🚀 Next Steps

After successful setup:

1. **Implement User Authentication**
   - Create login/register components
   - Implement JWT token handling
   - Add protected routes

2. **Create Core Features**
   - Task management system
   - User dashboard
   - Settings page

3. **Add Real-time Features**
   - WebSocket configuration
   - Live task updates
   - Notifications

4. **Enhance Security**
   - Input validation
   - Rate limiting
   - Security headers

5. **Add Testing**
   - Unit tests for services
   - Integration tests for APIs
   - E2E tests for user flows

## 📝 Development Workflow

1. **Feature Development**
   ```bash
   git checkout -b feature/new-feature
   # Make changes
   git add .
   git commit -m "Add new feature"
   git push origin feature/new-feature
   ```

2. **Testing**
   ```bash
   # Backend tests
   cd backend && mvn test
   
   # Frontend tests
   cd frontend && npm test
   ```

3. **Production Deployment**
   - Build applications
   - Configure production environment variables
   - Deploy to hosting services

## 📞 Getting Help

If you encounter issues:

1. Check the main README.md for common solutions
2. Review application logs for error details
3. Verify all configuration files
4. Check GitHub issues for similar problems
5. Create a new issue with detailed error information

---

**Setup Complete! You're ready to start building ProductiveFlow! 🎉**
