##  Open in Eclipse Che

You can open and work with this project directly in [Eclipse Che](https://www.eclipse.org/che/), NTNU’s cloud IDE.  
Click the badge below to launch the workspace:

<a href="https://che.stud.ntnu.no/#https://git.ntnu.no/IT1901-2025-groups/gr2531.git">
  <img src="https://www.eclipse.org/che/contribute.svg" alt="Open in Eclipse Che" width="200"/>
</a>

### Notes
- The workspace will automatically use the provided `devfile.yaml` to configure the environment.
- You may need a **GitHub/GitLab personal access token (PAT)** if Che prompts you for authentication when cloning.
- Remember to **commit and push** your changes back to the repository to avoid losing work.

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