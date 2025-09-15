[open in Eclipse Che](https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-dev/javafx-template?new)

# Expense Sharing Application

A JavaFX-based application for sharing expenses between users in groups.

## Project Structure

```
├── modules-template/         # Main project (see modules-template/README.md)
│   |── core/                 # Core logic module
│   │   ├── src/main/java/core/   # Business logic and entities
│   │   └── src/test/java/        # Unit tests
│   ├── ui/                   # User interface module  
│   │   ├── src/main/java/ui/     # JavaFX controllers
│   │   ├── src/main/resources/   # FXML files and resources
│   │   └── src/test/java/        # UI tests
│   ├── config/               # Configuration files
│   │   ├── checkstyle/       # Checkstyle configuration
│   │   └── spotbugs/         # SpotBugs configuration
│   └── pom.xml               # Main Maven configuration
├── javafx-template/          # Single module JavaFX template
├── packages-template/        # Multi-package JavaFX template
└── README.md                 # This file
```

**For more detailed documentation and user stories, see [modules-template/README.md](modules-template/README.md)**

## Technical Specifications

### Versions
- **Java**: 23+
- **Maven**: 3.9+  
- **JavaFX**: 21

### Main Dependencies
- **org.openjfx:javafx-controls**: 21
- **org.openjfx:javafx-fxml**: 21
- **org.junit.jupiter:junit-jupiter**: 5.10.0
- **org.testfx:testfx-junit5**: 4.0.18

### Maven Plugins
- **org.openjfx:javafx-maven-plugin**: 0.0.8
- **com.github.spotbugs:spotbugs-maven-plugin**: 4.8.1.0
- **org.apache.maven.plugins:maven-checkstyle-plugin**: 3.3.1

The project uses Maven multi-module structure with:
- **core**: Contains business logic without UI dependencies
- **ui**: JavaFX user interface that depends
=======
# 💸 Expense Sharing Application

A **JavaFX-based application** for registering and sharing expenses in groups.  
The project is developed as part of **IT1901 – Informatics Project Work I** at NTNU.


## 🚀 Open in Eclipse Che

Click the button below to open the project directly in NTNU’s Eclipse Che instance:

<a href="https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2531.git">
  <img src="https://www.eclipse.org/che/contribute.svg" alt="Open in Eclipse Che" width="220"/>
</a>

### Notes
- The project uses `devfile.yaml` to automatically configure the environment.  
- You may be asked to use a **GitHub/GitLab personal access token (PAT)** when cloning.  
- Remember to **commit and push** changes back to the repository.  


## 📂 Repository Structure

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


## ⚙️ Requirements and Dependencies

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


## ▶️ Build and Run the Application

Install dependencies and build the project:
```bash
mvn clean install
```
Run the application:
```bash
mvn javafx:run
```
Run tests:
```bash
mvn test
```
Generate reports for test coverage, Checkstyle, and SpotBugs:
```bash
mvn verify
```