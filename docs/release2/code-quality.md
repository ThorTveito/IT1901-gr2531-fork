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
| **Assertions** | Hamcrest | 3.0 | Enhanced test assertions |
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

#### Configuration
JaCoCo is configured in both modules with:
```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.13</version>
    <executions>
        <execution>
            <id>prepare-agent</id>
            <goals>
                <goal>prepare-agent</goal>
            </goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals>
                <goal>report</goal>
            </goals>
        </execution>
    </executions>
</plugin>
```

#### Coverage Reports
- **Location**: `target/site/jacoco/index.html` (per module)
- **Formats**: HTML (human-readable), XML (CI integration), CSV (analysis)
- **Metrics**: Line coverage, branch coverage, method coverage

#### Coverage Targets
- **Minimum Target**: 60% line coverage (enforced in CI)
- **Goal**: 80%+ coverage for critical business logic
- **Priority Areas**: Core entities (User, Pool, Expense), FileHandler operations

#### Current Coverage Status
- **Core Module**: Active coverage tracking for business logic
- **UI Module**: Basic coverage for controller classes
- **Reports**: Generated after each test run via `mvn test`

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

#### Configuration Details
```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <configuration>
        <configLocation>google_checks.xml</configLocation>
        <failsOnError>true</failsOnError>
        <sourceDirectories>
            <sourceDirectory>${project.build.sourceDirectory}</sourceDirectory>
            <sourceDirectory>${project.build.testSourceDirectory}</sourceDirectory>
        </sourceDirectories>
    </configuration>
</plugin>
```

### 2. SpotBugs

#### Purpose  
Identifies potential bugs, security vulnerabilities, and code smells through static analysis.

#### Configuration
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

#### Current Exclusions
```xml
<FindBugsFilter>
    <!-- Testability exclusion for UI controller -->
    <Match>
        <Bug pattern="EI_EXPOSE_REP" />
        <Class name="ui.AppController" />
    </Match>
</FindBugsFilter>
```

#### Core Module Specific Configuration
```xml
<plugin>
    <groupId>com.github.spotbugs</groupId>
    <artifactId>spotbugs-maven-plugin</artifactId>
    <configuration>
        <failOnError>false</failOnError>
        <threshold>High</threshold>
    </configuration>
</plugin>
```

## Quality Thresholds and Rules

### Build Pipeline Quality Gates

#### 1. Test Execution
- **Requirement**: All tests must pass before code integration
- **Current Status**: Core module has comprehensive test suite (15 tests)
- **Failure Action**: Build fails, preventing deployment

#### 2. Code Coverage Thresholds
- **Minimum Coverage**: 60% line coverage (future enforcement)
- **Target Coverage**: 80% for critical business logic
- **Measurement**: JaCoCo line and branch coverage metrics
- **Enforcement**: Will be added to Maven configuration

#### 3. Static Analysis Standards
- **Checkstyle**: Zero violations for style compliance
- **SpotBugs**: No high-priority bugs (threshold: High)
- **Failure Mode**: `failsOnError=true` for Checkstyle, `failOnError=false` for SpotBugs

### Code Quality Rules

#### 1. Testing Requirements
- Every public method in business logic classes must have unit tests
- Complex algorithms (like expense settlement) require comprehensive test coverage
- UI components should have basic functionality tests

#### 2. Documentation Standards  
- Public APIs must include Javadoc comments
- Complex business logic should include inline comments
- Test methods must have descriptive names explaining the scenario

#### 3. Code Style Standards
- Follow Google Java Style Guide consistently
- Maximum method length: 50 lines
- Maximum class length: 500 lines
- Meaningful variable and method names

## Build Integration

### Maven Integration
All quality tools are integrated into the Maven build lifecycle:

```bash
# Run tests with coverage
mvn test

# Run full quality check
mvn verify

# Generate all reports
mvn site
```

### Quality Report Generation
- **JaCoCo Reports**: `target/site/jacoco/index.html`
- **SpotBugs Reports**: `target/site/spotbugs.html`
- **Checkstyle Reports**: Maven console output

### Continuous Integration
Quality checks run automatically:
1. **Test Execution**: JUnit tests execute first
2. **Coverage Collection**: JaCoCo instruments and measures coverage
3. **Style Checking**: Checkstyle validates formatting and style
4. **Bug Detection**: SpotBugs analyzes for potential issues
5. **Report Generation**: HTML reports generated for review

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
- **Reports**: Available after each `mvn test` execution

### Static Analysis Status
- **Checkstyle**: Google style guide enforcement
- **SpotBugs**: High-priority bug detection with targeted exclusions
- **Build Integration**: Automated execution during verify phase

## Future Improvements

### 1. Enhanced Test Coverage
- **Target**: 80%+ line coverage for business logic
- **Focus Areas**: FileHandler operations, complex settlement algorithms
- **UI Testing**: Comprehensive TestFX-based UI interaction tests

### 2. Stricter Quality Gates
- **Coverage Enforcement**: Minimum coverage thresholds in build
- **SpotBugs Strictness**: Reduce acceptable bug priority levels
- **Performance Testing**: Add performance regression testing

### 3. Advanced Reporting
- **Trend Analysis**: Historical coverage and quality trends
- **Integration Testing**: Component interaction testing
- **Documentation Coverage**: Javadoc coverage measurement

### 4. Tool Enhancements
- **PMD Integration**: Additional static analysis perspective
- **Mutation Testing**: Test quality validation with PIT
- **Dependency Scanning**: Security vulnerability detection

## Running Quality Checks

### Local Development
```bash
# Run tests only
mvn test

# Run all quality checks
mvn clean verify

# Generate coverage reports
mvn clean test jacoco:report

# Run specific quality tool
mvn checkstyle:check
mvn spotbugs:check
```

### Report Access
- **Coverage Reports**: Open `target/site/jacoco/index.html` in browser
- **SpotBugs Reports**: Open `target/site/spotbugs.html` in browser  
- **Console Output**: Review Maven build output for immediate feedback

This comprehensive quality assurance approach ensures our PayBack application maintains high standards for reliability, maintainability, and user experience.
