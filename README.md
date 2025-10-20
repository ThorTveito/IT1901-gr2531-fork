# PayBack - Group Expense Sharing Application

<img src="payback/ui/src/main/resources/ui/logo.jpg" alt="PayBack App Screenshot" width="600"/>

A **JavaFX-based application** for registering and sharing expenses in groups. PayBack simplifies the process of tracking shared expenses and calculating who owes what, making it perfect for trips, shared living situations, or group activities.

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

## Project Overview

PayBack is a comprehensive expense-sharing solution that allows groups to:

- **Create and manage expense pools** for different groups or events
- **Add expenses** with details about who paid and who should contribute
- **Track balances** and see who owes money to whom
- **Calculate settlements** to minimize the number of transactions needed
- **Persist data** across sessions with JSON-based storage

The application features a clean, intuitive JavaFX interface and follows modern software engineering principles including modular design, comprehensive testing, and automated quality checks.

## Features

### Core Functionality

- **Expense Pool Management**: Create named pools for different groups, trips, or shared living situations
  - *Example*: Create separate pools for "Ski Trip 2024", "Apartment Rent", and "Grocery Shopping"
  
- **User Management**: Add participants to pools with unique identification
  - *Example*: Add roommates "Alice", "Bob", and "Charlie" to the "Apartment Rent" pool
  
- **Expense Tracking**: Record expenses with customizable descriptions, amounts, and participant splits
  - *Example*: Record "Dinner at Restaurant" expense of $120 paid by Alice, split among Alice, Bob, and Charlie
  
- **Balance Calculation**: Automatic calculation of who owes what to whom
  - *Example*: After multiple expenses, system shows "Bob owes Alice $45" and "Charlie owes Alice $30"
  
- **Settlement Optimization**: Smart algorithms to minimize the number of required transactions
  - *Example*: Instead of multiple payments, system suggests "Bob pays Alice $15, Charlie pays Bob $30"
  
- **Data Persistence**: Reliable JSON-based storage that preserves data between sessions
  - *Example*: Close application, reopen later, and all pools and expenses are exactly as you left them

### User Interface

- **Intuitive Design**: Clean, modern JavaFX interface following Material Design principles
- **Real-time Updates**: Instant feedback on expense additions and balance changes
  - *Example*: Add new expense and immediately see updated balances without manual refresh
- **Visual Clarity**: Clear display of balances, debts, and settlement recommendations
  - *Example*: Color-coded balance indicators (green for credit, red for debt) and settlement suggestions
- **Responsive Layout**: Optimized for various screen sizes and resolutions

### Technical Features

- **Modular Architecture**: Clean separation between UI and business logic
- **Comprehensive Testing**: 77/78 tests passing with high code coverage
- **Quality Assurance**: Integrated Checkstyle and SpotBugs analysis
- **Development Tools**: Eclipse Che integration and VS Code configuration

## Quick Start


## Open in Eclipse Che

Click the button below to open the project directly in NTNU’s Eclipse Che instance:

<a href="https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2531.git?new">
  <img src="https://www.eclipse.org/che/contribute.svg" alt="Open in Eclipse Che" width="220"/>
</a>

### Notes

- The project uses `devfile.yaml` to automatically configure the environment.

## Build and Run the Application

# Running the Payback Project in Eclipse Che

## 1. Set up the environment variables
Navigate to the `web-client` folder.  
Create a new file named `.env`.  
Add the following line to the `.env` file:

```REACT_APP_API_BASE_URL=https://<your-email>-payback-app-bruj-8080-tcp.che.stud.ntnu.no```

> **Note:** Replace `<your-email>` with your own NTNU email username. This URL is easily obtained from running the server. Also make sure it is a HTTPS link.

## 2. Build the project
Navigate to the top-level `payback` folder:

```cd payback```

Build the project using Maven:

```mvn clean install```

## 3. Running the backend server
Navigate to the server folder:

```cd server```

Run the server using Maven:

```mvn spring-boot:run```

> You can copy the server url and put it into the `.env` file.

## 4. Running the web client
Open a new terminal and navigate to the web client folder:

cd web-client

Start the React app:

```npm start```

## Repository Structure

```text
├── .github/                # GitHub workflows
├── .vscode/                # Editor/IDE settings for team consistency
├── docs/                   # Documentation (release notes, ai-tools.md, etc.)
│   └── release1/               # First release docs
│   └── release2/               # Second release docs
├── payback/                # Main project source code
│   ├── core/                   # Core logic module
│   │   ├── src/main/java/core/     # Business logic and entities
│   │   └── src/test/java/          # Unit tests
│   ├── ui/                     # User interface module  
│   │   ├── src/main/java/ui/       # JavaFX controllers
│   │   ├── src/main/resources/     # FXML files and resources
│   │   └── src/test/java/          # UI tests
│   ├── config/                 # Configuration files
│   │   ├── checkstyle/             # Checkstyle configuration
│   │   └── spotbugs/               # SpotBugs configuration
│   └── pom.xml                 # Main Maven configuration
├── javafx-template/            # Single module JavaFX starter template
│   ├── src/                        # Example JavaFX project structure
│   └── pom.xml
├── packages-template/          # Multi-package JavaFX starter template
│   ├── src/                        # Example JavaFX project structure
│   └── pom.xml
├── .gitignore
├── CONTRIBUTING.md           # Collaboration guidelines
├── devfile.yaml              # Eclipse Che configuration
└── README.md                 # Root-level README (project overview, structure, setup)
```

