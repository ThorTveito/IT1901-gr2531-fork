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

## Penny Price
I live in a collective with five other people. We have many joint expenses, and it often gets tricky keeping track of it all. For now we have meetings where we split the expenses after the fact, but we want an application to make it easier to make settlements in real time. I usually buy toilet paper for the collective and this app would make the payback-process way more transparent. Using Payback, I can create a new expense pool with my roomates and select it from my active pools to edit the expenses. From there, I can add toilet paper and even choose who to split the expense with.
![Create new pool](./docs/images/penny_create_pool.png)
![Add toilet paper expense](./docs/images/penny_add_expense.png)
![Expense added successfully](./docs/images/penny_add_expense2.png)
![Active pools view](./docs/images/penny_active_pools.png)

## Chad Buckworth Jr.
Me and my buddies are regulars downtown. Unfortunately they keep "forgetting" their bank cards at home. Therefore, I often get stuck with the bill. They always say they will pay me back tomorrow, but the next day when the hangover hits it gets tricky remembering who owed what. To make sure they dont get no more free beers from me, I got this app. With Payback, I can easily add the most recent round of beers to the running expense pool, without having to worry about remembering anything tomorrow. Next "morning after" they will be in for an expensive awakening!
![Adding tequila round](./docs/images/chad_add_expense.png)
![Expense overview](./docs/images/chad_pools_overview.png)








### Current Interface Features

The application provides a modern JavaFX interface with:
- **Pool Management**: Create, view, and manage expense pools
- **User Management**: Add and manage participants in pools
- **Expense Tracking**: Record and categorize shared expenses
- **Settlement Calculation**: Automatic calculation of who owes whom
- **Data Persistence**: Automatic saving and loading of pool data

