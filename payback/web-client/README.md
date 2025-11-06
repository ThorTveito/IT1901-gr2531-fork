# Payback Web Client

A React-based web application for managing shared expenses and settlements. This web client provides an interface for creating expense pools, tracking spending, and calculating settlements among group members.

## Features

- **Pool Management**: Create and manage expense pools with multiple participants
- **Active Pools**: View and interact with ongoing expense pools
- **Pool History**: Browse previously settled pools
- **Expense Tracking**: Add and categorize expenses within pools
- **Settlement Calculation**: Automatically calculate who owes whom

## Technology Stack

- **React 19.2.0** - UI framework
- **TypeScript 4.9.5** - Type-safe JavaScript
- **React Router DOM 7.9.4** - Client-side routing
- **Lucide React** - Icon library
- **React Scripts 5.0.1** - Build tooling (Create React App)
- **Testing Library** - Comprehensive testing utilities

## Project Structure

```
web-client/
├── public/              # Static assets
│   ├── index.html      # HTML template
│   ├── manifest.json   # PWA manifest
│   └── robots.txt      # Search engine configuration
├── src/
│   ├── components/     # Reusable UI components
│   │   ├── ActivePoolCard.tsx
│   │   ├── Header.tsx
│   │   ├── MainCard.tsx
│   │   └── PoolHistoryCard.tsx
│   ├── pages/          # Page components
│   │   ├── HomePage.tsx
│   │   ├── ActivePoolsPage.tsx
│   │   ├── NewPoolPage.tsx
│   │   ├── PoolHistoryPage.tsx
│   │   └── PoolDetailsPage.tsx
│   ├── services/       # API service layer
│   │   └── poolService.ts
│   ├── styles/         # CSS styling
│   ├── hooks/          # Custom React hooks
│   ├── assets/         # Images and static resources
│   ├── App.tsx         # Main application component
│   ├── App.css         # Application styles
│   └── index.tsx       # Application entry point
├── package.json        # Project dependencies
├── tsconfig.json       # TypeScript configuration
└── pom.xml            # Maven configuration (for integration)
```

## Getting Started

### Prerequisites

- Node.js (v16 or higher)
- npm or yarn package manager
- Payback REST API server running (default: `http://localhost:8080`)

### Installation

1. Navigate to the web-client directory:
```bash
cd payback/web-client
```

2. Install dependencies:
```bash
npm install
```

### Running the Application

Start the development server:
```bash
npm start
```

The application will open in your default browser at [http://localhost:3000](http://localhost:3000).

### Available Scripts

- **`npm start`** - Runs the app in development mode
- **`npm test`** - Launches the test runner in interactive watch mode
- **`npm run build`** - Builds the app for production to the `build` folder
- **`npm run eject`** - Ejects from Create React App (one-way operation)

## API Configuration

The web client communicates with the Payback REST API server. The API base URL is automatically configured:

- **Local Development**: `http://localhost:8080/api`
- **Production**: Uses `REACT_APP_API_BASE_URL` environment variable

### Environment Variables

Create a `.env` file in the web-client root directory for custom configuration:

```env
REACT_APP_API_BASE_URL=http://your-api-server-url
```

## API Service

The `poolService` provides methods for interacting with the backend:

- `getAllPools()` - Fetch all expense pools
- `getPoolById(id)` - Fetch a specific pool by ID
- `createPool(name, participants)` - Create a new pool
- `updatePool(pool)` - Update an existing pool
- `settlePool(poolId)` - Calculate and settle a pool

## Testing

### Setup Testing Dependencies

If you encounter missing testing dependencies, install them:
```bash
npm install --save-dev @testing-library/react @testing-library/jest-dom @testing-library/user-event
```

### Running Tests

```bash
# Run all tests
npm test

# Run tests with coverage report
npm test -- --coverage --watchAll=false

# Run specific test file
npm test -- --testPathPattern=ComponentName.test.tsx --watchAll=false

# Run tests in CI mode (non-interactive)
npm test -- --watchAll=false
```

### Test Coverage

The project maintains comprehensive test coverage across:
- **Components**: ActivePoolCard, PoolHistoryCard, Header, MainCard
- **Pages**: PoolDetailsPage, HomePage, ActivePoolsPage, etc.
- **Services**: poolService API layer
- **Custom Hooks**: usePoolData and other utilities

### Testing Technologies

- **Jest** - Test runner and assertion library
- **React Testing Library** - Component testing utilities
- **@testing-library/user-event** - User interaction simulation
- **@testing-library/jest-dom** - Custom Jest matchers for DOM testing

### Troubleshooting Tests

**Common Issues:**

1. **"Cannot find module '@testing-library/react'"**
   ```bash
   npm install --save-dev @testing-library/react @testing-library/jest-dom @testing-library/user-event
   ```

2. **"Cannot find module 'react-router-dom'"**
   ```bash
   npm cache clean --force
   rm -rf node_modules
   npm install
   ```

3. **PowerShell execution policy errors (Windows)**
   - Use Command Prompt (cmd) instead of PowerShell
   - Or run: `Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser`

**Clean Install:**
```bash
npm cache clean --force
rm -rf node_modules
npm install
```

## Integration with Backend

This web client is designed to work with the Payback REST API server. Ensure the server is running before starting the web client:

1. Start the REST API server (port 8080)
2. Start the web client (port 3000)
3. The web client will automatically connect to the API


## Related Documentation

- [Main Payback Documentation](../README.md)
- [User Stories](../USER_STORIES.md)
- [REST API Server](../server/README.md)

