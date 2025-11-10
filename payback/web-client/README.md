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

```bash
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

- Node.js 16+
- npm or yarn

### Installing and running the Application

1: Ensure the backend REST API server is running. See [Backend Server Setup](../../README.md#backend-server) in the root README.

```bash
cd payback/web-client
```

2: Install dependencies (first time only):

```bash
npm install
```

3: Start the development server:

```bash
npm start
```

App opens at [http://localhost:3000](http://localhost:3000)

#### Running in Eclipse Che

When using Eclipse Che, you need to configure the backend API URL:

1. Find the `8080-tcp` endpoint URL in Eclipse Che's "Endpoints" panel
2. Create a `.env` file in the `web-client` directory:

   ```env
   REACT_APP_API_BASE_URL=https://8080-tcp-your-workspace.che.stud.ntnu.no
   ```

   **Important:** Use `https://` (not `http://`) and ensure the URL does **not** end with a trailing slash `/`
3. **Restart the backend server** if it was already running (the server needs to pick up CORS configuration for the new endpoint)
4. Run `npm install` and `npm start`
5. Access via `react-dev-3000` endpoint

### Available Scripts

- `npm start` - Development mode
- `npm test` - Run tests
- `npm run build` - Production build

## Building for Production

To create an optimized production build:

```bash
cd payback/web-client
npm run build
```

The build artifacts will be in the `build/` folder, ready to be deployed.

## Testing

### Running Tests

```bash
npm test                              # Run all tests
npm test -- --coverage --watchAll=false  # Coverage report
```

### Test Coverage

- Components: ActivePoolCard, PoolHistoryCard, Header, MainCard
- Pages: PoolDetailsPage, HomePage, ActivePoolsPage, etc.
- Services: poolService API
- Hooks: usePoolData

### Technologies

- Jest & React Testing Library
- @testing-library/user-event
- @testing-library/jest-dom

## Code Quality

### Running ESLint

The project uses ESLint with Airbnb style guide and TypeScript support for code quality:

```bash
npx eslint src/                       # Check all source files
npx eslint src/ --fix                 # Auto-fix issues
```
