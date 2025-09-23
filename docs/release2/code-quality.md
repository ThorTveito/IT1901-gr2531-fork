# Code Quality Practices

This document outlines our comprehensive approach to ensuring code quality in the PayBack expense sharing application through testing, static analysis, and continuous monitoring.

## Overview

Our code quality strategy is built on multiple layers of validation:

- **Testing**: Unit tests with comprehensive coverage measurement
- **Static Analysis**: Automated code quality checks with Checkstyle and SpotBugs
- **Continuous Integration**: Automated quality gates in our build process
- **Documentation**: Clear testing and quality documentation

## Testing Strategy

### Testing Framework Stack

| Component | Technology | Version | Purpose |
|-----------|------------|---------|---------|
| **Unit Testing** | JUnit 5 (Jupiter) | 5.12.2 | Core testing framework |
| **UI Testing** | TestFX | 4.0.18 | JavaFX application testing |
| **Coverage** | JaCoCo | 0.8.13 | Code coverage measurement |

### Test Structure

Our test suite is organized across both modules:

#### Core Module Tests

- **Location**: `core/src/test/java/core/`
- **Coverage**: Business logic, entity classes, and data operations
- **Current Tests**:
  - `CoreTest.java`: Basic entity and business logic validation
  - `SettlerTest.java`: Comprehensive expense settlement algorithm testing (15 test cases)

#### UI Module Tests  

- **Location**: `ui/src/test/java/ui/`
- **Coverage**: JavaFX controllers and user interface components
- **Current Tests**:
  - `AppControllerTest.java`: Basic UI controller functionality

### Test Categories

#### 1. Unit Tests

**Purpose**: Test individual classes and methods in isolation

**Examples**:

```java
@Test
void testUserCreation() {
    User user = new User("1", "John");
    assertNotNull(user);
    assertEquals("John", user.getName());
}
```

#### 2. Integration Tests

**Purpose**: Test component interactions and data flow

**Examples**:

```java
@Test 
void testExpenseCalculationWithMultipleUsers() {
    // Test expense settlement across multiple users
    List<Transaction> transactions = settler.settleExpenses(pool);
    assertTrue(transactions.size() > 0);
}
```

#### 3. UI Tests (Future Enhancement)

**Purpose**: Test JavaFX user interface interactions using TestFX

**Framework**: TestFX provides headless testing for JavaFX applications
**Scope**: Form validation, navigation, data display

### Test Coverage with JaCoCo

#### Coverage Reports

- **Location**: `target/site/jacoco/index.html` (per module)
- **Formats**: HTML (human-readable), XML (CI integration), CSV (analysis)
- **Metrics**: Line coverage, branch coverage, method coverage

#### Coverage Targets

- **Minimum Target**: 80% branch coverage (enforced in CI)
- **Goal**: 80%+ coverage for all modules
- **Priority Areas**: Core entities (User, Pool, Expense), FileHandler operations

#### Current Coverage Status

- **Core Module**: Active coverage tracking for business logic
- **UI Module**: Basic coverage for controller classes
- **Reports**: Generated after each test run

## Static Analysis Tools

### 1. Checkstyle

#### Purpose

Enforces consistent coding style and identifies potential maintainability issues.

#### Configuration

- **Version**: 3.6.0 (plugin), 10.26.1 (core)
- **Rule Set**: Google Java Style Guide (`google_checks.xml`)
- **Scope**: Both source code and test code
- **Execution**: Runs during `verify` phase

#### Key Rules Enforced

- **Naming Conventions**: camelCase for variables, PascalCase for classes
- **Indentation**: 2 spaces (Google style)
- **Line Length**: Maximum 100 characters
- **Import Organization**: Alphabetical ordering, no unused imports
- **Javadoc Requirements**: Public APIs must be documented

### 2. SpotBugs

#### SpotBugs Purpose  

Identifies potential bugs, security vulnerabilities, and code smells through static analysis.

#### SpotBugs Configuration

- **Version**: 4.9.3.0
- **Output**: HTML reports for human review
- **Execution**: Runs during `verify` phase
- **Exclusions**: Configured via `config/spotbugs/exclude.xml`

#### Bug Categories Detected

- **Correctness**: Logic errors, null pointer dereferences
- **Bad Practice**: Inefficient code patterns, resource leaks
- **Security**: Potential security vulnerabilities
- **Performance**: Inefficient algorithms, unnecessary object creation
- **Multithreading**: Thread safety issues

## Quality Thresholds and Rules

### Code Quality Rules

#### 1. Testing Requirements

- Every public method in business logic classes must have unit tests
- Complex algorithms (like expense settlement) require comprehensive test coverage
- UI components should have basic functionality tests

#### 2. Documentation Standards  

- Public APIs must include Javadoc comments
- Complex business logic should include inline comments
- Test methods must have descriptive names explaining the scenario

## Build Integration

### Quality Report Generation

- **JaCoCo Reports**: `target/site/jacoco/index.html`
- **SpotBugs Reports**: `target/site/spotbugs.html`
- **Checkstyle Reports**: Maven console output

## Current Quality Status

### Test Statistics

- **Total Test Classes**: 3 
- **Total Test Methods**: ~17 (including SettlerTest comprehensive suite)
- **Core Module**: Comprehensive business logic testing
- **UI Module**: Basic controller testing
- **Test Framework**: JUnit 5 with TestFX for UI testing

### Coverage Status

- **Core Module**: Active JaCoCo instrumentation and reporting
- **UI Module**: Basic coverage measurement
- **Reports**: Available after each test execution

### Static Analysis Status

- **Checkstyle**: Google style guide enforcement
- **SpotBugs**: High-priority bug detection with targeted exclusions
- **Build Integration**: Automated execution during verify phase

## Future Improvements

### 1. Enhanced Test Coverage

- **Target**: 80%+ line coverage for business logic
- **Focus Areas**: FileHandler operations, complex settlement algorithms
- **UI Testing**: Comprehensive TestFX-based UI interaction tests