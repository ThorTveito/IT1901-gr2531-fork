# PayBack - Group Expense Sharing Application

<img src="payback/web-client/src/assets/logo.png" alt="PayBack App Screenshot" width="600"/>

An application for registering and sharing expenses in groups, available as both a **React web client** and a **JavaFX desktop client**.

The project is developed as part of **IT1901 – Informatics Project Work I** at NTNU, demonstrating modern Java development practices with clean architecture, comprehensive testing, and maintainable code design.

## Table of Contents

- [Quick Start](#quick-start)
  - [Open in Eclipse Che](#open-in-eclipse-che)
  - [Build and Run the Application](#build-and-run-the-application)
- [Repository Structure](#repository-structure)
- [Architecture](#architecture)
- [Documentation](#documentation)
- [Development](#development)
- [Quality Assurance](#quality-assurance)
- [Requirements and Dependencies](#requirements-and-dependencies)

## Quick Start

### Open in Eclipse Che

Click the button below to open the project directly in NTNU's Eclipse Che instance:

<a href="https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2531.git?new">
  <img src="https://www.eclipse.org/che/contribute.svg" alt="Open in Eclipse Che" width="220"/>
</a>

**Note:** The project uses `devfile.yaml` to automatically configure the environment. When running the web client in Eclipse Che, a `.env` file is required - see [web-client/README.md](payback/web-client/README.md#running-in-eclipse-che) for setup instructions.

### Build and Run the Application

PayBack offers two user interface options:

### Backend Server (Required for both UIs)

Both user interfaces require the Spring Boot REST API server to be running:

```bash
cd payback
mvn clean install -DskipTests
cd server
mvn spring-boot:run
```

The server will start on [http://localhost:8080](http://localhost:8080)

### User Interface Options

**Option 1: Web Client (React)** - Modern browser-based interface  
See [web-client/README.md](payback/web-client/README.md) for setup and run instructions

**Option 2: JavaFX Desktop Client** - Traditional desktop application  
See [ui/README.md](payback/ui/README.md) for setup and run instructions

## Repository Structure

```text
├── .github/                    # GitHub workflows
├── .vscode/                    # Editor/IDE settings
├── CONTRIBUTING.md             # Collaboration guidelines
├── devfile.yaml                # Eclipse Che configuration
├── docs/                       # Release documentation
│   ├── release1/
│   ├── release2/
│   └── release3/
├── payback/                    # Main project source code
│   ├── config/                 # Quality tools configuration
│   ├── core/                   # Business logic and domain models
│   ├── persistence/            # Data persistence layer (JSON)
│   ├── server/                 # Spring Boot REST API
│   ├── ui/                     # JavaFX desktop client
│   ├── web-client/             # React web client
│   ├── coverage/               # Aggregated test coverage reports
│   └── pom.xml                 # Main Maven configuration
└── README.md
```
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
        Settler["Settler Algorithm"]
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
    
    style Presentation fill:#e1f5ff
    style Application fill:#fff4e1
    style Business fill:#e8f5e9
    style Data fill:#f3e5f5
```

**Architecture Layers:**

1. **Presentation Layer**: 
   - React web client (browser-based, port 3000)
   - JavaFX desktop client (native application)
   - Both communicate via REST API

2. **Application Layer**: 
   - Spring Boot REST API server (port 8080)
   - REST controllers handle HTTP requests
   - Services orchestrate business logic

3. **Business Logic Layer**: 
   - Pure Java core module (no framework dependencies)
   - Domain models: Pool, User, Expense, Transaction
   - Settler algorithm for expense calculations

4. **Data Access Layer**: 
   - JSON-based persistence using Jackson
   - FileHandler manages serialization/deserialization
   - Data stored in `Active_pools.json`

**Key Design Patterns:**
- **RESTful API** - Resource-oriented endpoints with JSON communication
- **Dependency Inversion** - Core module has no knowledge of persistence or UI
- **MVC Pattern** - Clear separation in JavaFX UI
- **Component-Based** - React uses reusable components
- **Repository Pattern** - Data access abstraction in persistence layer


## Documentation

### Module Documentation
- **[Core Module](payback/core/README.md)** - Business logic and domain models
- **[Server Module](payback/server/README.md)** - Spring Boot REST API
- **[Web Client](payback/web-client/README.md)** - React frontend
- **[UI Module](payback/ui/README.md)** - JavaFX desktop client
- **[Persistence Module](payback/persistence/README.md)** - Data storage

### Project Documentation
- **[Release 1](docs/release1/)** - Initial project setup
- **[Release 2](docs/release2/)** - Advanced features and architecture
- **[Release 3](docs/release3/)** - Final release documentation
- **[Contributing Guidelines](CONTRIBUTING.md)** - Development workflows
- **[User Stories](payback/USER_STORIES.md)** - Feature requirements

## Development

### Setting Up Development Environment

1. **Prerequisites**
   - Java 21 or higher
   - Maven 3.9 or higher
   - Node.js 16 or higher
   - npm (comes with Node.js)
   - IDE with Java and TypeScript/React support (recommended: VS Code)

2. **Clone and Setup**
   ```bash
   git clone https://git.ntnu.no/IT1901-2025-groups/gr2531.git
   cd gr2531/payback
   mvn clean install
   cd web-client
   npm install
   ```

3. **IDE Configuration**
   - VS Code: Pre-configured settings in `.vscode/`
   - Eclipse Che: Use the "Open in Eclipse Che" button above
   - Other IDEs: Import as Maven project

### Development Workflow

1. **Create Feature Branch**: `git checkout -b feature/your-feature-name`
2. **Make Changes**: Write code, add tests, update documentation
3. **Quality Checks**: Run `mvn test` and `mvn verify`
4. **Commit and Push**: Use clear commit messages following the template in [CONTRIBUTING.md](CONTRIBUTING.md)

### Testing

- **244+ test cases** across all modules
- **Unit Tests**: Core business logic (JUnit 5)
- **Integration Tests**: REST API endpoints (Spring Boot Test)
- **UI Tests**: JavaFX (TestFX) and React (React Testing Library)
- **Coverage Reports**: Generated via JaCoCo and available in `coverage/` module
- **Quality Tools**: Checkstyle, SpotBugs, and JaCoCo run on `mvn verify`

## Quality Assurance

### Automated Quality Tools

- **Checkstyle**: Enforces Google Java Style Guide
- **SpotBugs**: Static analysis for bug detection
- **JaCoCo**: Test coverage reporting
- **GitHub Actions**: CI/CD pipeline running all quality checks

### Quality Metrics

- **High test coverage** across all modules
- **Zero Checkstyle violations** on main branch
- **Clean SpotBugs reports**
- **Comprehensive documentation**

Run quality checks locally:
```bash
mvn verify  # Runs tests, Checkstyle, SpotBugs, and JaCoCo
```


## Requirements and Dependencies

### Backend Requirements
- **Java**: 21+  
- **Maven**: 3.9+  
- **Spring Boot**: 3.x

### Frontend Requirements
- **Node.js**: 16+
- **npm**: 8+ (comes with Node.js)
- **React**: 19.x
- **TypeScript**: 4.9+

### Key Dependencies

#### Backend (Maven)
- `org.springframework.boot:spring-boot-starter-web` - REST API framework
- `org.springframework.boot:spring-boot-starter-test` - Testing framework
- `com.fasterxml.jackson.core:jackson-databind` - JSON processing
- `org.junit.jupiter:junit-jupiter:5.12.2` - Unit testing

#### Frontend (npm)
- `react` & `react-dom` - UI framework
- `react-router-dom` - Client-side routing
- `typescript` - Type-safe JavaScript
- `lucide-react` - Icon library
- `@testing-library/react` - Component testing
- `dotenv` - Environment configuration  

### Maven Plugins
The project uses Maven multi-module structure with:
- **core**: Contains business logic without any framework dependencies
- **persistence**: Handles JSON-based data storage
- **server**: Spring Boot REST API server
- **web-client**: React TypeScript frontend (uses npm for dependencies)

Maven plugins used:
- `org.springframework.boot:spring-boot-maven-plugin` - Spring Boot packaging
- `com.github.spotbugs:spotbugs-maven-plugin:4.9.3.0` - Static code analysis
- `org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0` - Code style enforcement
- `org.jacoco:jacoco-maven-plugin` - Code coverage reporting  
