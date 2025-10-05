# UI Testing Configuration

## Running Tests Locally (with GUI)

For local development with a display:

```bash
mvn test
```

## Running Tests in Headless Environments (Eclipse Che, CI/CD)

For headless environments like Eclipse Che:

```bash
mvn test -Dheadless=true
```

This will skip JavaFX UI tests that require a display and only run non-GUI tests.

## Environment Detection

The build automatically detects headless environments using the `headless` property.
UI tests (`*ControllerTest.java` and `*FxTest.java`) are skipped when `headless=true`.

## JavaFX Testing Issues in Containers

JavaFX testing in containerized environments (like Eclipse Che) requires special configuration:

- Display server availability
- Graphics libraries
- Headless JavaFX support

Currently, the project uses a profile-based approach to handle this gracefully.