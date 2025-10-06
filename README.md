<img src="payback/ui/src/main/resources/ui/logo.jpg" alt="PayBack App Screenshot" width="600"/>

A **JavaFX-based application** for registering and sharing expenses in groups.  
The project is developed as part of **IT1901 – Informatics Project Work I** at NTNU.


## Open in Eclipse Che

Click the button below to open the project directly in NTNU’s Eclipse Che instance:

<a href="https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2531.git?new">
  <img src="https://www.eclipse.org/che/contribute.svg" alt="Open in Eclipse Che" width="220"/>
</a>

### Notes
- The project uses `devfile.yaml` to automatically configure the environment.  

## Build and Run the Application

Install dependencies and build the project:
```bash
mvn clean install
```
Run the application:
```bash
cd payback/ui
mvn javafx:run

# OR from root:
mvn -pl payback/ui javafx:run
```
Run tests:
```bash
mvn test
```
Generate reports for test coverage, Checkstyle, and SpotBugs:
```bash
mvn verify
```

## Repository Structure

```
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


## Architecture

The PayBack application implements a clean, modular architecture following **MVC (Model-View-Controller)** principles and three-tier layered architecture. The system is structured as a Maven multi-module project with clear separation of concerns across presentation, business logic, and data persistence layers.

### System Architecture Diagram

![Architecture Diagram](docs/release2/arcitechture-diagram.png)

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
