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

## Testing

Run UI module tests:
```bash
mvn test -pl ui
```

Run the application:
```bash
cd ui
mvn javafx:run
```

## Current Test Coverage

- **Line Coverage:** Comprehensive UI interaction testing
- **Branch Coverage:** Navigation and user flow testing  
- **Total Test Cases:** 155 tests across 6 test classes (92.3% passing)
- **Note:** Some test failures related to UI component detection are being addressed

**Note:** UI module test coverage needs improvement to meet the 90% target.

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