# Payback - the settlement app

Split expenses among groups. Create pools, add users, track expenses, and calculate settlements.

## Architecture

The PayBack application implements a **three-tier client-server architecture** with clean separation between presentation, business logic, and data persistence.

### System Architecture

```mermaid
graph TB
    subgraph Presentation["Presentation Layer"]
        WebClient["React Web Client<br/>(TypeScript)"]
        JavaFXClient["JavaFX Desktop Client<br/>(Java)"]
    end
    
    subgraph Application["Application Layer"]
        API["Spring Boot REST API<br/>(Port 8080)"]
        Controllers["REST Controllers"]
        Services["Business Services"]
    end
    
    subgraph Business["Business Logic Layer"]
        Core["Core Module<br/>(Framework-free Java)"]
        Pool["Pool"]
        User["User"]
        Expense["Expense"]
        Transaction["Transaction"]
        Settler["Settler"]
    end
    
    subgraph Data["Data Access Layer"]
        Persistence["Persistence Module"]
        FileHandler["FileHandler<br/>(Jackson)"]
        Storage[("JSON Storage<br/>Active_pools.json")]
    end
    
    WebClient -->|HTTP/JSON| API
    JavaFXClient -->|HTTP/JSON| API
    API --> Controllers
    Controllers --> Services
    Services --> Core
    Core --> Pool
    Core --> User
    Core --> Expense
    Core --> Transaction
    Core --> Settler
    Services --> Persistence
    Persistence --> FileHandler
    FileHandler --> Storage
    
    style Presentation fill:#e1f5ff,color:#000000
    style Application fill:#fff4e1,color:#000000
    style Business fill:#e8f5e9,color:#000000
    style Data fill:#f3e5f5,color:#000000
```

**Architecture Layers:**

1. **Presentation Layer**: React web client (port 3000) and JavaFX desktop client
2. **Application Layer**: Spring Boot REST API server (port 8080)
3. **Business Logic Layer**: Pure Java core module with domain models
4. **Data Access Layer**: JSON-based persistence using Jackson

### Additional Architecture Documentation

- [Package Diagram](../docs/release3/packageDiagram.md) - Module dependencies
- [Class Diagram](../docs/release3/classDiagram.md) - Core domain models
- [Sequence Diagram](../docs/release3/sequenceDiagram.md) - REST API flow

## Documentation

- [User Stories](USER_STORIES.md) - Requirements and personas
- [REST API](../docs/release3/rest-api.md) - Endpoint documentation
- [Persistence](../docs/release3/persistence.md) - Data storage strategy
- [Code Quality](../docs/release3/code-quality.md) - Testing standards
- [Workflow](../docs/release3/workflow.md) - Git and branching
- [Teamwork](../docs/release3/teamwork.md) - Team collaboration
- [AI Tools](../docs/release3/ai-tools.md) - AI assistance usage

## Project Structure

- **[Core](core/)** - Business logic and domain models
- **[Persistence](persistence/)** - JSON data storage
- **[Server](server/)** - Spring Boot REST API
- **[UI](ui/)** - JavaFX desktop client
- **[Web Client](web-client/)** - React web interface
- **[Config](config/)** - Quality tool configuration

## Running

### Backend Server (Required)

```bash
cd payback
mvn clean install -DskipTests
cd server
mvn spring-boot:run
```

Server runs on `http://localhost:8080`

### JavaFX Desktop UI

```bash
cd payback/ui
mvn javafx:run
```

### React Web Client

See [web-client/README.md](web-client/README.md)

## Building for Production

### Native Installer (JavaFX)

```bash
cd payback/ui
mvn clean package -DskipTests jpackage:jpackage
```

Installer created in `ui/target/installer/Payback/`

### Web Client Build

```bash
cd payback/web-client
npm run build
```

Build artifacts in `web-client/build/`

### Server JAR

```bash
cd payback/server
mvn clean package
java -jar target/payback-server-0.0.1-SNAPSHOT.jar
```

### Running tests

```bash
cd payback
mvn verify
```

Runs and generates the JaCoCo test coverage report in `payback\coverage\target\site\jacoco-aggregate`
