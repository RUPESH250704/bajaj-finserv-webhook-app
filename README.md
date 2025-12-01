# Bajaj Finserv Health Webhook Application

Spring Boot application that generates webhooks and submits SQL solutions.

## Requirements Met
- ✅ Uses RestTemplate with Spring Boot
- ✅ No controller/endpoint triggers the flow
- ✅ Uses JWT in Authorization header
- ✅ Executes on startup via CommandLineRunner

## How to Run

### Option 1: Using JAR
```bash
java -jar webhook-app.jar
```

### Option 2: Using Maven
```bash
mvn spring-boot:run
```

### Option 3: Simple Version (No Dependencies)
```bash
javac src/main/java/com/bajajfinserv/SimpleWebhookApp.java -d target/classes
java -cp target/classes com.bajajfinserv.SimpleWebhookApp
```

## Application Flow
1. Sends POST to generate webhook with regNo "REG12347"
2. Receives webhook URL and JWT accessToken
3. Determines Question 1 (regNo ends in 47 = odd)
4. Submits SQL solution with JWT token
5. Receives success confirmation

## Files
- `WebhookApplication.java` - Main Spring Boot application
- `WebhookService.java` - Service with RestTemplate implementation
- `SimpleWebhookApp.java` - Standalone version without dependencies
- `pom.xml` - Maven configuration
- `webhook-app.jar` - Executable JAR file