# Core Module

Business logic and data persistence for the Payback expense sharing application.

## Contents

- **Entities**: `User`, `Pool`, `Expense`, `Transaction`
- **Services**: `FileHandler` for JSON persistence
- **Business Logic**: Expense calculation and settlement algorithms

## Key Classes

- `Pool.java` - Main expense sharing group entity
- `Expense.java` - Individual expense records  
- `FileHandler.java` - JSON persistence operations
- `Settler.java` - Settlement calculation algorithms
- `User.java` - Participant in expense pools
- `Transaction.java` - Settlement transaction records

## Architecture

The core module follows clean architecture principles:
- No dependencies on UI frameworks
- Pure business logic implementation
- JSON-based persistence with Jackson
- Comprehensive unit test coverage

## Testing

Run core module tests:
```bash
mvn test -pl core
```

Generate coverage reports:
```bash
mvn jacoco:report -pl core
```

## Current Test Coverage

- **Line Coverage:** 90.2%
- **Branch Coverage:** 76.1% 
- **Total Test Cases:** 86 tests across 6 test classes

## Dependencies

- Jackson (JSON processing)
- JUnit 5 (Testing framework)
- JaCoCo (Coverage reporting)