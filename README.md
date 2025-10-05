<img src="modules-template/ui/src/main/resources/ui/logo.jpg" alt="PayBack App Screenshot" width="600"/>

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
cd ui
mvn javafx:run

# OR from root:
mvn -pl ui javafx:run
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
├── modules-template/       # Main project source code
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

This repository contains several templates, but **the actual coding project is located in the folder:** `modules-template/`

## Architecture

The PayBack application implements a clean, modular architecture following **MVC (Model-View-Controller)** principle. The system is structured as a Maven multi-module project with clear separation between presentation and business logic layers.

### System Architecture Diagram

![Architecture Diagram](docs/release2/arcitechture-diagram.png)

*The diagram above shows the complete class structure and relationships within the PayBack application, illustrating the clean separation between UI and Core modules.*

### Architecture Overview

#### **Layered Architecture Design**
The application follows a **three-tier architecture**:

1. **Presentation Layer** (UI Module) - JavaFX-based user interface
2. **Business Logic Layer** (Core Module) - Domain models and business rules  
3. **Data Access Layer** (Core Module) - JSON-based persistence

#### **Module Structure**

**UI Module (`modules-ui`)**
- **Purpose**: Handles all user interactions and visual presentation
- **Framework**: JavaFX with FXML for declarative UI design
- **Pattern**: MVC with specialized controllers for each screen
- **Dependencies**: Depends on Core module for business logic

**Key Components:**
- `App.java` - Application entry point and JavaFX stage management
- `AppController.java` - Main controller acting as navigation router
- `NewPoolController.java` - Manages pool creation workflow and participant addition
- `ActivePoolsController.java` - Displays and manages list of active expense pools
- `PoolDetailsController.java` - Handles individual pool details, expense management, and settlement calculations

**Core Module (`modules-core`)**
- **Purpose**: Contains all business logic, domain models, and data persistence
- **Design**: Pure Java with no UI framework dependencies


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


## Requirements and Dependencies

- **Java**: 23+  
- **Maven**: 3.9+  
- **JavaFX**: 23.0.1  

### Dependencies

- `org.openjfx:javafx-controls:23.0.1`  
- `org.openjfx:javafx-fxml:23.0.1`  
- `org.junit.jupiter:junit-jupiter:5.12.2`  
- `org.testfx:testfx-junit5:4.0.18`  

### Maven Plugins
The project uses Maven multi-module structure with:
- **core**: Contains business logic without UI dependencies
- **ui**: JavaFX user interface that depends

- `org.openjfx:javafx-maven-plugin:0.0.8`  
- `com.github.spotbugs:spotbugs-maven-plugin:4.9.3.0`  
- `org.apache.maven.plugins:maven-checkstyle-plugin:3.6.0`  
