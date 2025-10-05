# Configuration

Quality assurance and build configuration files for the PayBack application.

## Contents

### Checkstyle Configuration
- **Location**: `checkstyle/eclipse-java-google-style.xml`
- **Purpose**: Enforces Google Java Style Guide coding standards
- **Integration**: Maven plugin execution during `verify` phase

### SpotBugs Configuration  
- **Location**: `spotbugs/exclude.xml`
- **Purpose**: Defines exclusion rules for static analysis
- **Scope**: Filters out false positives and known safe patterns

## Quality Standards

### Checkstyle Rules
- Code formatting and indentation (2 spaces)
- Naming conventions (camelCase for variables, PascalCase for classes)
- Import organization and unused import detection
- Maximum line length: 100 characters
- Javadoc requirements for public APIs

### SpotBugs Analysis
- **Severity Levels**: High (build-failing), Medium/Low (warnings)
- **Detection Categories**: 
  - Correctness issues
  - Security vulnerabilities  
  - Performance anti-patterns
  - Threading and concurrency problems

## Usage

Run quality checks:
```bash
# From payback root directory
mvn verify

# Checkstyle only
mvn checkstyle:check

# SpotBugs only  
mvn spotbugs:check
```

## Configuration Customization

### Adding Checkstyle Exclusions
Edit `checkstyle/eclipse-java-google-style.xml` to modify or disable specific rules.

### Adding SpotBugs Exclusions
Add patterns to `spotbugs/exclude.xml`:
```xml
<Match>
    <Class name="~.*\.YourClassName"/>
    <Bug pattern="BUG_PATTERN_NAME"/>
</Match>
```

## Build Integration

Both tools are integrated into the Maven build lifecycle:
- **Phase**: `verify`
- **Execution**: Automatic during `mvn verify` or `mvn install`
- **Failure Handling**: Build fails on violations (configurable)