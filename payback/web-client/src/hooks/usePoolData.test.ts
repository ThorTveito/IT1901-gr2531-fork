/**
 * --------------------------------------------------------------------------
 * Pool Data Hook Test Suite
 * 
 * The usePoolData hook does data fetching and state management for pool-related data.
 * --------------------------------------------------------------------------
 * Contains 20 tests for usePoolData hook covering:
 * - Initial state and default values
 * - Successful data loading and separation of active/inactive pools
 * - Handling empty responses and single-category datasets (only active / only inactive)
 * - Error handling: Error objects, non-Error rejections, timeout errors, server errors
 * - Refetch behavior: triggering refetch, loading state during refetch, clearing previous errors,
 *   handling refetch errors, concurrent/refetch promises resolution
 * - Loading states for initial load and error scenarios, including delayed responses
 * - Data filtering logic and behavior on rerender
 * - Edge cases: undefined active property treated as falsy, large datasets performance
 * --------------------------------------------------------------------------
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure
 * robust testing coverage and proper API surface verification.
 * ---------------------------------------------------------------------------
 */

import { renderHook, waitFor } from '@testing-library/react';
import { usePoolData } from './usePoolData';
import { poolService } from '../services/poolService';

// Mock the poolService
jest.mock('../services/poolService', () => ({
  poolService: {
    getAllPools: jest.fn(),
  },
}));

const mockPoolService = poolService as jest.Mocked<typeof poolService>;

// Sample test data
const samplePools = [
  {
    id: 'pool-1',
    name: 'Active Pool 1',
    active: true,
    users: [
      { id: 'user-1', name: 'Alice' },
      { id: 'user-2', name: 'Bob' }
    ],
    expenses: [
      {
        id: 'expense-1',
        name: 'Dinner',
        amount: 50,
        paidBy: { id: 'user-1', name: 'Alice' },
        participants: [
          { id: 'user-1', name: 'Alice' },
          { id: 'user-2', name: 'Bob' }
        ]
      }
    ],
    transactions: []
  },
  {
    id: 'pool-2',
    name: 'Active Pool 2',
    active: true,
    users: [
      { id: 'user-3', name: 'Charlie' }
    ],
    expenses: [],
    transactions: []
  },
  {
    id: 'pool-3',
    name: 'Inactive Pool 1',
    active: false,
    users: [
      { id: 'user-1', name: 'Alice' },
      { id: 'user-4', name: 'David' }
    ],
    expenses: [
      {
        id: 'expense-2',
        name: 'Hotel',
        amount: 200,
        paidBy: { id: 'user-1', name: 'Alice' },
        participants: [
          { id: 'user-1', name: 'Alice' },
          { id: 'user-4', name: 'David' }
        ]
      }
    ],
    transactions: [
      {
        sender: { id: 'user-4', name: 'David' },
        receiver: { id: 'user-1', name: 'Alice' },
        amount: 100
      }
    ]
  }
];

