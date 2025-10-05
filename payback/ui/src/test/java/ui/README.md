# UI Tests for the PayBack Application

This folder contains JavaFX user interface tests using TestFX framework for comprehensive UI testing.

## Current Test Coverage

The UI test suite includes:

### Test Classes
- **`ActivePoolsControllerTests.java`** - Tests pool listing and management interface (3 test cases)
- **`AppControllerFxTest.java`** - Tests main application workflow with TestFX (5 test cases)

### What is Tested

**ActivePoolsController Tests:**
- Pool creation and display functionality
- User interface navigation
- Pool selection and management

**AppControllerFx Tests:**
- Application startup and initialization
- Main window functionality  
- User interaction workflows
- Component state validation

## Testing Framework

- **Framework**: TestFX 4.0.18 for JavaFX UI testing
- **Base Framework**: JUnit 5 (Jupiter)
- **Coverage**: JaCoCo integration for UI test coverage measurement
- **Headless Support**: Configured for CI/CD environments

## Running the Tests

```bash
# Run all UI tests
mvn test -pl ui

# Run specific test class
mvn test -pl ui -Dtest=ActivePoolsControllerTests

# Run with coverage report
mvn test jacoco:report -pl ui
```

## Current Coverage Status

- **Line Coverage**: 43.2%
- **Branch Coverage**: 17.1%
- **Target Coverage**: 90%+ (requires significant improvement)

## Future Test Enhancements

The UI test suite needs expansion to meet coverage targets:

1. **Additional Controller Tests**
   - `PoolDetailsController` comprehensive testing
   - `NewPoolController` form validation testing
   - `AppInfoController` dialog testing

2. **User Workflow Tests**
   - Complete expense entry workflows
   - Pool settlement calculation flows
   - Data persistence integration testing

3. **Error Scenario Testing**
   - Input validation testing
   - Error handling and user feedback
   - Edge case scenarios

## TestFX Configuration

The tests are configured for headless execution in CI environments with proper JavaFX module system integration.