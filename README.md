# Instructions Capture Service

A Spring Boot microservice for capturing and processing trade instructions from file uploads or Kafka messages.

## Project Overview

This microservice:
1. Accepts trade instructions via file upload (CSV/JSON) or Kafka message
2. Converts input into a canonical format
3. Applies transformation logic to sensitive fields
4. Converts canonical format into accounting platform-specific JSON
5. Publishes the final JSON to a Kafka topic
6. Uses in-memory storage for intermediate processing
7. Ensures security and performance best practices

## Project Structure

```
instructions-capture-service/
├── pom.xml
├── src/
│   ├── main/
│   │   ├── java/com/example/instructions/
│   │   │   ├── InstructionsCaptureApplication.java
│   │   │   ├── controller/
│   │   │   │   └── TradeController.java
│   │   │   ├── service/
│   │   │   │   ├── TradeService.java
│   │   │   │   ├── KafkaPublisher.java
│   │   │   │   └── KafkaListenerService.java
│   │   │   ├── model/
│   │   │   │   ├── CanonicalTrade.java
│   │   │   │   └── PlatformTrade.java
│   │   │   └── util/
│   │   │       └── TradeTransformer.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/com/example/instructions/
└── README.md
```

## Setup Instructions

### Prerequisites

Before starting, ensure you have:
- **Java JDK 17** or higher
- **Maven** (for building the project)
- **Kafka** (for message streaming)
- **Postman** (for API testing)
- **Git** (for version control)
- **Docker** (optional, for containerization)

### Step-by-Step Installation Guide

#### Step 1: Verify Java Installation ✅

1. Open Command Prompt or PowerShell
2. Check Java version:
   ```bash
   java -version
   ```
3. Verify JAVA_HOME is set:
   ```bash
   echo %JAVA_HOME%
   ```
4. If not installed, download from: https://www.oracle.com/java/technologies/downloads/
5. Set JAVA_HOME environment variable:
   - Windows: System Properties → Advanced → Environment Variables
   - Add new System Variable:
     - Variable name: `JAVA_HOME`
     - Variable value: `C:\Dev\Java\jdk-17` (your JDK path, install in C:\Dev if possible)

#### Step 2: Install Maven

**Option A: Using Chocolatey (Recommended for Windows)**

1. Open PowerShell as Administrator
2. Install Maven using Chocolatey:
   ```bash
   choco install maven -y
   ```
3. Close and reopen PowerShell/Command Prompt
4. Verify installation:
   ```bash
   mvn -version
   ```

**Option B: Manual Installation**

1. Download Maven from: https://maven.apache.org/download.cgi
2. Extract to `C:\Dev\Maven\apache-maven-3.9.x`
3. Set MAVEN_HOME environment variable:
   - Variable name: `MAVEN_HOME`
   - Variable value: `C:\Dev\Maven\apache-maven-3.9.x`
4. Add Maven to PATH:
   - Edit PATH variable
   - Add: `%MAVEN_HOME%\bin`
5. Verify installation:
   ```bash
   mvn -version
   ```

**Note:** All installations should be placed in `C:\Dev` directory for consistency.

#### Step 3: Install and Setup Kafka

**Option A: Using Docker (Recommended)**
1. Install Docker Desktop: https://www.docker.com/products/docker-desktop
2. Run Kafka using Docker Compose:
   ```bash
   docker-compose up -d
   ```
   (Docker Compose file will be created in Step 3)

**Option B: Manual Installation**
1. Download Kafka from: https://kafka.apache.org/downloads
2. Extract to `C:\Dev\kafka`
3. Start Zookeeper:
   ```bash
   cd C:\Dev\kafka
   bin\windows\zookeeper-server-start.bat config\zookeeper.properties
   ```
4. Start Kafka (in a new terminal):
   ```bash
   cd C:\Dev\kafka
   bin\windows\kafka-server-start.bat config\server.properties
   ```
5. Create required topics (run from C:\Dev\kafka directory):
   ```bash
   cd C:\Dev\kafka
   bin\windows\kafka-topics.bat --create --topic instructions.inbound --bootstrap-server localhost:9092
   bin\windows\kafka-topics.bat --create --topic instructions.outbound --bootstrap-server localhost:9092
   ```

#### Step 4: Clone/Download Project

1. Navigate to project directory:
   ```bash
   cd instructions-capture-service
   ```

#### Step 5: Build Project with Maven

1. Download dependencies and compile:
   ```bash
   mvn clean install
   ```
