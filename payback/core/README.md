# Core Module

Business logic and data persistence for the PayBack expense sharing application.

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

- **No dependencies on UI frameworks** - Ensures business logic remains independent of presentation layer
- **Pure business logic implementation** - All domain rules and calculations are handled here
- **JSON-based persistence with Jackson** - Reliable data storage with automatic serialization/deserialization
- **Comprehensive unit test coverage** - Extensive testing ensures code reliability and correctness

### Design Patterns

- **Entity Pattern**: Core domain objects (User, Pool, Expense) represent real-world concepts
- **Repository Pattern**: FileHandler abstracts data persistence details
- **Strategy Pattern**: Settlement algorithms can be extended with different calculation strategies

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

- **Line Coverage:** High coverage across core business logic
- **Branch Coverage:** Comprehensive edge case testing
- **Total Test Cases:** 61 tests across 5 test classes (100% passing)

## Dependencies

- Jackson (JSON processing)
- JUnit 5 (Testing framework)
- JaCoCo (Coverage reporting)