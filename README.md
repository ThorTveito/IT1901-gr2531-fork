# PayBack - Group Expense Sharing Application

<img src="payback/web-client/src/assets/logo.png" alt="PayBack App Screenshot" width="600"/>

A **React-based web application** for registering and sharing expenses in groups.

The project is developed as part of **IT1901 – Informatics Project Work I** at NTNU, demonstrating modern Java development practices with clean architecture, comprehensive testing, and maintainable code design.

## Table of Contents

- [Project Overview](#project-overview)
- [Quick Start](#quick-start)
  - [Open in Eclipse Che](#open-in-eclipse-che)
  - [Build and Run the Application](#build-and-run-the-application)
- [Features](#features)
- [Repository Structure](#repository-structure)
- [Architecture](#architecture)
- [Requirements and Dependencies](#requirements-and-dependencies)
- [Documentation](#documentation)
- [Development](#development)
- [Quality Assurance](#quality-assurance)

## Quick Start


## Open in Eclipse Che

Click the button below to open the project directly in NTNU’s Eclipse Che instance:

<a href="https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2531.git?new">
  <img src="https://www.eclipse.org/che/contribute.svg" alt="Open in Eclipse Che" width="220"/>
</a>

### Notes

- The project uses `devfile.yaml` to automatically configure the environment.

- When running the web client (React) in Eclipse Che, a `.env` file needs to be configured. See [web-client/README.md](payback/web-client/README.md#running-in-eclipse-che) for detailed Eclipse Che setup instructions.

## Build and Run the Application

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
├── docs/                       # Documentation
│   ├── release1/               # First release docs
│   └── release2/               # Second release docs
│   └── release3/               # Third release docs
├── payback/                    # Main project source code
│   ├── config/                 # Configuration files
│   │   ├── checkstyle/         # Checkstyle configuration
│   │   └── spotbugs/           # SpotBugs configuration
│   ├── core/                   # Core logic module
│   │   ├── pom.xml
│   │   ├── README.md
│   │   └── src/
│   │       ├── main/java/core/     # Business logic and entities
│   │       └── test/java/          # Unit tests
│   ├── coverage/               # Coverage reports
│   │   ├── pom.xml
│   │   └── target/
│   ├── docs/                   # Module-specific documentation
│   │   └── images/
│   ├── persistence/            # Persistence module
│   │   ├── pom.xml
│   │   ├── README.md
│   │   └── src/
│   ├── server/                 # Backend server module
│   │   ├── data/
│   │   ├── pom.xml
│   │   └── src/
│   ├── ui/                     # JavaFX desktop client
│   │   ├── pom.xml
│   │   ├── README.md
│   │   └── src/
│   │       ├── main/java/ui/       # JavaFX controllers
│   │       ├── main/resources/     # FXML files and resources
│   │       └── test/java/          # UI tests
│   ├── web-client/             # React web client
│   │   ├── node/               # Node binaries
│   │   ├── node_modules/
│   │   ├── package.json
│   │   ├── pom.xml
│   │   ├── public/
│   │   ├── README.md
│   │   ├── src/
│   │   │   ├── App.tsx
│   │   │   ├── components/
│   │   │   ├── hooks/
│   │   │   ├── pages/
│   │   │   ├── services/
│   │   │   └── styles/
│   │   └── tsconfig.json
│   ├── pom.xml                 # Main Maven configuration
│   ├── README.md
│   └── USER_STORIES.md
├── README.md                   # Root-level README
└── .gitignore
```
## Documentation

Comprehensive documentation is available throughout the project:

### Release Documentation
- **[Release 1 Documentation](docs/release1/)** - Initial project setup and basic functionality
- **[Release 2 Documentation](docs/release2/)** - Advanced features, architecture diagrams, and testing
- **[Architecture Diagram](docs/release2/architecture-diagram.png)** - Visual system overview

### Code Documentation
- **[Core Module README](payback/core/README.md)** - Business logic and domain models
- **[Server Module README](payback/server/README.md)** - Spring Boot REST API
- **[Web Client README](payback/web-client/README.md)** - React frontend application
- **[Contributing Guidelines](CONTRIBUTING.md)** - Development workflows and standards

### Technical Documentation
- **[AI Tools Usage](docs/release1/ai-tools.md)** - Documentation of AI assistance in development
- **Quality Reports** - Generated via `mvn verify` (Checkstyle, SpotBugs, test coverage)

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

1. **Create Feature Branch**
   ```bash
   git checkout -b feature/your-feature-name
   ```
   *Example*: `git checkout -b feature/expense-splitting-algorithm`

2. **Make Changes**
   - Write code following project conventions
   - Add/update tests for new functionality
   - Update documentation as needed
   *Example*: Implement new expense splitting feature, add unit tests in `ExpenseTest.java`, update `README.md`

3. **Quality Checks**
   ```bash
   mvn test                # Run all tests
   mvn verify              # Run tests + quality analysis
   ```
   *Example*: Ensure all 244 tests pass and no new Checkstyle violations

4. **Commit and Push**
   ```bash
   git add .
   git commit -m "Description of changes"
   git push origin feature/your-feature-name
   ```
   *Example*: `git commit -m "Add expense splitting algorithm with equal distribution"`

### Testing Strategy

- **Unit Tests**: Comprehensive test coverage for backend modules
- **Integration Tests**: API endpoint testing with Spring Boot Test
- **React Tests**: Component testing with React Testing Library
- **Coverage Reports**: Generated via JaCoCo plugin for backend
- **Quality Analysis**: Checkstyle and SpotBugs integration for Java code

## Quality Assurance

The project maintains high code quality through automated tools and practices:

### Automated Quality Checks

- **Checkstyle**: Enforces coding standards and style consistency
- **SpotBugs**: Identifies potential bugs and code issues
- **JaCoCo**: Generates test coverage reports
- **Maven Verify**: Runs all quality checks in CI/CD pipeline

### Code Quality Metrics

- **Test Coverage**: High coverage across core business logic
- **Code Style**: Consistent formatting and naming conventions
- **Documentation**: Comprehensive inline and external documentation
- **Architecture**: Clean separation of concerns and modular design

## Architecture

The PayBack application implements a modern **client-server architecture** with a React frontend and Spring Boot REST API backend. The system follows clean architecture principles with clear separation between presentation, business logic, and data persistence layers.

### System Architecture Diagram

![Architecture Diagram](docs/release2/architecture-diagram.png)

*The diagram above shows the complete class structure and relationships within the PayBack application, illustrating the clean separation between UI, Core, and Persistence modules.*

## Architecture Overview

### **Three-Tier Layered Architecture**

The application follows a **three-tier client-server architecture**:

#### **1. Presentation Layer (React Web Client)**
- **Purpose**: Modern, responsive user interface for web browsers
- **Technology**: React with TypeScript, React Router for navigation
- **Components**:
  - **Pages**: HomePage, NewPoolPage, ActivePoolsPage, PoolDetailsPage, PoolHistoryPage
  - **Components**: Reusable UI components (MainCard, PoolCard, ExpenseForm, etc.)
  - **Services**: API service layer for backend communication
  - **Hooks**: Custom React hooks for state management and data fetching
  - **Routing**: React Router DOM for client-side navigation

#### **2. Application Layer (Spring Boot REST API)**
- **Purpose**: RESTful API server handling HTTP requests and business orchestration
- **Technology**: Spring Boot, Spring Web
- **Components**:
  - **Controllers**: REST endpoints for pool, user, and expense management
  - **Services**: Business logic orchestration and validation
  - **DTOs**: Data Transfer Objects for API requests/responses
  - **Exception Handling**: Centralized error handling and validation

#### **3. Business Logic Layer (Core Module)**
- **Purpose**: Contains all domain models, business rules, and core functionality
- **Design**: Pure Java with no external framework dependencies
- **Domain Models**:
  - **Pool**: Represents an expense sharing group
  - **User**: Participant in a pool
  - **Expense**: Individual expense records
  - **Transaction**: Calculated settlements between users

#### **4. Data Access Layer (Persistence Module)**
- **Purpose**: Handles data persistence and storage operations
- **Technology**: JSON-based file storage using Jackson ObjectMapper
- **Components**:
  - **FileHandler**: JSON serialization/deserialization
  - **Data Models**: Persistent representations of domain entities

### Key Architecture Patterns

#### **1. RESTful API Design**
- **Resource-oriented**: Endpoints organized around business entities (pools, users, expenses)
- **HTTP Methods**: Proper use of GET, POST, PUT, DELETE for CRUD operations
- **JSON Communication**: Standardized data format between client and server
- **Stateless**: Each request contains all necessary information

#### **2. Component-Based UI**
- **React Components**: Reusable, composable UI building blocks
- **State Management**: React hooks (useState, useEffect, custom hooks)
- **Client-Side Routing**: React Router for single-page application experience
- **Service Layer**: Centralized API communication logic

#### **3. Dependency Inversion**
- Web client depends on REST API contracts
- Server module depends on Core module abstractions
- Core module has no knowledge of persistence or presentation implementation
- Enables easy testing and potential technology changes

#### **4. Single Responsibility Principle**
- Each React component handles a specific UI concern
- Each REST controller handles a specific resource
- Domain entities encapsulate their own business rules
- FileHandler is solely responsible for persistence operations

## Benefits of This Architecture

### **1. Separation of Concerns**
- Clear boundaries between frontend, backend API, business logic, and data access
- Each layer has a single, well-defined responsibility
- Frontend and backend can be developed and deployed independently

### **2. Testability**
- Core module can be tested independently without any framework dependencies
- REST API can be tested with integration tests
- React components can be tested with React Testing Library
- Persistence operations can be tested with temporary files

### **3. Maintainability**
- Changes to UI don't affect business logic or backend
- Business rules are centralized in domain models
- API changes can be versioned and evolved independently
- Data storage format changes isolated to persistence layer

### **4. Scalability**
- Frontend can be deployed to CDN for better performance
- Backend can be scaled horizontally behind a load balancer
- New features can be added without affecting existing functionality
- Alternative persistence implementations easily substitutable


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
