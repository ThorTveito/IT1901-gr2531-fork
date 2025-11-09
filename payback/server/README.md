# Server Module - REST API

Spring Boot REST API server for the PayBack application.

## Overview

The server module provides a RESTful API backend that handles business logic orchestration, data persistence, and client communication.

## Running the Server

### Prerequisites

- **Java 21+**
- **Maven 3.9+**

### Start the Server

From the `payback` directory:

```bash
cd payback
mvn clean install -DskipTests
cd server
mvn spring-boot:run
```

The server will start on **http://localhost:8080**

## Building

To build the server as a standalone JAR:

```bash
cd payback/server
mvn clean package
java -jar target/payback-server-0.0.1-SNAPSHOT.jar
```

## API Documentation

For detailed REST API documentation including all endpoints, request/response formats, and examples, see:

**[REST API Documentation](../../docs/release3/rest-api.md)**

**Quick Summary:**
- `GET /api/pools` - Get all pools
- `POST /api/pools` - Create new pool
- `GET /api/pools/{id}` - Get specific pool
- `PUT /api/pools/{id}` - Update pool
- `POST /api/pools/{id}/settle` - Settle and close pool

## Project Structure

```
server/
├── src/main/java/server/
│   ├── api/                    # REST controllers
│   ├── service/                # Business logic
│   ├── persistence/            # Data access layer
│   ├── config/                 # CORS and app configuration
│   └── RestServerApplication.java
├── data/
│   └── Active_pools.json       # Persistent storage
└── pom.xml
```

## Technology Stack

- **Spring Boot 3.3.4** - Application framework
- **Spring Web** - REST API support
- **Spring Validation** - Request validation
- **Core Module** - Business logic and domain models
- **Persistence Module** - JSON data storage