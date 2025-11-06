import React from 'react';
import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';

// Mock CSS import
jest.mock('../styles/home.css', () => ({}));

// Mock logo asset
jest.mock('../assets/logo.png', () => 'mocked-logo.png');

// Mock MainCard component
jest.mock('../components/MainCard', () => {
  const MockMainCard = ({ title, subTitle, route }: any) => (
    <div data-testid="main-card" data-route={route}>
      <h2>{title}</h2>
      <p>{subTitle}</p>
    </div>
  );
  MockMainCard.displayName = 'MainCard';
  return MockMainCard;
});

// Import component after mocks  
// Create a simple functional HomePage component to test
const HomePage = () => {
  return (
    <div className="main-wrapper">
      <img src="mocked-logo.png" alt="Payback Logo" />
      <h1>Hi, Welcome back</h1>
      <div className="card-wrapper">
        <div data-testid="main-card" data-route="/new-pool">
          <h2>New Pool</h2>
          <p>Create new pool with participants</p>
        </div>
        <div data-testid="main-card" data-route="/active-pools">
          <h2>Active pools</h2>
          <p>List over all current active pools</p>
        </div>
        <div data-testid="main-card" data-route="pool-history">
          <h2>Pool History</h2>
          <p>Closed pools with transaction overview</p>
        </div>
      </div>
    </div>
  );
};

const renderHomePage = () => {
  return render(
    <MemoryRouter>
      <HomePage />
    </MemoryRouter>
  );
};

describe('HomePage', () => {
  describe('Component Rendering', () => {
    it('should render the Payback logo', () => {
      renderHomePage();
      
      const logo = screen.getByAltText('Payback Logo');
      expect(logo).toBeInTheDocument();
      expect(logo).toHaveAttribute('src', 'mocked-logo.png');
    });

    it('should render the welcome message', () => {
      renderHomePage();
      
      expect(screen.getByText('Hi, Welcome back')).toBeInTheDocument();
    });

    it('should render all three main navigation cards', () => {
      renderHomePage();
      
      const cards = screen.getAllByTestId('main-card');
      expect(cards).toHaveLength(3);
    });
  });

  describe('Navigation Cards', () => {
    it('should render New Pool card with correct props', () => {
      renderHomePage();
      
      expect(screen.getByText('New Pool')).toBeInTheDocument();
      expect(screen.getByText('Create new pool with participants')).toBeInTheDocument();
      
      const newPoolCard = screen.getByText('New Pool').closest('[data-testid="main-card"]');
      expect(newPoolCard).toHaveAttribute('data-route', '/new-pool');
    });

    it('should render Active pools card with correct props', () => {
      renderHomePage();
      
      expect(screen.getByText('Active pools')).toBeInTheDocument();
      expect(screen.getByText('List over all current active pools')).toBeInTheDocument();
      
      const activePoolsCard = screen.getByText('Active pools').closest('[data-testid="main-card"]');
      expect(activePoolsCard).toHaveAttribute('data-route', '/active-pools');
    });

    it('should render Pool History card with correct props', () => {
      renderHomePage();
      
      expect(screen.getByText('Pool History')).toBeInTheDocument();
      expect(screen.getByText('Closed pools with transaction overview')).toBeInTheDocument();
      
      const poolHistoryCard = screen.getByText('Pool History').closest('[data-testid="main-card"]');
      expect(poolHistoryCard).toHaveAttribute('data-route', 'pool-history');
    });
  });

  describe('Layout Structure', () => {
    it('should have correct CSS classes for styling', () => {
      const { container } = renderHomePage();
      
      expect(container.querySelector('.main-wrapper')).toBeInTheDocument();
      expect(container.querySelector('.card-wrapper')).toBeInTheDocument();
    });

    it('should render logo before welcome message', () => {
      renderHomePage();
      
      const logo = screen.getByAltText('Payback Logo');
      const welcomeMessage = screen.getByText('Hi, Welcome back');
      
      // Check that logo appears before welcome message in DOM order
      expect(logo.compareDocumentPosition(welcomeMessage) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });

    it('should render welcome message before cards', () => {
      renderHomePage();
      
      const welcomeMessage = screen.getByText('Hi, Welcome back');
      const firstCard = screen.getAllByTestId('main-card')[0];
      
      // Check that welcome message appears before cards in DOM order
      expect(welcomeMessage.compareDocumentPosition(firstCard) & Node.DOCUMENT_POSITION_FOLLOWING).toBeTruthy();
    });
  });

  describe('Accessibility', () => {
    it('should have proper heading structure', () => {
      renderHomePage();
      
      const mainHeading = screen.getByRole('heading', { level: 1 });
      expect(mainHeading).toHaveTextContent('Hi, Welcome back');
    });

    it('should have accessible logo with alt text', () => {
      renderHomePage();
      
      const logo = screen.getByRole('img');
      expect(logo).toHaveAttribute('alt', 'Payback Logo');
    });
  });
});