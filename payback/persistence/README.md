# Persistence Module

JSON-based data persistence layer for the PayBack expense sharing application.

## Contents

- **FileHandler.java** - Pool data persistence operations
- **JSON Storage** - Human-readable file format
- **Error Handling** - Robust I/O error management

## Key Operations

- `savePool()` - Persist new pool data
- `loadPools()` - Retrieve all stored pools  
- `updatePool()` - Modify existing pool data
- `deletePool()` - Remove pools from storage

## Architecture

Implements the Repository pattern with transitive dependencies to expose core entities.

```java
module payback.persistence {
    requires transitive payback.core;
    requires com.fasterxml.jackson.databind;
    exports persistence;
}
```

## Testing

Run tests and generate coverage:
```bash
mvn test -pl persistence
mvn jacoco:report -pl persistence
```

## Current Test Coverage

- **Instruction Coverage:** 85%
- **Branch Coverage:** 75% 
- **Total Test Cases:** 28 tests

## Dependencies

- Jackson Databind (JSON processing)
- JUnit 5 (Testing)
- Core Module (Business entities)