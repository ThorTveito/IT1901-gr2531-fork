/**
 * --------------------------------------------------------------------------
 * ActivePoolsPage Component Test Suite
 * 
 * This suite tests the ActivePoolsPage component's behavior and interactions.
 * --------------------------------------------------------------------------
 * These 23 tests cover the behavior of ActivePoolsPage, including:
 * - Initial loading states
 * - Error handling and recovery
 * - Empty states
 * - Rendering of pools and interaction with them
 * - Refresh functionality
 * - Edge cases such as missing properties and large datasets
 * - UI transitions between states
 * --------------------------------------------------------------------------
 * Created with the help of Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure 
 * robust testing coverage and proper UI component verification.
 * --------------------------------------------------------------------------
 */

// Mock the hook and child components
jest.mock('../hooks/usePoolData');
jest.mock('../components/Header', () => () => <header>Header</header>);
jest.mock('../components/ActivePoolCard', () => ({ pool }: any) => <div data-testid={`pool-card-${pool.id}`}>{pool.name}</div>);

import { render, screen, fireEvent } from '@testing-library/react';
import ActivePoolsPage from './ActivePoolsPage';
import usePoolData from '../hooks/usePoolData';

// Get the mocked version
const mockedUsePoolData = usePoolData as jest.MockedFunction<typeof usePoolData>;

describe('ActivePoolsPage', () => {
  beforeEach(() => {
    jest.clearAllMocks();
  });

  describe('Component Initialization and Loading States', () => {

    // Tests that the loading message appears when data is being fetched
    it('shows loading state with proper message', () => {
      mockedUsePoolData.mockReturnValue({ 
        pools: [],
        isLoading: true,
        error: null,
        activePools: [],
        inactivePools: [],
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText(/loading active pools/i)).toBeInTheDocument();
      expect(screen.queryByText(/active pools page/i)).not.toBeInTheDocument();
    });

    // Tests that loading UI has correct structural classes
    it('shows loading state with proper structure', () => {
      (usePoolData as jest.Mock).mockReturnValue({ isLoading: true });
      render(<ActivePoolsPage />);
      
      const loadingDiv = screen.getByText(/loading active pools/i).closest('div');
      expect(loadingDiv).toHaveClass('loading');
      expect(loadingDiv?.parentElement).toHaveClass('page-container');
    });

    // Tests that the header renders only when not loading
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

    // Tests that the header is hidden while loading
    it('does not render header component when loading', () => {
      (usePoolData as jest.Mock).mockReturnValue({ isLoading: true });
      render(<ActivePoolsPage />);
      
      expect(screen.queryByText('Header')).not.toBeInTheDocument();
    });
  });

  describe('Error States and Recovery', () => {

    // Tests that an error message and retry option are shown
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

    // Tests that clicking the retry button triggers refetch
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

    // Tests that multiple retry clicks each trigger refetch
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

    // Tests that different errors are displayed correctly
    it('shows different error messages correctly', () => {
      const testCases = [
        'Network error',
        'Server unavailable', 
        'Authentication failed',
        '404 Not Found'
      ];
      
      for (const errorMessage of testCases) {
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
      }
    });
  });

  describe('Empty State Handling', () => {

    // Tests that a clear message is shown when no pools exist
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

    // Tests that refresh works in empty state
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

    // Tests that the page container always renders correctly
    it('has proper page structure when empty', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: [], 
        refetch: jest.fn()
      });
      render(<ActivePoolsPage />);
      
      expect(screen.getByText('Header')).toBeInTheDocument();
      
      const containers = document.getElementsByClassName('page-container');
      expect(containers.length).toBeGreaterThan(0);
    });
  });

  describe('Pool Display and Interaction', () => {

    // Tests that a single pool is rendered correctly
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

    // Tests that multiple pools render correctly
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

    // Tests that special characters and accents render correctly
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

    // Tests that long names do not break rendering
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

    // Tests that refresh button triggers refetch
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

    // Tests that multiple rapid refresh clicks each trigger refetch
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
      
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      fireEvent.click(refreshButton);
      
      expect(refetch).toHaveBeenCalledTimes(3);
    });
  });

  describe('Edge Cases and Stress Tests', () => {

    // Tests that undefined activePools does not break rendering
    it('handles undefined activePools gracefully', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: undefined, 
        refetch: jest.fn()
      });
      
      expect(() => render(<ActivePoolsPage />)).not.toThrow();
    });

    // Tests that null activePools also does not break rendering
    it('handles null activePools gracefully', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: null, 
        activePools: null, 
        refetch: jest.fn()
      });
      
      expect(() => render(<ActivePoolsPage />)).not.toThrow();
    });

    // Tests that a very large number of pools can be rendered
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

    // Tests that incomplete pool objects do not cause crashes
    it('handles pools with missing required properties', () => {
      const pools = [
        { id: '1', name: '', active: true },
        { id: '', name: 'No ID Pool', active: true },
        { name: 'Missing ID', active: true }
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

    // Tests that the UI transitions correctly from loading to loaded
    it('transitions from loading to loaded state', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: true,
        error: null,
        activePools: [],
        refetch: jest.fn()
      });
      const { rerender } = render(<ActivePoolsPage />);
      expect(screen.getByText(/loading active pools/i)).toBeInTheDocument();
      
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

    // Tests transition from error state to a successful loaded state
    it('transitions from error to loaded state', () => {
      (usePoolData as jest.Mock).mockReturnValue({ 
        isLoading: false, 
        error: 'Pool fetch failed', 
        refetch: jest.fn(),
        activePools: []
      });
      const { rerender } = render(<ActivePoolsPage />);
      
      expect(screen.getByText(/error: pool fetch failed/i)).toBeInTheDocument();
      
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