2. This will download all required dependencies (Spring Boot, Kafka, JUnit, Mockito, Swagger, etc.)

#### Step 6: Configure Application

1. Update `src/main/resources/application.yml` with your Kafka configuration if needed
2. Default configuration:
   - Kafka bootstrap server: `localhost:9092`
   - Server port: `8080`

#### Step 7: Run the Application

1. Start the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
   Or run the main class:
   ```bash
   java -jar target/instructions-capture-service-1.0.0.jar
   ```

#### Step 8: Verify Installation

1. Check application logs for successful startup
2. Access Swagger UI: http://localhost:8080/swagger-ui.html
3. Test health endpoint: http://localhost:8080/actuator/health (if actuator is added)

## Running the Application

The application can be run in several ways:

### Option 1: Run Locally with Maven

1. **Start Kafka and Zookeeper** (using Docker Compose):
   ```bash
   cd instructions-capture-service
   docker-compose up -d zookeeper kafka
   ```

2. **Wait for Kafka to be ready** (about 30 seconds)

3. **Create Kafka topics**:
   ```bash
   docker exec kafka kafka-topics --create --topic instructions.inbound --bootstrap-server localhost:9092 --if-not-exists
   docker exec kafka kafka-topics --create --topic instructions.outbound --bootstrap-server localhost:9092 --if-not-exists
   ```

4. **Run the application**:
   ```bash
   mvn spring-boot:run
   ```

5. **Access the application**:
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Base URL: http://localhost:8080/api/trades

### Option 2: Run with Docker Compose (All Services)

1. **Build and start all services** (Kafka, Zookeeper, and Application):
   ```bash
   cd instructions-capture-service
   docker-compose up -d
   ```

2. **Check logs**:
   ```bash
   docker-compose logs -f instructions-capture-service
   ```

3. **Access the application**:
   - Swagger UI: http://localhost:8080/swagger-ui.html
   - API Base URL: http://localhost:8080/api/trades

### Option 3: Build and Run JAR File

1. **Build the JAR**:
   ```bash
   mvn clean package
   ```

2. **Start Kafka** (if not already running):
   ```bash
   docker-compose up -d zookeeper kafka
   ```

3. **Run the JAR**:
   ```bash
   java -jar target/instructions-capture-service-1.0.0.jar
   ```

### Option 4: Build Docker Image and Run

1. **Build Docker image**:
   ```bash
   cd instructions-capture-service
   docker build -t instructions-capture-service:1.0.0 .
   ```

2. **Start Kafka** (if not already running):
   ```bash
   docker-compose up -d zookeeper kafka
   ```

3. **Run the container**:
   ```bash
   docker run -p 8080:8080 \
     --network instructions-capture-service_instructions-network \
     -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
     instructions-capture-service:1.0.0
   ```

**Note:** For this coding challenge, "deployment" means running the application locally for testing and demonstration. The application is ready to run using any of the methods above.

## Implementation Steps

> **Note:** These are the DEVELOPMENT/CODING steps, different from the Installation Guide above.

### Step 1: ✅ Set up Spring Boot project structure and initial configuration
- Created project structure matching PDF specification
- Created `pom.xml` with all required dependencies
- Created all required Java classes (stubs)
- Created `application.yml` configuration file

### Step 2: ✅ Install required dependencies
- Maven installation and verification
- Build project to download dependencies
- Verify all dependencies are resolved
- **Status:** COMPLETE - Maven installed, all dependencies downloaded (Spring Boot, Kafka, JUnit, Mockito, Swagger, etc.)

### Step 3: ✅ Set up Kafka
- Install Kafka (Docker or manual)
- Create Kafka topics: `instructions.inbound` and `instructions.outbound`
- Configure Kafka connection in application
- **Status:** COMPLETE - Kafka running in Docker, topics created, application.yml configured

### Step 4: ✅ Implement file upload endpoint
- Create REST endpoint for CSV file upload
- Create REST endpoint for JSON file upload
- Add file validation and error handling
- **Status:** COMPLETE - Implemented TradeController with CSV/JSON upload endpoints

### Step 5: ✅ Implement canonical transformation logic
- Create `CanonicalTrade` model
- Implement transformation from input to canonical format
- Apply field transformations:
  - `account_number`: Mask all but last 4 digits
  - `security_id`: Convert to uppercase and validate format
  - `trade_type`: Normalize to standard codes (e.g., "Buy" → "B")
- **Status:** COMPLETE - Implemented in TradeTransformer.toCanonical() (completed as part of Step 4 implementation)

### Step 6: ✅ Implement platform-specific JSON transformation
- Create `PlatformTrade` model
- Implement transformation from canonical to platform-specific format
- Define output JSON structure
- **Status:** COMPLETE - Implemented in TradeTransformer.toPlatform() (completed as part of Step 4 implementation)

### Step 7: ✅ Implement Kafka publisher
- Create Kafka publisher for `instructions.outbound` topic
- Implement asynchronous publishing
- Add error handling and retry logic
- **Status:** COMPLETE - Implemented KafkaPublisher with async publishing (completed as part of Step 4 implementation)

### Step 8: ✅ Implement Kafka listener
- Create Kafka listener for `instructions.inbound` topic
- Implement message consumption logic
- Add error handling and retry logic
- **Status:** COMPLETE - Implemented KafkaListenerService with @KafkaListener annotation, manual acknowledgment, and error handling

### Step 9: ✅ Implement in-memory storage
- Use ConcurrentHashMap for temporary storage
- Store canonical records for auditing
- Implement retry logic using stored records
- **Status:** COMPLETE - Implemented TradeStorageService with ConcurrentHashMap, automatic cleanup, and TradeRetryService for retry logic

### Step 10: ✅ Add security features
- Input validation and sanitization
- Mask sensitive fields (account numbers)
- Avoid logging sensitive data
- Secure deserialization and input parsing
- **Status:** COMPLETE - Implemented InputValidator, SecureLogger, file name validation, message size limits, secure deserialization, and secure logging throughout the application

### Step 11: ✅ Add unit and integration tests
- Write unit tests using JUnit and Mockito
- Write integration tests
- Achieve good test coverage
- **Status:** COMPLETE - Created unit tests for InputValidator, TradeTransformer, TradeStorageService, TradeService, TradeController, and KafkaPublisher. Created integration tests for TradeController endpoints.

### Step 12: ✅ Set up Swagger/OpenAPI documentation
- Configure Swagger/OpenAPI
- Document all REST endpoints
- Test API documentation
- **Status:** COMPLETE - Configured Swagger/OpenAPI with SwaggerConfig, enhanced controller annotations with @Operation, @ApiResponses, @Parameter, and added @Schema annotations to model classes. Swagger UI available at http://localhost:8081/swagger-ui.html

### Step 13: ✅ Create Dockerfile
- Create Dockerfile for containerization
- Build Docker image
- Test containerized application
- **Status:** COMPLETE - Created multi-stage Dockerfile with Maven build and Alpine JRE runtime, .dockerignore file, and updated docker-compose.yml to include the application service. The Dockerfile uses non-root user for security and includes health checks.

### Step 14: ✅ Create sample input files and Postman collection
- Create sample CSV input files
- Create sample JSON input files
- Create Postman collection with all endpoints
- **Status:** COMPLETE - Created sample CSV file (trades_sample.csv), sample JSON files (single object and array), Postman collection with all endpoints, and README with usage instructions
- Document expected output

### Step 15: Final documentation
- Update README with complete setup instructions
- Document API endpoints
- Document configuration options
- Add troubleshooting guide

## API Endpoints

(To be implemented)
- `POST /api/trades/upload/csv` - Upload CSV file
- `POST /api/trades/upload/json` - Upload JSON file

## Kafka Topics

- **Input Topic:** `instructions.inbound`
- **Output Topic:** `instructions.outbound`

## Configuration

Main configuration file: `src/main/resources/application.yml`

## Testing

Run tests:
```bash
mvn test
```

## Building and Running

Build:
```bash
mvn clean package
```

Run:
```bash
mvn spring-boot:run
```

Or with Docker:
```bash
docker build -t instructions-capture-service .
docker run -p 8080:8080 instructions-capture-service
```

## Troubleshooting

### Common Issues

1. **Maven not found**
   - Ensure Maven is installed and added to PATH
   - Verify with `mvn -version`

2. **Kafka connection errors**
   - Ensure Kafka is running
   - Check bootstrap server configuration
   - Verify topics are created

3. **Port already in use**
   - Change port in `application.yml`
   - Or stop the process using port 8080

## Deliverables

- ✅ Source code (GitHub repo)
- ✅ README with setup instructions
- ⏳ Sample input files and expected output
- ⏳ Postman collection or curl commands for testing

## License

This project is part of the Virtusa Coding Challenge.

## Contact

For questions or issues, please refer to the project documentation.