## Documentation

Comprehensive documentation is available throughout the project:

### Release Documentation
- **[Release 1 Documentation](docs/release1/)** - Initial project setup and basic functionality
- **[Release 2 Documentation](docs/release2/)** - Advanced features, architecture diagrams, and testing
- **[Architecture Diagram](docs/release2/architecture-diagram.png)** - Visual system overview

### Code Documentation
- **[Core Module README](payback/core/README.md)** - Business logic and domain models
- **[UI Module README](payback/ui/README.md)** - JavaFX interface and controllers
- **[Contributing Guidelines](CONTRIBUTING.md)** - Development workflows and standards

### Technical Documentation
- **[AI Tools Usage](docs/release1/ai-tools.md)** - Documentation of AI assistance in development
- **Quality Reports** - Generated via `mvn verify` (Checkstyle, SpotBugs, test coverage)

## Development

### Setting Up Development Environment

1. **Prerequisites**
   - Java 21 or higher
   - Maven 3.9 or higher
   - IDE with JavaFX support (recommended: VS Code, IntelliJ IDEA, or Eclipse)

2. **Clone and Setup**
   ```bash
   git clone https://git.ntnu.no/IT1901-2025-groups/gr2531.git
   cd gr2531
   mvn clean install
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

- **Unit Tests**: 232/244 tests passing (95.1% success rate)
- **UI Tests**: TestFX integration for JavaFX components
- **Coverage Reports**: Generated via JaCoCo plugin
- **Quality Analysis**: Checkstyle and SpotBugs integration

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

The PayBack application implements a clean, modular architecture following **MVC (Model-View-Controller)** principles and three-tier layered architecture. The system is structured as a Maven multi-module project with clear separation of concerns across presentation, business logic, and data persistence layers.

### System Architecture Diagram

![Architecture Diagram](docs/release2/architecture-diagram.png)

*The diagram above shows the complete class structure and relationships within the PayBack application, illustrating the clean separation between UI, Core, and Persistence modules.*

## Architecture Overview

### **Three-Tier Layered Architecture**

The application follows a strict **three-tier architecture** with clear module boundaries:

#### **1. Presentation Layer (UI Module)**
- **Purpose**: Manages user interface and user interactions
- **Technology**: JavaFX with FXML for declarative UI design
- **Components**:
  - **App**: Application entry point that initializes the JavaFX environment
  - **NavigationService**: Singleton service managing view transitions and controller lifecycle
  - **Controllers**: Specialized controllers for each screen following MVC pattern
    - `MainViewController`: Main menu navigation
    - `NewPoolController`: Pool creation workflow
    - `ActivePoolsController`: Active pools display and management
    - `PoolDetailsController`: Individual pool management and expense tracking
    - `AppInfoController`: Application information display

#### **2. Business Logic Layer (Core Module)**
- **Purpose**: Contains all domain models, business rules, and core functionality
- **Design**: Pure Java with no external framework dependencies


#### **3. Data Access Layer (Persistence Module)**
- **Purpose**: Handles data persistence and storage operations
- **Technology**: JSON-based file storage using Jackson ObjectMapper

### Key Architecture Patterns

#### **1. Model-View-Controller (MVC)**
- **Model**: Core domain entities (Pool, User, Expense, Transaction)
- **View**: FXML file defining the user interface layout
- **Controller**: JavaFX controllers handling user interactions and coordinating between view and model

#### **2. Dependency Inversion**
- UI module depends on Core module abstractions
- Core module has no knowledge of UI implementation
- Enables easy testing and potential UI framework changes

#### **3. Single Responsibility Principle**
- Each controller handles one specific screen/workflow
- Domain entities encapsulate their own business rules
- FileHandler is solely responsible for persistence operations

## Benefits of This Architecture

### **1. Separation of Concerns**
- Clear boundaries between presentation, business logic, and data access
- Each module has a single, well-defined responsibility

### **2. Testability**
- Core module can be tested independently without UI framework
- Controllers can be tested with mock NavigationService
- FileHandler operations can be tested with temporary files

### **3. Maintainability**
- Changes to UI don't affect business logic
- Business rules are centralized in domain models
- Data storage format changes isolated to persistence layer

### **4. Scalability**
- New screens can be added by creating new controllers
- Business logic extensions contained within domain models
- Alternative persistence implementations easily substitutable


## Requirements and Dependencies

- **Java**: 21+  
- **Maven**: 3.9+  
- **JavaFX**: 22.0.2  

### Dependencies

- `org.openjfx:javafx-controls:22.0.2`  
- `org.openjfx:javafx-fxml:22.0.2`  
- `org.junit.jupiter:junit-jupiter:5.12.2`  
- `org.testfx:testfx-junit5:4.0.18`  

### Maven Plugins
The project uses Maven multi-module structure with:
- **core**: Contains business logic without UI dependencies
- **ui**: JavaFX user interface that depends

- `org.openjfx:javafx-maven-plugin:0.0.8`  
- `com.github.spotbugs:spotbugs-maven-plugin:4.9.3.0`  
- `org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0`  
