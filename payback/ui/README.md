# UI Module

JavaFX user interface for the PayBack expense sharing application.

## Contents

- **Controllers**: FXML controllers for each screen
- **Resources**: FXML files, CSS stylesheets, and assets
- **Testing**: UI integration tests with TestFX

## Key Controllers

- `App.java` - Main application entry point
- `AppController.java` - Main application window controller
- `ActivePoolsController.java` - Pool listing and management
- `PoolDetailsController.java` - Individual pool details and expense management
- `NewPoolController.java` - Pool creation wizard
- `AppInfoController.java` - Application information dialog

## FXML Resources

- `Payback.fxml` - Main application layout
- `styles.css` - Application styling
- `logo.jpg` - Application logo and branding

## Architecture

The UI module implements the MVC pattern:
- **Views**: FXML files define the user interface layout
- **Controllers**: Handle user interactions and coordinate with core logic
- **Models**: Core entities from the core module

## Running the Application

**Prerequisites:** Ensure the backend REST API server is running. See [Backend Server Setup](../../README.md#backend-server) in the root README.

Navigate to the UI module and run:
```bash
cd payback/ui
mvn javafx:run
```

The JavaFX desktop window will launch automatically.

## Building Native Installer

To create a native application with embedded JRE:

```bash
cd payback/ui
mvn clean package -DskipTests jpackage:jpackage
```

The installer will be created in `target/installer/Payback/`

## Testing

```bash
cd payback/ui
mvn test
```

## Dependencies

- JavaFX 22.0.2 (UI framework)
- TestFX 4.0.18 (UI testing)
- Core module (business logic)
- JUnit 5 (Testing framework)

## JavaFX Configuration

The module uses Java module system with proper JavaFX integration:
- Module descriptor: `module-info.java`
- JavaFX Maven plugin for execution
- Proper module exports and opens declarations