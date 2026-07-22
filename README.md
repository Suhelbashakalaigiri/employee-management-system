# Employee Management System (Spring Boot 3 + Jenkins CI/CD)

A production-quality monolithic Spring Boot application built for managing employee records and serving as a learning environment for **Jenkins CI/CD** pipelines.

---

## 🚀 Technology Stack

- **Java Version**: 21
- **Framework**: Spring Boot 3.3.x
- **Build Tool**: Apache Maven
- **Modules**:
  - `Spring Web` (RESTful APIs)
  - `Spring Data JPA` (ORM & Persistence)
  - `Spring Validation` (Jakarta Bean Validation)
  - `Lombok` (Boilerplate code reduction)
  - `MySQL Connector` (Relational Database)
  - `H2 Database` (In-memory testing DB)
  - `JUnit 5` & `Mockito` (Unit Testing)

---

## 🏗️ Architecture & Project Structure

The project follows a clean **Layered Architecture**:

```
employee-management-system/
├── Jenkinsfile                          # Declarative Jenkins Pipeline
├── pom.xml                              # Maven configuration
├── README.md                            # Documentation
└── src/
    ├── main/
    │   ├── java/com/example/ems/
    │   │   ├── config/                  # App configurations
    │   │   ├── controller/              # REST API Controllers (@RestController)
    │   │   ├── dto/                     # Data Transfer Objects & Validation
    │   │   ├── entity/                  # JPA Domain Entities (@Entity)
    │   │   ├── exception/               # Custom Exceptions & Global Exception Handler
    │   │   ├── repository/              # Spring Data JPA Repositories
    │   │   ├── service/                 # Service Interfaces
    │   │   │   └── impl/                # Service Implementations (Business Logic)
    │   │   ├── util/                    # Utility classes
    │   │   └── EmployeeManagementSystemApplication.java
    │   └── resources/
    │       └── application.properties   # Application & Database Configuration
    └── test/
        ├── java/com/example/ems/
        │   └── service/
        │       └── EmployeeServiceImplTest.java # Unit Tests with Mockito
        └── resources/
            └── application-test.properties # Test database configuration
```

---

## ⚙️ Configuration & Setup

### 1. Database Setup (MySQL)
Create a MySQL database named `ems_db`:
```sql
CREATE DATABASE ems_db;
```

Update `src/main/resources/application.properties` with your MySQL credentials:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/ems_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root
```

---

## 🧪 Building & Running Tests

### Run Unit Tests
Unit tests use an in-memory **H2 database** and **Mockito**, so no running MySQL server is required during Maven test execution.

```bash
mvn clean test
```

### Build Production JAR Package
```bash
mvn clean package
```

### Run Locally
```bash
mvn spring-boot:run
```
or run the JAR:
```bash
java -jar target/employee-management-system-1.0.0.jar
```

The application runs on `http://localhost:8080`.

---

## 📡 REST API Documentation

### Base URL: `http://localhost:8080/employees`

| Method | Endpoint | Description | Status Code |
| :--- | :--- | :--- | :--- |
| `POST` | `/employees` | Create a new employee | `201 Created` |
| `GET` | `/employees` | Get list of all employees | `200 OK` |
| `GET` | `/employees/{id}` | Get employee details by ID | `200 OK` |
| `PUT` | `/employees/{id}` | Update existing employee by ID | `200 OK` |
| `DELETE` | `/employees/{id}` | Delete employee by ID | `200 OK` |

---

### 📝 Sample Payloads & cURL Commands

#### 1. Create Employee (`POST /employees`)
```bash
curl -X POST http://localhost:8080/employees \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@example.com",
    "department": "Engineering",
    "salary": 85000.00,
    "joiningDate": "2024-01-15"
  }'
```

#### 2. Get All Employees (`GET /employees`)
```bash
curl -X GET http://localhost:8080/employees
```

#### 3. Get Employee By ID (`GET /employees/1`)
```bash
curl -X GET http://localhost:8080/employees/1
```

#### 4. Update Employee (`PUT /employees/1`)
```bash
curl -X PUT http://localhost:8080/employees/1 \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "John",
    "lastName": "Smith",
    "email": "john.smith@example.com",
    "department": "Senior Engineering",
    "salary": 95000.00,
    "joiningDate": "2024-01-15"
  }'
```

#### 5. Delete Employee (`DELETE /employees/1`)
```bash
curl -X DELETE http://localhost:8080/employees/1
```

---

## 🔧 Jenkins CI/CD Pipeline

The project includes a beginner-friendly **Declarative Pipeline** defined in the `Jenkinsfile`.

### Pipeline Stages Overview:
1. **Checkout**: Pulls source code from source control repository.
2. **Build**: Executes `mvn clean compile` to check code compilation.
3. **Test**: Executes `mvn test` to run unit test suites.
4. **Package**: Executes `mvn clean package -DskipTests` to assemble the runnable JAR artifact.
5. **Archive**: Archives target artifacts (`target/*.jar`) for retrieval in Jenkins UI.

### Jenkins Setup Steps:
1. Open Jenkins Dashboard -> **New Item**.
2. Enter item name: `employee-management-system`.
3. Select **Pipeline** and click **OK**.
4. Scroll to **Pipeline** section:
   - Definition: `Pipeline script from SCM`
   - SCM: `Git`
   - Repository URL: `<Your Git Repository URL>`
   - Script Path: `Jenkinsfile`
5. Configure JDK 21 & Maven 3 under **Manage Jenkins** -> **Global Tool Configuration**:
   - JDK Name: `JDK 21`
   - Maven Name: `Maven 3`
6. Save and click **Build Now**.

---

## 🚀 Extending for DevOps & Production

This project serves as the core foundational service for DevOps learning. Future extensions can include:

1. **Dockerization**: Add a `Dockerfile` and `docker-compose.yml` to containerize MySQL & Spring Boot.
2. **SonarQube Integration**: Add `SonarQube` analysis stage in `Jenkinsfile` for static code quality & security scan.
3. **Nexus / JFrog Artifactory**: Add publishing stage to upload build JAR artifacts to artifact management repositories.
4. **Kubernetes (K8s)**: Add Deployment & Service manifests for deployment onto Minikube / EKS.
5. **AWS Deployment**: Deploy using AWS Elastic Beanstalk or EC2 via Jenkins Pipeline.
