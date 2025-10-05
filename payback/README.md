# Payback - the settlement app

The purpose of this app is to split expenses among a group. When using Payback, you can create a settlement (also called a pool), add users, and enter expenses. Later on, you will be able to calculate how much each person owes the others in the group and carry out the payment.


## Architecture and Design

- [System Architecture](../docs/release2/arcitechture-diagram.png) - Complete class structure and relationships
- [Persistence Strategy](../docs/release2/persistance.md) - JSON-based data storage approach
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
- **[Configuration](config/)** - Quality assurance and build configuration

## User Interface

### Application Screenshots

*Note: Screenshots of the actual application interface should be added here to demonstrate:*
- Pool creation and management interface
- Expense entry and editing forms  
- Settlement calculation and transaction views
- User management and participant selection

### Current Interface Features

The application provides a modern JavaFX interface with:
- **Pool Management**: Create, view, and manage expense pools
- **User Management**: Add and manage participants in pools
- **Expense Tracking**: Record and categorize shared expenses
- **Settlement Calculation**: Automatic calculation of who owes whom
- **Data Persistence**: Automatic saving and loading of pool data