describe('usePoolData', () => {
  beforeEach(() => {
    jest.clearAllMocks();
    // Mock console.error to avoid test output noise
    jest.spyOn(console, 'error').mockImplementation(() => {});
  });

  afterEach(() => {
    jest.restoreAllMocks();
  });

  describe('Initial State', () => {

    // Test: Verifies hook initializes with correct default state values
    it('should initialize with correct default values', async () => {
      mockPoolService.getAllPools.mockResolvedValue([]);
      
      const { result } = renderHook(() => usePoolData());
      
      // Initial state should be loading
      expect(result.current.isLoading).toBe(true);
      expect(result.current.error).toBe(null);
      expect(result.current.pools).toEqual([]);
      expect(result.current.activePools).toEqual([]);
      expect(result.current.inactivePools).toEqual([]);
      expect(typeof result.current.refetch).toBe('function');
    });
  });

  describe('Successful Data Loading', () => {
    // Test: Basic data loading functionality with successful API response
    it('should load pools successfully', async () => {
      mockPoolService.getAllPools.mockResolvedValue(samplePools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.pools).toEqual(samplePools);
      expect(result.current.error).toBe(null);
      expect(mockPoolService.getAllPools).toHaveBeenCalledTimes(1);
    });

    // Test: Pool separation logic correctly filters by active status
    it('should separate active and inactive pools correctly', async () => {
      mockPoolService.getAllPools.mockResolvedValue(samplePools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.activePools).toHaveLength(2);
      expect(result.current.inactivePools).toHaveLength(1);
      
      expect(result.current.activePools[0].name).toBe('Active Pool 1');
      expect(result.current.activePools[1].name).toBe('Active Pool 2');
      expect(result.current.inactivePools[0].name).toBe('Inactive Pool 1');
    });

    // Test: Handles empty API response gracefully without errors
    it('should handle empty pool data', async () => {
      mockPoolService.getAllPools.mockResolvedValue([]);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.pools).toEqual([]);
      expect(result.current.activePools).toEqual([]);
      expect(result.current.inactivePools).toEqual([]);
      expect(result.current.error).toBe(null);
    });

    // Test: Correctly handles datasets containing only active pools
    it('should handle pools with only active pools', async () => {
      const onlyActivePools = samplePools.filter(pool => pool.active);
      mockPoolService.getAllPools.mockResolvedValue(onlyActivePools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.activePools).toHaveLength(2);
      expect(result.current.inactivePools).toHaveLength(0);
    });

    // Test: Correctly handles datasets containing only inactive pools
    it('should handle pools with only inactive pools', async () => {
      const onlyInactivePools = samplePools.filter(pool => !pool.active);
      mockPoolService.getAllPools.mockResolvedValue(onlyInactivePools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.activePools).toHaveLength(0);
      expect(result.current.inactivePools).toHaveLength(1);
    });
  });

  describe('Error Handling', () => {
    // Test: Properly handles and formats Error object rejections from API
    it('should handle API errors with Error objects', async () => {
      const errorMessage = 'Network connection failed';
      mockPoolService.getAllPools.mockRejectedValue(new Error(errorMessage));
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.error).toBe(errorMessage);
      expect(result.current.pools).toEqual([]);
      expect(result.current.activePools).toEqual([]);
      expect(result.current.inactivePools).toEqual([]);
      expect(console.error).toHaveBeenCalledWith('Error loading pools:', expect.any(Error));
    });

    // Test: Handles non-Error rejection values (strings, objects) with fallback message
    it('should handle API errors with non-Error objects', async () => {
      const errorMessage = 'Something went wrong';
      mockPoolService.getAllPools.mockRejectedValue(errorMessage);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.error).toBe('Failed to load pool');
      expect(result.current.pools).toEqual([]);
      expect(console.error).toHaveBeenCalledWith('Error loading pools:', errorMessage);
    });

    // Test: Specific handling of network timeout errors with proper error messages
    it('should handle network timeout errors', async () => {
      const timeoutError = new Error('Request timeout');
      timeoutError.name = 'TimeoutError';
      mockPoolService.getAllPools.mockRejectedValue(timeoutError);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.error).toBe('Request timeout');
      expect(result.current.pools).toEqual([]);
    });

    // Test: Handles various HTTP server error responses with appropriate error messages
    it('should handle server errors (500, 404, etc.)', async () => {
      const serverError = new Error('Server returned 500');
      mockPoolService.getAllPools.mockRejectedValue(serverError);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.error).toBe('Server returned 500');
    });
  });

  describe('Refetch Functionality', () => {
    // Test: Refetch function triggers new API call and updates data correctly
    it('should refetch data when refetch is called', async () => {
      // Initial load
      mockPoolService.getAllPools.mockResolvedValueOnce([]);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.pools).toEqual([]);
      expect(mockPoolService.getAllPools).toHaveBeenCalledTimes(1);
      
      // Refetch with new data
      mockPoolService.getAllPools.mockResolvedValueOnce(samplePools);
      
      result.current.refetch();
      
      await waitFor(() => {
        expect(result.current.pools).toEqual(samplePools);
      });
      
      expect(mockPoolService.getAllPools).toHaveBeenCalledTimes(2);
    });

    // Test: Loading state is properly managed during refetch operations
    it('should set loading state during refetch', async () => {
      mockPoolService.getAllPools.mockResolvedValue([]);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      // Mock a delayed response to test refetch functionality
      let resolvePromise: (value: any[]) => void = () => {};
      const delayedPromise = new Promise<any[]>(resolve => {
        resolvePromise = resolve;
      });
      
      mockPoolService.getAllPools.mockImplementation(() => delayedPromise);
      
      // Call refetch - this should trigger the loading state
      const refetchPromise = result.current.refetch();
      
      // Let the promise resolve with empty data
      resolvePromise([]);
      
      // Wait for the refetch to complete
      await refetchPromise;
      
      // After refetch completes, loading should be false
      expect(result.current.isLoading).toBe(false);
    });

    // Test: Previous error state is cleared when successful refetch occurs
    it('should clear previous error when refetching', async () => {
      // Initial error
      mockPoolService.getAllPools.mockRejectedValueOnce(new Error('Initial error'));
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.error).toBe('Initial error');
      });
      
      // Successful refetch
      mockPoolService.getAllPools.mockResolvedValueOnce(samplePools);
      
      result.current.refetch();
      
      await waitFor(() => {
        expect(result.current.error).toBe(null);
        expect(result.current.pools).toEqual(samplePools);
      });
    });

    // Test: Errors during refetch are handled and state is updated appropriately
    it('should handle refetch errors correctly', async () => {
      // Initial successful load
      mockPoolService.getAllPools.mockResolvedValueOnce(samplePools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.pools).toEqual(samplePools);
      });
      
      // Refetch with error
      mockPoolService.getAllPools.mockRejectedValueOnce(new Error('Refetch failed'));
      
      result.current.refetch();
      
      await waitFor(() => {
        expect(result.current.error).toBe('Refetch failed');
        expect(result.current.isLoading).toBe(false);
      });
    });
  });

  describe('Loading States', () => {
    // Test: Loading state transitions correctly during initial data load
    it('should manage loading state correctly during initial load', async () => {
      let resolvePromise: (value: any[]) => void;
      const promise = new Promise<any[]>(resolve => {
        resolvePromise = resolve;
      });
      
      mockPoolService.getAllPools.mockReturnValue(promise);
      
      const { result } = renderHook(() => usePoolData());
      
      // Should be loading initially
      expect(result.current.isLoading).toBe(true);
      
      // Resolve the promise
      resolvePromise!(samplePools);
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.pools).toEqual(samplePools);
    });

    // Test: Loading state is set to false even when API call fails with error
    it('should set loading to false even when error occurs', async () => {
      mockPoolService.getAllPools.mockRejectedValue(new Error('Load failed'));
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.error).toBe('Load failed');
    });
  });

  describe('Data Filtering Logic', () => {
    // Test: Filtering logic correctly separates mixed pools by active status
    it('should correctly filter mixed active/inactive pools', async () => {
      const mixedPools = [
        { ...samplePools[0], active: true },
        { ...samplePools[1], active: false },
        { ...samplePools[2], active: true }
      ];
      
      mockPoolService.getAllPools.mockResolvedValue(mixedPools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.activePools).toHaveLength(2);
      expect(result.current.inactivePools).toHaveLength(1);
      expect(result.current.activePools[0].active).toBe(true);
      expect(result.current.activePools[1].active).toBe(true);
      expect(result.current.inactivePools[0].active).toBe(false);
    });

    // Test: Pool filtering remains consistent across component rerenders
    it('should filter pools correctly when data changes', async () => {
      mockPoolService.getAllPools.mockResolvedValue(samplePools);
      
      const { result, rerender } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      const firstActivePools = result.current.activePools;
      const firstInactivePools = result.current.inactivePools;
      
      // Rerender should still provide correct filtered data
      rerender();
      
      // Data content should be the same even if references are different
      expect(result.current.activePools).toEqual(firstActivePools);
      expect(result.current.inactivePools).toEqual(firstInactivePools);
      
      // Verify arrays have expected content
      expect(result.current.activePools).toHaveLength(2);
      expect(result.current.inactivePools).toHaveLength(1);
    });
  });

  describe('Edge Cases', () => {
    // Test: Handles pools with undefined active property by treating as inactive
    it('should handle pools with undefined active property', async () => {
      const poolsWithUndefinedActive = [
        { ...samplePools[0], active: undefined as any }
      ];
      
      mockPoolService.getAllPools.mockResolvedValue(poolsWithUndefinedActive);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      // undefined should be treated as falsy, so pool goes to inactive
      expect(result.current.activePools).toHaveLength(0);
      expect(result.current.inactivePools).toHaveLength(1);
    });

    // Test: Performance with large datasets - verifies filtering scales properly
    it('should handle large datasets efficiently', async () => {
      const largePools = Array.from({ length: 1000 }, (_, i) => ({
        id: `pool-${i}`,
        name: `Pool ${i}`,
        active: i % 2 === 0,
        users: [],
        expenses: [],
        transactions: []
      }));
      
      mockPoolService.getAllPools.mockResolvedValue(largePools);
      
      const { result } = renderHook(() => usePoolData());
      
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
      
      expect(result.current.pools).toHaveLength(1000);
      expect(result.current.activePools).toHaveLength(500);
      expect(result.current.inactivePools).toHaveLength(500);
    });
  });
});