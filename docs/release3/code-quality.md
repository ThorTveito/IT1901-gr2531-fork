# Code Quality Documentation - Release 3

## Table of Contents

- [Code Quality Documentation - Release 3](#code-quality-documentation---release-3)
  - [Table of Contents](#table-of-contents)
  - [Overview](#overview)
  - [Testing Strategy](#testing-strategy)
    - [Java Testing (JUnit 5 + TestFX)](#java-testing-junit-5--testfx)
      - [Testing Framework](#testing-framework)
      - [Test Modules](#test-modules)
    - [React Testing (Jest + React Testing Library)](#react-testing-jest--react-testing-library)
      - [Testing Framework](#testing-framework-1)
      - [Test Files (Web Client)](#test-files-web-client)
    - [Headless Testing Configuration](#headless-testing-configuration)
      - [Implementation Details](#implementation-details)
      - [Headless Testing Results](#headless-testing-results)
  - [Current Test Coverage](#current-test-coverage)
    - [Core Module (Business Logic)](#core-module-business-logic)
    - [Persistence Module (Data Layer)](#persistence-module-data-layer)
    - [UI Module (JavaFX)](#ui-module-javafx)
    - [Web Client (React)](#web-client-react)
  - [Quality Tools](#quality-tools)
    - [Java Quality Tools](#java-quality-tools)
      - [1. JaCoCo Code Coverage](#1-jacoco-code-coverage)
      - [2. Checkstyle](#2-checkstyle)
      - [3. SpotBugs](#3-spotbugs)
    - [JavaScript/TypeScript Quality Tools](#javascripttypescript-quality-tools)
      - [1. ESLint](#1-eslint)
      - [2. TypeScript Compiler](#2-typescript-compiler)
      - [3. Jest Coverage](#3-jest-coverage)
  - [Tool Configuration](#tool-configuration)
    - [Maven Plugin Versions](#maven-plugin-versions)
    - [NPM Package Versions](#npm-package-versions)
  - [Improvements in Release 3](#improvements-in-release-3)
    - [Quality Metrics Comparison](#quality-metrics-comparison)
    - [Lessons Learned](#lessons-learned)

## Overview

This document outlines the code quality practices, testing strategies, and quality assurance tools used in the PayBack application for Release 3. Our approach has expanded to cover both the JavaFX desktop application and the React web client, ensuring maintainable, reliable code across both platforms through automated testing, static analysis, and continuous integration.

## Testing Strategy

### Java Testing (JUnit 5 + TestFX)

#### Testing Framework

- **JUnit 5 (Jupiter)**: Primary testing framework for Java code
- **TestFX 4.0.18**: JavaFX UI testing framework
- **Mockito**: Mocking framework for unit tests
- **Monocle**: Headless testing support for JavaFX

#### Test Modules

**Core Module Tests (Business Logic):**
- `ExpenseTest.java` - Expense creation, validation, and calculations (10 test cases)
- `PoolTest.java` - Pool management and participant operations (16 test cases)
- `SettlerTest.java` - Expense settlement algorithms (15 test cases)
- `TransactionTest.java` - Transaction modeling and validation (8 test cases)
- `UserTest.java` - User entity operations (12 test cases)

**Total Core Tests:** 61 test cases

**Persistence Module Tests:**
- `FileHandlerTest.java` - JSON persistence and file operations (28 test cases)

**Total Persistence Tests:** 28 test cases

**UI Module Tests (JavaFX):**
- `ActivePoolsControllerTest.java` - Pool listing and management UI (28 test cases)
- `AppControllerFxTest.java` - Main application workflow (10 test cases)
- `AppInfoControllerTest.java` - Application info view and navigation (24 test cases)
- `MainViewControllerTest.java` - Main menu UI components (26 test cases)
- `NewPoolControllerTest.java` - New pool creation UI (22 test cases)
- `PoolDetailsControllerTest.java` - Detailed pool view and expense management (45 test cases)
- `PoolHistoryControllerTest.java` - Pool history view (18 test cases)
- `NavigationServiceTest.java` - Navigation service logic (12 test cases)
- `RestPoolClientTest.java` - REST API client integration (8 test cases)

**Total UI Tests:** 193 test cases (155 from previous release + 38 new)

**Overall Java Test Suite:** 282 test cases (255 passing in headless mode, 3 disabled)

### React Testing (Jest + React Testing Library)

#### Testing Framework

- **Jest**: JavaScript testing framework with built-in assertions and mocking
- **React Testing Library**: React component testing utilities
- **@testing-library/user-event**: User interaction simulation

#### Test Files (Web Client)

**Page Tests:**
- `ActivePoolsPage.test.tsx` - Active pools listing page
- `PoolDetailsPage.test.tsx` - Pool details and expense management
- `PoolHistoryPage.test.tsx` - Historical pools view
- `NewPoolPage.test.tsx` - Pool creation form

**Component Tests:**
- `MainCard.test.tsx` - Main navigation card component
- `ActivePoolCard.test.tsx` - Active pool display card
- `PoolHistoryCard.test.tsx` - History pool display card

**Service Tests:**
- `poolService.test.ts` - API service layer with HTTP mocking

**Hook Tests:**
- `usePoolData.test.ts` - Custom React hook for pool data management

**Total React Tests:** 9 test files covering pages, components, services, and hooks

### Headless Testing Configuration

**Major Achievement in Release 3:** Implemented headless JavaFX testing using Monocle, enabling CI/CD execution without display servers.

#### Implementation Details

**Dependencies Added:**
```xml
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>openjfx-monocle</artifactId>
    <version>21.0.2</version>
    <scope>test</scope>
</dependency>
```

**Maven Surefire Configuration:**
```xml
<systemPropertyVariables>
    <testfx.headless>true</testfx.headless>
    <prism.order>sw</prism.order>
    <prism.text>t2k</prism.text>
    <java.awt.headless>true</java.awt.headless>
</systemPropertyVariables>
```

**Module Exports Required:**
```xml
<argLine>
    --add-opens javafx.graphics/com.sun.javafx.application=payback.ui
    --add-opens javafx.graphics/com.sun.glass.ui=ALL-UNNAMED
    --add-exports javafx.graphics/com.sun.javafx.util=ALL-UNNAMED
    --add-exports javafx.base/com.sun.javafx.logging=ALL-UNNAMED
</argLine>
```

#### Headless Testing Results

- **Total Tests:** 258
- **Passing:** 255 (98.8%)
- **Disabled:** 3 (InterruptedException tests incompatible with headless Platform thread)
- **Build Status:** SUCCESS

The 3 disabled tests involve mocking `InterruptedException` which conflicts with JavaFX Platform thread initialization in headless mode. These are marked with `@Disabled` annotation and documented in the test files.

## Current Test Coverage

### Core Module (Business Logic)

- **Line Coverage:** 84.0%
- **Branch Coverage:** 87.4%
- **Instruction Coverage:** 89.5%
- **Test Count:** 61 test cases

### Persistence Module (Data Layer)

- **Line Coverage:** 90.9%
- **Branch Coverage:** 75.0%
- **Instruction Coverage:** 85.2%
- **Test Count:** 28 test cases

### UI Module (JavaFX)

- **Line Coverage:** 82.7%
- **Branch Coverage:** 52.4%
- **Instruction Coverage:** 73.6%
- **Test Count:** 193 test cases

### Web Client (React)

- **Coverage Reporting:** Configured with Jest coverage reports
- **Test Count:** 9 test files

## Quality Tools

### Java Quality Tools

#### 1. JaCoCo Code Coverage

**Purpose:** Measures test coverage and generates detailed HTML/CSV reports

**Configuration:**
- Maven plugin execution during test phase
- Reports generated for each module
- Aggregate report in coverage module

**Report Locations:**
- Core: `payback/core/target/site/jacoco/index.html`
- Persistence: `payback/persistence/target/site/jacoco/index.html`
- UI: `payback/ui/target/site/jacoco/index.html`
- Aggregate: `payback/coverage/target/site/jacoco-aggregate/index.html`

#### 2. Checkstyle

**Purpose:** Enforces Google Java Style Guide for code consistency

**Configuration:** `config/checkstyle/google_checks.xml`

**Enforced Rules:**
- Code formatting and indentation (2 spaces)
- Naming conventions (camelCase, PascalCase)
- Import organization
- Method length limits
- Javadoc requirements for public APIs
- Line length limits (100 characters)

**Current Status:** 0 violations (as of Release 3)

**Warnings Accepted:**
- Variable declaration distance in test files (readability trade-off)
- Abbreviations in test method names (e.g., `testLoadAndDisplayActivePoolsWithIOException`)
- Star imports in test files (convenience)

#### 3. SpotBugs

**Purpose:** Static analysis for bug detection and security vulnerabilities

**Configuration:** `config/spotbugs/exclude.xml`

**Detected Issues:**
- Null pointer dereferences
- Resource leaks
- Security vulnerabilities
- Performance anti-patterns
- Threading issues

**Current Status:** 0 errors, 0 bugs found

### JavaScript/TypeScript Quality Tools

#### 1. ESLint

**Purpose:** JavaScript/TypeScript code quality and style enforcement

**Configuration:** `eslint.config.js` using modern flat config format

**Rules Enforced:**
- TypeScript best practices
- React hooks rules
- Unused variable detection
- Import/export validation

**Current Status:** 10 console.log warnings (acceptable for development)

#### 2. TypeScript Compiler

**Purpose:** Type safety and compile-time error detection

**Configuration:** `tsconfig.json`

**Settings:**
- Strict mode enabled
- JSX support for React
- ES2020 target
- Module resolution for React

**Current Status:** Clean compilation, 1 `any` type warning

#### 3. Jest Coverage

**Purpose:** Test coverage measurement for React components and services

**Configuration:** Built into `package.json` scripts

**Commands:**
```bash
npm test              # Run tests in watch mode
npm test -- --coverage # Generate coverage report
```

## Tool Configuration

### Maven Plugin Versions

```xml
<!-- Testing -->
<junit.version>5.12.2</junit.version>
<testfx.version>4.0.18</testfx.version>
<mockito.version>5.14.2</mockito.version>

<!-- Quality Tools -->
<jacoco.version>0.8.13</jacoco.version>
<checkstyle.version>3.6.0</checkstyle.version>
<spotbugs.version>4.9.3.0</spotbugs.version>

<!-- JavaFX -->
<javafx.version>22.0.2</javafx.version>
<monocle.version>21.0.2</monocle.version>
```

### NPM Package Versions

```json
{
  "dependencies": {
    "react": "^18.3.1",
    "react-router-dom": "^6.28.0"
  },
  "devDependencies": {
    "react-scripts": "^5.0.1",
    "@testing-library/react": "^13.4.0",
    "@testing-library/jest-dom": "^5.17.0",
    "eslint": "^8.57.0",
    "typescript": "^4.9.5"
  }
}
```

## Improvements in Release 3

1. **Headless JavaFX Testing**
   - Implemented Monocle for display-free testing
   - 98.8% test success rate in headless mode
   - Enables local and remote testing without X11 server

2. **Dual Technology Stack Support**
   - JavaFX desktop app with TestFX
   - React web client with Jest
   - Comprehensive testing for both platforms

3. **Upgraded JavaFX Version**
   - Updated from 21.0.5 to 22.0.2
   - Updated FXML files to match runtime version
   - Eliminated version mismatch warnings

4. **REST API Integration Testing**
   - `RestPoolClientTest.java` for API client
   - Mock HTTP responses for integration testing
   - Validates Spring Boot backend connectivity

### Quality Metrics Comparison

| Metric | Release 2 | Release 3 | Change |
|--------|-----------|-----------|--------|
| Total Java Tests | 244 | 282 | +38 (+15.6%) |
| Headless Support | X |  98.8% | New Feature |
| React Tests | 0 | 9 files | New Platform |
| Checkstyle Violations | 0 | 0 | Maintained |
| SpotBugs Issues | 0 | 0 | Maintained |

### Lessons Learned

1. **Monocle Version Compatibility:** Must match JavaFX major version (use 21.x for JavaFX 22)
2. **Module Exports:** Headless mode requires explicit exports for internal JavaFX packages
3. **InterruptedException Testing:** Incompatible with headless Platform thread initialization
4. **FXML Version Matching:** Runtime and FXML file versions must align to avoid warnings