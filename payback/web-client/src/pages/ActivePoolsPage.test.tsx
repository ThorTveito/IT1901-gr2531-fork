/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 */

// Mock the hook and child components
jest.mock('../hooks/usePoolData');
jest.mock('../components/Header', () => () => <header>Header</header>);
jest.mock('../components/ActivePoolCard', () => ({ pool }: any) => <div data-testid={`pool-card-${pool.id}`}>{pool.name}</div>);

import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import ActivePoolsPage from './ActivePoolsPage';
import { usePoolData } from '../hooks/usePoolData';

describe('ActivePoolsPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Component Initialization and Loading States', () => {
    it('shows loading state with proper message', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: true,
        error: null,
        activePools: [],
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/loading active pools/i)).toBeInTheDocument();
      expect(screen.queryByText(/active pools page/i)).not.toBeInTheDocument();
    });

    it('shows loading state with proper structure', () => {
      (usePoolData as jest.Mock).mockReturnValue({ isLoading: true });
      render(<ActivePoolsPage />);
      
      const loadingDiv = screen.getByText(/loading active pools/i).closest('div');
      expect(loadingDiv).toHaveClass('loading');
      expect(loadingDiv?.parentElement).toHaveClass('page-container');
    });

    it('renders header component when not loading', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: [], 
        refetch: jest.fn() 
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText('Header')).toBeInTheDocument();
    });

    it('does not render header component when loading', () => {
      (usePoolData as jest.Mock).mockReturnValue({ isLoading: true });
      render(<ActivePoolsPage />);
      
      expect(screen.queryByText('Header')).not.toBeInTheDocument();
    });
  });

  describe('Error States and Recovery', () => {
    it('shows error message with proper structure', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'Network connection failed', 
        refetch,
        activePools: []
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/error: network connection failed/i)).toBeInTheDocument();
      expect(screen.getByText(/try again/i)).toBeInTheDocument();
      
      const errorDiv = screen.getByText(/error:/i).closest('div');
      expect(errorDiv).toHaveClass('error');
    });

    it('calls refetch when try again button is clicked', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'boom', 
        refetch,
        activePools: []
      });
      render(<ActivePoolsPage />);
      
      const tryAgainButton = screen.getByText(/try again/i);
      fireEvent.click(tryAgainButton);
      
      expect(refetch).toHaveBeenCalledTimes(1);
    });

    it('handles multiple try again clicks', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'connection timeout', 
        refetch,
        activePools: []
      });
      render(<ActivePoolsPage />);
      
      const tryAgainButton = screen.getByText(/try again/i);
      fireEvent.click(tryAgainButton);
      fireEvent.click(tryAgainButton);
      fireEvent.click(tryAgainButton);
      
      expect(refetch).toHaveBeenCalledTimes(3);
    });

    it('shows different error messages correctly', () => {
      const testCases = [
        'Network error',
        'Server unavailable', 
        'Authentication failed',
        '404 Not Found'
      ];
      
      testCases.forEach(errorMessage => {
        const refetch = jest.fn();
        (usePoolData as jest.Mock).mockReturnValue({ 
          isLoading: false, 
          error: errorMessage, 
          refetch,
          activePools: []
        });
        
        const { unmount } = render(<ActivePoolsPage />);
        expect(screen.getByText(new RegExp(`error: ${errorMessage}`, 'i'))).toBeInTheDocument();
        unmount();
      });
    });
  });

  describe('Empty State Handling', () => {
    it('shows message when no pools are available', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: [], 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/no active pools found/i)).toBeInTheDocument();
      expect(screen.getByText(/active pools page \(0 pools\)/i)).toBeInTheDocument();
    });

    it('shows refresh button when no pools', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: [], 
        refetch
      });
      render(<ActivePoolsPage />);
      
      const refreshButton = screen.getByText(/refresh/i);
      expect(refreshButton).toBeInTheDocument();
      
      fireEvent.click(refreshButton);
      expect(refetch).toHaveBeenCalledTimes(1);
    });

    it('has proper page structure when empty', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: [], 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText('Header')).toBeInTheDocument();
      
      // Check for the page container class exists
      const containers = document.getElementsByClassName('page-container');
      expect(containers.length).toBeGreaterThan(0);
    });
  });

  describe('Pool Display and Interaction', () => {
    it('renders single pool correctly', () => {
      const pools = [{ id: '1', name: 'Trip to Paris', active: true }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/active pools page \(1 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText('Trip to Paris')).toBeInTheDocument();
      expect(screen.getByTestId('pool-card-1')).toBeInTheDocument();
    });

    it('renders multiple pools correctly', () => {
      const pools = [
        { id: '1', name: 'Trip to Paris', active: true }, 
        { id: '2', name: 'Office Party', active: true },
        { id: '3', name: 'Weekend Getaway', active: true }
      ];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/active pools page \(3 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText('Trip to Paris')).toBeInTheDocument();
      expect(screen.getByText('Office Party')).toBeInTheDocument();
      expect(screen.getByText('Weekend Getaway')).toBeInTheDocument();
      
      expect(screen.getByTestId('pool-card-1')).toBeInTheDocument();
      expect(screen.getByTestId('pool-card-2')).toBeInTheDocument();
      expect(screen.getByTestId('pool-card-3')).toBeInTheDocument();
    });

    it('handles pools with special characters in names', () => {
      const pools = [
        { id: '1', name: 'João\'s Birthday Party! 🎉', active: true },
        { id: '2', name: 'Café & Bücher (Book Club)', active: true }
      ];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText('João\'s Birthday Party! 🎉')).toBeInTheDocument();
      expect(screen.getByText('Café & Bücher (Book Club)')).toBeInTheDocument();
    });

    it('handles pools with very long names', () => {
      const pools = [{
        id: '1', 
        name: 'This is a very long pool name that might cause layout issues if not handled properly in the UI components', 
        active: true 
      }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/this is a very long pool name/i)).toBeInTheDocument();
    });
  });

  describe('Refresh Functionality', () => {
    it('shows and triggers refresh button correctly', () => {
      const refetch = jest.fn();
      const pools = [{ id: '1', name: 'Test Pool', active: true }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch
      });
      render(<ActivePoolsPage />);
      
      const refreshButton = screen.getByText(/refresh/i);
      expect(refreshButton).toBeInTheDocument();
      
      fireEvent.click(refreshButton);
      expect(refetch).toHaveBeenCalledTimes(1);
    });

    it('handles rapid refresh button clicks', () => {
      const refetch = jest.fn();
      const pools = [{ id: '1', name: 'Test Pool', active: true }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch
      });
      render(<ActivePoolsPage />);
      
      const refreshButton = screen.getByText(/refresh/i);
      
      // Rapid clicks
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      
      expect(refetch).toHaveBeenCalledTimes(3);
    });
  });

  describe('Edge Cases and Stress Tests', () => {
    it('handles undefined activePools gracefully', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: undefined, 
        refetch: jest.fn()
      });
      
      expect(() => render(<ActivePoolsPage />)).not.toThrow();
    });

    it('handles null activePools gracefully', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: null, 
        refetch: jest.fn()
      });
      
      expect(() => render(<ActivePoolsPage />)).not.toThrow();
    });

    it('handles large number of pools', () => {
      const pools = Array.from({ length: 100 }, (_, i) => ({ 
        id: `${i + 1}`, 
        name: `Pool ${i + 1}`, 
        active: true 
      }));
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      
      expect(() => render(<ActivePoolsPage />)).not.toThrow();
      
      expect(screen.getByText(/active pools page \(100 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText('Pool 1')).toBeInTheDocument();
      expect(screen.getByText('Pool 100')).toBeInTheDocument();
    });

    it('handles pools with missing required properties', () => {
      const pools = [
        { id: '1', name: '', active: true }, // Empty name
        { id: '', name: 'No ID Pool', active: true }, // Empty ID
        { name: 'Missing ID', active: true } // Missing ID property
      ] as any;
      
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      
      expect(() => render(<ActivePoolsPage />)).not.toThrow();
    });
  });

  describe('Component State Transitions', () => {
    it('transitions from loading to loaded state', () => {
      // Initial loading state
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: true,
        error: null,
        activePools: [],
        refetch: jest.fn()
      });
      const { rerender } = render(<ActivePoolsPage />);
      expect(screen.getByText(/loading active pools/i)).toBeInTheDocument();
      
      // Transition to loaded state
      const pools = [{ id: '1', name: 'Test Pool', active: true }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      rerender(<ActivePoolsPage />);
      
      expect(screen.queryByText(/loading active pools/i)).not.toBeInTheDocument();
      expect(screen.getByText(/active pools page \(1 pools\)/i)).toBeInTheDocument();
    });

    it('transitions from error to loaded state', () => {
      // Initial error state
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'Pool fetch failed', 
        refetch: jest.fn(),
        activePools: []
      });
      const { rerender } = render(<ActivePoolsPage />);
      
      expect(screen.getByText(/error: pool fetch failed/i)).toBeInTheDocument();
      
      // Transition to loaded state
      const pools = [{ id: '1', name: 'Test Pool', active: true }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: pools, 
        refetch: jest.fn()
      });
      rerender(<ActivePoolsPage />);
      
      expect(screen.queryByText(/error:/i)).not.toBeInTheDocument();
      expect(screen.getByText(/active pools page \(1 pools\)/i)).toBeInTheDocument();
    });
  });
});
