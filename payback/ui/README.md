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

**Prerequisites:** Ensure the backend REST API server is running. See [Backend Server Setup](../../README.md#backend-server-required-for-both-uis) in the root README.

Navigate to the UI module and run:
```bash
cd payback/ui
mvn javafx:run
```

The JavaFX desktop window will launch automatically.

## Testing

Run UI module tests:
```bash
cd payback/ui
mvn test
```

## Current Test Coverage
- **Line Coverage:** Comprehensive UI interaction testing (75.3%)
- **Branch Coverage:** Navigation and user flow testing (64.7%)
- **Total Test Cases:** 155 tests across 7 test classes (92.3% passing)
- **Note:** UI module test coverage needs some improvement to meet the 90% target

**Test Classes:**
- ActivePoolsControllerTest (28 tests)
- AppControllerFxTest (7 tests)
- MainViewControllerTest (26 tests)
- NewPoolControllerTest (21 tests)
- PoolDetailsControllerTest (36 tests)
- AppInfoControllerTest (21 tests)
- NavigationServiceTest (16 tests)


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