# Code Quality Documentation

## Table of Contents

- [Overview](#overview)
- [Testing Strategy](#testing-strategy)
  - [Testing Framework](#testing-framework)
  - [Testing Approach](#testing-approach)
  - [Current Test Coverage](#current-test-coverage)
- [Coverage Targets and Standards](#coverage-targets-and-standards)
- [Quality Tools](#quality-tools)
- [Continuous Integration (CI/CD)](#continuous-integration-cicd)
- [Development Workflow](#development-workflow)
- [Quality Metrics and Monitoring](#quality-metrics-and-monitoring)
- [Tool Configuration](#tool-configuration)
- [Best Practices](#best-practices)
- [Recommended Coverage Enforcement](#recommended-coverage-enforcement)

## Overview

This document outlines the code quality practices, testing strategies, and quality assurance tools used in the PayBack application. Our comprehensive approach ensures maintainable, reliable, and bug-free code through automated testing, static analysis, and continuous integration.

## Testing Strategy

### Testing Framework

The project uses **JUnit 5** (Jupiter) as the primary testing framework, providing:

- Modern annotations and assertions
- Parameterized testing capabilities
- Dynamic test generation
- Parallel test execution support

### Testing Approach

#### Unit Testing

**Scope:** Individual classes and methods in isolation
**Location:** Core business logic components

**Core Module Tests:**

- `ExpenseTest.java` - Tests expense creation, validation, and calculations (10 test cases)
- `PoolTest.java` - Tests pool management and participant operations (16 test cases)
- `SettlerTest.java` - Tests expense settlement algorithms (15 test cases)
- `TransactionTest.java` - Tests transaction modeling and validation (8 test cases)
- `UserTest.java` - Tests user entity operations (12 test cases)

**Total Core Tests:** 61 test cases covering critical business logic

**Persistence Module Tests:**

- `FileHandlerTest.java` - Tests JSON persistence and file operations (28 test cases)

**Total Persistence Tests:** 28 test cases covering data persistence

#### Integration Testing

**Scope:** Component interactions and UI workflows
**Location:** UI module with JavaFX integration

**UI Module Tests:**

- `ActivePoolsControllerTest.java` - Tests pool listing and management UI (28 test cases)
- `AppControllerFxTest.java` - Tests main application workflow with TestFX (10 test cases)
- `AppInfoControllerTest.java` - Tests application info view and navigation (24 test cases)
- `MainViewControllerTest.java` - Tests main menu UI components and navigation (26 test cases)
- `NewPoolControllerTest.java` - Tests new pool creation UI workflow (22 test cases)
- `PoolDetailsControllerTest.java` - Tests detailed pool view and expense management (45 test cases)

**Total UI Tests:** 155 test cases covering user interface interactions

**TestFX Integration:**

- Uses TestFX 4.0.18 for JavaFX UI testing
- Simulates user interactions (clicks, text input, navigation)
- Validates UI state and component behavior
- Supports headless testing for CI environments

### Current Test Coverage

#### Core Module (Business Logic)

- **Line Coverage:** 84.0% (142/169 lines covered)
- **Branch Coverage:** 87.4% (76/87 branches covered)
- **Instruction Coverage:** 89.5% (640/715 instructions covered)
- **Test Count:** 61 test cases

#### UI Module (User Interface)

- **Line Coverage:** 82.7% (196/299 lines covered)
- **Branch Coverage:** 52.4% (44/84 branches covered)
- **Instruction Coverage:** 73.6% (706/1104 instructions covered)
- **Test Count:** 155 test cases

#### Persistence Module (Data Layer)

- **Line Coverage:** 90.9% (40/44 lines covered)
- **Branch Coverage:** 75.0% (18/24 branches covered)
- **Instruction Coverage:** 85.2% (184/216 instructions covered)
- **Test Count:** 28 test cases

#### Overall Project Status

**Total Test Suite:** 244 test cases across 3 modules (Core: 61, UI: 155, Persistence: 28)

The persistence module achieves excellent line coverage (90.9%), meeting our quality targets. The core business logic has strong instruction coverage (89.5%) and good branch coverage (87.4%). The UI module, while having comprehensive test coverage in terms of test count (155 tests), needs improvement in branch coverage (52.4%) to meet our 90%+ standards.

**Priority Areas for Improvement:**

1. UI controller branch coverage (currently 52.4%, target 90%)
2. Core module line coverage (currently 84.0%, target 90%)
3. Persistence module branch coverage (currently 75.0%, target 90%)
4. Overall instruction coverage consistency across modules

## Coverage Targets and Standards

### Minimum Coverage Requirements

- **Line Coverage:** 90% minimum for all modules
- **Branch Coverage:** 90% minimum for all modules
- **Instruction Coverage:** 85% minimum for all modules

### Quality Gates

- All new code must maintain 95%+ coverage
- Pull requests failing coverage checks are blocked
- Critical components (data persistence, calculations) require 100% coverage

### Coverage Exclusions

- Generated code and boilerplate
- Main application entry points
- External library integrations
- Development/testing utilities

## Quality Tools

### 1. JaCoCo Code Coverage

**Purpose:** Measures test coverage and generates detailed reports
**Configuration:** Maven plugin with HTML and CSV output

**Features:**

- Line, branch, and instruction coverage metrics
- Integration with CI/CD pipeline
- HTML reports for detailed analysis
- Threshold enforcement (planned)

**Reports Location:**

- Core: `core/target/site/jacoco/index.html`
- UI: `ui/target/site/jacoco/index.html`
- Persistence: `persistence/target/site/jacoco/index.html`

### 2. Checkstyle

**Purpose:** Enforces coding standards and style consistency
**Standard:** Google Java Style Guide
**Configuration:** `google_checks.xml` with custom rules

**Enforced Rules:**

- Code formatting and indentation
- Naming conventions (classes, methods, variables)
- Import organization and unused imports
- Method length and complexity limits
- Javadoc requirements for public APIs

**Integration:**

- Maven plugin execution during `verify` phase
- Fails build on style violations
- IDE integration for real-time feedback

### 3. SpotBugs

**Purpose:** Static analysis for bug detection and security issues
**Configuration:** Custom exclusion rules in `config/spotbugs/exclude.xml`

**Detected Issues:**

- Null pointer dereferences
- Resource leaks (files, connections)
- Security vulnerabilities
- Performance anti-patterns
- Threading and concurrency issues

**Severity Levels:**

- **High:** Build-failing issues (core module)
- **Medium/Low:** Warnings only (configurable)

**Custom Exclusions:**

- False positives in test code
- Known safe patterns
- External library issues

## Continuous Integration (CI/CD)

### GitHub Actions Workflow

**File:** `.github/workflows/mvnCICD.yaml`
**Triggers:** Push/PR to main/dev branches for Java/Maven changes

### Build Pipeline Stages

#### 1. Environment Setup

- JDK 21 (Temurin distribution)
- Maven 3.x installation
- Dependency caching

#### 2. Build and Test Execution

```bash
mvn clean install  # Compile, test, package
mvn verify         # Run quality checks
```

#### 3. Quality Gate Enforcement

- **Test Execution:** All tests must pass
- **Checkstyle:** No style violations allowed
- **SpotBugs:** No high-severity issues allowed
- **Coverage:** Reports generated (enforcement pending)

#### 4. Artifact Generation

- Test result reports (Surefire)
- Coverage reports (JaCoCo HTML/CSV)
- Build logs and verification reports

### Quality Gate Rules

1. **Zero test failures** - Build fails if any test fails
2. **Checkstyle compliance** - Build fails on style violations  
3. **SpotBugs compliance** - Build fails on high-severity bugs
4. **Coverage thresholds** - Planned enforcement at 90%+ levels

## Development Workflow

### Pre-commit Quality Checks

**Recommended IDE Setup:**

- Checkstyle plugin with project configuration
- SpotBugs plugin for real-time analysis
- Code coverage display in editor

### Pull Request Requirements

1. All tests pass locally and in CI
2. Coverage maintained or improved
3. No new Checkstyle violations
4. No new high-severity SpotBugs issues
5. Code review approval

### Local Development Commands

```bash
# Run all tests with coverage
mvn clean test

# Generate coverage reports
mvn jacoco:report

# Run quality checks
mvn verify

# Check style only
mvn checkstyle:check

# Run SpotBugs analysis
mvn spotbugs:check
```

## Quality Metrics and Monitoring

### Current Quality Status

- **Core Module:** High quality (90%+ line coverage)
- **UI Module:** Needs improvement (43% line coverage)
- **Style Compliance:** 100%
- **Bug Detection:** Clean

### Improvement Plan

1. **Immediate (Sprint 1):**
   - Add JaCoCo coverage enforcement rules
   - Increase UI module test coverage to 60%
   - Implement headless testing for CI

2. **Short-term (Sprint 2-3):**
   - Achieve 90% coverage in UI module
   - Add performance benchmarking
   - Enhance error scenario testing

3. **Long-term (Release 3):**
   - Integration testing automation
   - Security testing integration
   - Performance regression testing

## Tool Configuration

### Maven Dependencies

```xml
<!-- Testing Framework -->
<dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter-api</artifactId>
    <version>5.12.2</version>
    <scope>test</scope>
</dependency>

<!-- JavaFX Testing -->
<dependency>
    <groupId>org.testfx</groupId>
    <artifactId>testfx-junit5</artifactId>
    <version>4.0.18</version>
    <scope>test</scope>
</dependency>
```

### Plugin Configuration

```xml
<!-- JaCoCo Coverage -->
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.13</version>
</plugin>

<!-- Checkstyle -->
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-checkstyle-plugin</artifactId>
    <version>3.6.0</version>
</plugin>

<!-- SpotBugs -->
<plugin>
    <groupId>com.github.spotbugs</groupId>
    <artifactId>spotbugs-maven-plugin</artifactId>
    <version>4.9.3.0</version>
</plugin>
```

## Best Practices

### Test Writing Guidelines

1. **Meaningful Test Names:** Describe what is being tested and expected outcome
2. **Arrange-Act-Assert:** Clear test structure with setup, execution, verification
3. **Test Independence:** Each test should be able to run in isolation
4. **Edge Case Coverage:** Test boundary conditions and error scenarios
5. **Mock External Dependencies:** Use mocking for external services and APIs

### Coverage Guidelines

1. **Focus on Critical Paths:** Prioritize business logic and data handling
2. **Branch Coverage Priority:** Ensure all conditional logic is tested
3. **Exception Testing:** Verify error handling and edge cases
4. **Integration Points:** Test component interactions thoroughly

### Code Quality Standards

1. **Single Responsibility:** Each class/method has one clear purpose
2. **Documentation:** Public APIs must have Javadoc
3. **Error Handling:** Graceful failure handling with appropriate logging
4. **Performance Awareness:** Avoid obvious performance anti-patterns
5. **Security Consciousness:** Input validation and secure coding practices

## Recommended Coverage Enforcement

To implement the 90%+ coverage targets, add the following JaCoCo configuration:

```xml
<!-- Add to JaCoCo plugin configuration in both core and ui pom.xml -->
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
        <execution>
            <id>check</id>
            <goals>
                <goal>check</goal>
            </goals>
            <configuration>
                <rules>
                    <rule>
                        <element>BUNDLE</element>
                        <limits>
                            <limit>
                                <counter>LINE</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.90</minimum>
                            </limit>
                            <limit>
                                <counter>BRANCH</counter>
                                <value>COVEREDRATIO</value>
                                <minimum>0.90</minimum>
                            </limit>
                        </limits>
                    </rule>
                </rules>
            </configuration>
        </execution>
    </executions>
</plugin>
```

---

*Last Updated: October 2024*  
*Version: 2.0*  
*Review Cycle: Monthly*
