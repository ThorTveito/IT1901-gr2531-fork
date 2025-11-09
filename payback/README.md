# Payback - the settlement app

The purpose of this app is to split expenses among a group. When using Payback, you can create a settlement (also called a pool), add users, and enter expenses. You can also calculate how much each person owes the others in the group and carry out the payment.

## Architecture and Design

- [System Architecture](../docs/release2/arcitechture-diagram.png) - Complete class structure and relationships
- [Persistence Strategy](../docs/release2/persistence.md) - JSON-based data storage approach
- [Code Quality Standards](../docs/release2/code-quality.md) - Testing and quality assurance practices

## Documentation Links

- [User Stories](USER_STORIES.md) - User personas and requirements that guided development
- [Work Practices](../docs/release2/work-practices.md) - Team collaboration guidelines
- [Development Workflow](../docs/release2/workflow.md) - Git workflow and branch management
- [Team Collaboration](../docs/release2/teamwork.md) - Teamwork reflections and practices
- [AI Tools Usage](../docs/release2/ai-tools.md) - AI assistance documentation

## Project Structure

- **[Core Module](core/)** - Business logic and data persistence
- **[UI Module](ui/)** - JavaFX user interface components  
- **[Server Module](server/)** - REST API server
- **[Web Client](web-client/)** - Web interface
- **[Configuration](config/)** - Quality assurance and build configuration

### Current Interface Features

The application provides a modern JavaFX interface with:

- **Pool Management**: Create, view, and manage expense pools
- **User Management**: Add and manage participants in pools
- **Expense Tracking**: Record and categorize shared expenses
- **Settlement Calculation**: Automatic calculation of who owes whom
- **Data Persistence**: Automatic saving and loading of pool data

## Building and Running

### Run JavaFX UI during development
```bash
cd payback/ui
mvn javafx:run
```

### Run REST API Server
```bash
# Option 1: Run directly with Maven
cd payback/server
mvn spring-boot:run

# Option 2: Build and run JAR
cd payback/server
mvn clean package
java -jar target/payback-server-0.0.1-SNAPSHOT.jar
```

The server will start on `http://localhost:8080`

### Create shippable product (native application with jpackage)
```bash
# Build all modules first
cd payback
mvn clean install -DskipTests

# Create native application with embedded JRE
cd ui
mvn clean package -DskipTests jpackage:jpackage
```

The application will be created in `ui/target/installer/Payback/`:

