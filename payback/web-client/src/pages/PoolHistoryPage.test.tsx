/**
 * --------------------------------------------------------------------------
 * PoolHistoryPage Component Test Suite
 * 
 * This suite tests the PoolHistoryPage component's behavior and interactions.
 * --------------------------------------------------------------------------
 * These 26 tests cover PoolHistoryPage behaviour including:
 * - Component rendering and initial loading state
 * - Error states and retry/refetch handling
 * - Empty state and page structure
 * - Rendering of historical pools (single, multiple, special characters, long names)
 * - Refresh functionality and rapid interaction behavior
 * - Edge cases: undefined/null/malformed pool arrays and large lists
 * - Component state transitions between loading, error and populated states
 * --------------------------------------------------------------------------
 * Created with the help of Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 * --------------------------------------------------------------------------
 */

 // Mock hooks and components
jest.mock('../hooks/usePoolData');
jest.mock('../components/Header', () => () => <header>Header</header>);
jest.mock('../components/PoolHistoryCard', () => ({ pool }: any) => <div data-testid={`history-card-${pool.id}`}>{pool.name}</div>);

import { render, screen, fireEvent } from '@testing-library/react';
import PoolHistoryPage from './PoolHistoryPage';
import { usePoolData } from '../hooks/usePoolData';

describe('PoolHistoryPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  /**
   * Component Initialization and Loading States
   * - Verify loading UI, presence/absence of Header and DOM structure
   */
  describe('Component Initialization and Loading States', () => {
    // Test: Loading: shows loading message and hides main page title
    it('shows loading state with proper message', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: true,
        error: null,
        inactivePools: [],
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText(/loading pool history/i)).toBeInTheDocument();
      expect(screen.queryByText(/pool history page/i)).not.toBeInTheDocument();
    });

    // Test: Loading: verifies DOM classes and container structure while loading
    it('shows loading state with proper structure', () => {
      (usePoolData as jest.Mock).mockReturnValue({ isLoading: true });
      render(<PoolHistoryPage />);
      
      const loadingDiv = screen.getByText(/loading pool history/i).closest('div');
      expect(loadingDiv).toHaveClass('loading');
      expect(loadingDiv?.parentElement).toHaveClass('page-container');
    });

    // Test: When not loading, Header component should render
    it('renders header component when not loading', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: [], 
        refetch: jest.fn() 
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText('Header')).toBeInTheDocument();
    });

    // Test: When loading, Header should be omitted from DOM
    it('does not render header component when loading', () => {
      (usePoolData as jest.Mock).mockReturnValue({ isLoading: true });
      render(<PoolHistoryPage />);
      
      expect(screen.queryByText('Header')).not.toBeInTheDocument();
    });
  });

  /**
   * Error States and Recovery
   * - Validate error messages, structure and refetch interactions
   */
  describe('Error States and Recovery', () => {
    // Test: Shows descriptive error message and Try Again control
    it('shows error message with proper structure', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'Database connection failed', 
        refetch,
        inactivePools: []
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText(/error: database connection failed/i)).toBeInTheDocument();
      expect(screen.getByText(/try again/i)).toBeInTheDocument();
      
      const errorDiv = screen.getByText(/error:/i).closest('div');
      expect(errorDiv).toHaveClass('error');
    });

    // Test: Clicking "Try again" triggers refetch once
    it('calls refetch when try again button is clicked', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'err', 
        refetch,
        inactivePools: []
      });
      render(<PoolHistoryPage />);
      
      const tryAgainButton = screen.getByText(/try again/i);
      fireEvent.click(tryAgainButton);
      
      expect(refetch).toHaveBeenCalledTimes(1);
    });

    // Test: Multiple clicks call refetch multiple times
    it('handles multiple try again clicks', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'server timeout', 
        refetch,
        inactivePools: []
      });
      render(<PoolHistoryPage />);
      
      const tryAgainButton = screen.getByText(/try again/i);
      fireEvent.click(tryAgainButton);
      fireEvent.click(tryAgainButton);
      fireEvent.click(tryAgainButton);
      
      expect(refetch).toHaveBeenCalledTimes(3);
    });

    // Test: Different error messages are displayed as provided by hook
    it('shows different error messages correctly', () => {
      const testCases = [
        'Authentication expired',
        'Server maintenance', 
        'Data not found',
        '500 Internal Server Error'
      ];
      
      for (const errorMessage of testCases) {
        const refetch = jest.fn();
        (usePoolData as jest.Mock).mockReturnValue({ 
          isLoading: false, 
          error: errorMessage, 
          refetch,
          inactivePools: []
        });
        
        const { unmount } = render(<PoolHistoryPage />);
        expect(screen.getByText(new RegExp(`error: ${errorMessage}`, 'i'))).toBeInTheDocument();
        unmount();
      }
    });
  });

  /**
   * Empty State Handling
   * - When there are no inactive pools: messages, refresh control and structure
   */
  describe('Empty State Handling', () => {
    // Test: When no completed pools, clear message and count should show
    it('shows message when no completed pools are available', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: [], 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText(/no completed pools found/i)).toBeInTheDocument();
      expect(screen.getByText(/pool history page \(0 pools\)/i)).toBeInTheDocument();
    });

    // Test: Refresh button should be present and call refetch
    it('shows refresh button when no pools', () => {
      const refetch = jest.fn();
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: [], 
        refetch
      });
      render(<PoolHistoryPage />);
      
      const refreshButton = screen.getByText(/refresh/i);
      expect(refreshButton).toBeInTheDocument();
      
      fireEvent.click(refreshButton);
      expect(refetch).toHaveBeenCalledTimes(1);
    });

    // Test: Page and container structure should be present when empty
    it('has proper page structure when empty', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: [], 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText('Header')).toBeInTheDocument();
      
      // Check for the page container class exists
      const containers = document.getElementsByClassName('page-container');
      expect(containers.length).toBeGreaterThan(0);
    });
  });

  /**
   * Pool History Display and Interaction
   * - Rendering of one or many history cards, special names and length handling
   */
  describe('Pool History Display and Interaction', () => {
    // Single historical pool renders title, count and card
    it('renders single completed pool correctly', () => {
      const pools = [{ id: '1', name: 'Completed Trip', active: false }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText(/pool history page \(1 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText('Completed Trip')).toBeInTheDocument();
      expect(screen.getByTestId('history-card-1')).toBeInTheDocument();
    });

    // Test: Multiple historical pools render all titles and cards
    it('renders multiple completed pools correctly', () => {
      const pools = [
        { id: '1', name: 'Vegas Trip 2023', active: false }, 
        { id: '2', name: 'Company Retreat', active: false },
        { id: '3', name: 'Birthday Celebration', active: false },
        { id: '4', name: 'Holiday Party', active: false }
      ];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText(/pool history page \(4 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText('Vegas Trip 2023')).toBeInTheDocument();
      expect(screen.getByText('Company Retreat')).toBeInTheDocument();
      expect(screen.getByText('Birthday Celebration')).toBeInTheDocument();
      expect(screen.getByText('Holiday Party')).toBeInTheDocument();
      
      expect(screen.getByTestId('history-card-1')).toBeInTheDocument();
      expect(screen.getByTestId('history-card-2')).toBeInTheDocument();
      expect(screen.getByTestId('history-card-3')).toBeInTheDocument();
      expect(screen.getByTestId('history-card-4')).toBeInTheDocument();
    });

    // Test: Names with unicode/special characters should render correctly
    it('handles pools with special characters in names', () => {
      const pools = [
        { id: '1', name: 'María\'s Quinceañera 💃', active: false },
        { id: '2', name: 'Café & Concert (Classical)', active: false }
      ];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText('María\'s Quinceañera 💃')).toBeInTheDocument();
      expect(screen.getByText('Café & Concert (Classical)')).toBeInTheDocument();
    });

    // Test: Very long pool names should be handled by the UI and still present in DOM
    it('handles pools with very long names', () => {
      const pools = [{
        id: '1', 
        name: 'Annual company-wide team building retreat and conference in the mountains with various activities and workshops', 
        active: false 
      }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText(/annual company-wide team building/i)).toBeInTheDocument();
    });

    // Test: Short / minimal names should still render without error
    it('handles pools with empty or minimal names', () => {
      const pools = [
        { id: '1', name: 'A', active: false },
        { id: '2', name: '1', active: false },
        { id: '3', name: '🎉', active: false }
      ];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      render(<PoolHistoryPage />);
      
      expect(screen.getByText('A')).toBeInTheDocument();
      expect(screen.getByText('1')).toBeInTheDocument();
      expect(screen.getByText('🎉')).toBeInTheDocument();
    });
  });

  /**
   * Refresh Functionality
   * - Refresh button behavior including rapid clicks
   */
  describe('Refresh Functionality', () => {
    // Test: Refresh button visible and triggers refetch once per click
    it('shows and triggers refresh button correctly', () => {
      const refetch = jest.fn();
      const pools = [{ id: '1', name: 'Settled Pool', active: false }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch
      });
      render(<PoolHistoryPage />);
      
      const refreshButton = screen.getByText(/refresh/i);
      expect(refreshButton).toBeInTheDocument();
      
      fireEvent.click(refreshButton);
      expect(refetch).toHaveBeenCalledTimes(1);
    });

    // Test: Multiple rapid clicks should call refetch multiple times
    it('handles rapid refresh button clicks', () => {
      const refetch = jest.fn();
      const pools = [{ id: '1', name: 'Test History', active: false }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch
      });
      render(<PoolHistoryPage />);
      
      const refreshButton = screen.getByText(/refresh/i);
      
      // Rapid clicks
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      
      expect(refetch).toHaveBeenCalledTimes(4);
    });
  });

  /**
   * Edge Cases and Stress Tests
   * - Ensure component is resilient to undefined/null/malformed data and scale
   */
  describe('Edge Cases and Stress Tests', () => {
    // Test: undefined inactivePools should not throw
    it('handles undefined inactivePools gracefully', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: undefined, 
        refetch: jest.fn()
      });
      
      expect(() => render(<PoolHistoryPage />)).not.toThrow();
    });

    // Test: null inactivePools should not throw
    it('handles null inactivePools gracefully', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: null, 
        refetch: jest.fn()
      });
      
      expect(() => render(<PoolHistoryPage />)).not.toThrow();
    });

    // Test: Large lists should render without error and show correct counts
    it('handles large number of historical pools', () => {
      const pools = Array.from({ length: 50 }, (_, i) => ({ 
        id: `history-${i + 1}`, 
        name: `Historical Pool ${i + 1}`, 
        active: false 
      }));
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      
      expect(() => render(<PoolHistoryPage />)).not.toThrow();
      
      expect(screen.getByText(/pool history page \(50 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText('Historical Pool 1')).toBeInTheDocument();
      expect(screen.getByText('Historical Pool 50')).toBeInTheDocument();
    });

    // Test: Pools missing properties should not crash rendering
    it('handles pools with missing required properties', () => {
      const pools = [
        { id: '1', name: '', active: false }, // Empty name
        { id: '', name: 'No ID History', active: false }, // Empty ID
        { name: 'Missing ID History', active: false } // Missing ID property
      ] as any;
      
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      
      expect(() => render(<PoolHistoryPage />)).not.toThrow();
    });

    // Test: Mixed types inside the array should not break the page
    it('handles mixed data types in pool array', () => {
      const pools = [
        { id: '1', name: 'Valid Pool', active: false },
        null,
        undefined,
        { id: '2', name: 'Another Valid Pool', active: false }
      ] as any;
      
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      
      expect(() => render(<PoolHistoryPage />)).not.toThrow();
    });
  });

  /**
   * Component State Transitions
   * - Verify transitions between loading, error and populated states using rerender
   */
  describe('Component State Transitions', () => {
    // Test: Loading -> Loaded transition: loading message removed, page shown
    it('transitions from loading to loaded state', () => {
      // Initial loading state
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: true,
        error: null,
        inactivePools: [],
        refetch: jest.fn()
      });
      const { rerender } = render(<PoolHistoryPage />);
      expect(screen.getByText(/loading pool history/i)).toBeInTheDocument();
      
      // Transition to loaded state
      const pools = [{ id: '1', name: 'Finished Pool', active: false }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      rerender(<PoolHistoryPage />);
      
      expect(screen.queryByText(/loading pool history/i)).not.toBeInTheDocument();
      expect(screen.getByText(/pool history page \(1 pools\)/i)).toBeInTheDocument();
    });

    // Test: Error -> Loaded transition: error removed and page shown
    it('transitions from error to loaded state', () => {
      // Initial error state
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'History fetch failed', 
        refetch: jest.fn(),
        inactivePools: []
      });
      const { rerender } = render(<PoolHistoryPage />);
      
      expect(screen.getByText(/error: history fetch failed/i)).toBeInTheDocument();
      
      // Transition to loaded state
      const pools = [{ id: '1', name: 'Recovered Pool', active: false }];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      rerender(<PoolHistoryPage />);
      
      expect(screen.queryByText(/error:/i)).not.toBeInTheDocument();
      expect(screen.getByText(/pool history page \(1 pools\)/i)).toBeInTheDocument();
    });

    // Test: Populated -> Empty transition: count and empty message update
    it('transitions from populated to empty state', () => {
      // Initial populated state
      const pools = [
        { id: '1', name: 'Pool One', active: false },
        { id: '2', name: 'Pool Two', active: false }
      ];
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: pools, 
        refetch: jest.fn()
      });
      const { rerender } = render(<PoolHistoryPage />);
      expect(screen.getByText(/pool history page \(2 pools\)/i)).toBeInTheDocument();
      
      // Transition to empty state
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        inactivePools: [], 
        refetch: jest.fn()
      });
      rerender(<PoolHistoryPage />);
      
      expect(screen.getByText(/pool history page \(0 pools\)/i)).toBeInTheDocument();
      expect(screen.getByText(/no completed pools found/i)).toBeInTheDocument();
    });
  });
});