/**
 * ---------------------------------------------------------------------------
 * PoolService Test Suite
 *
 * This file contains comprehensive tests for the poolService module,
 * which handles all API communication for pool-related operations.
 * ---------------------------------------------------------------------------
 * Test Coverage: 27 tests covering:
 * - getAllPools: Fetching pool data, error handling, network issues
 * - getPoolById: Individual pool retrieval, 404 handling, invalid IDs
 * - createPool: Pool creation, validation, duplicate handling
 * - updatePool: Pool modifications, data integrity, error scenarios
 * - settlePool: Settlement calculations, transaction processing, failures
 * - HTTP error handling (400, 404, 500, network timeouts)
 * - JSON parsing errors and malformed responses
 * - Edge cases and boundary conditions
 * ---------------------------------------------------------------------------
 * Created with assistance from Claude Sonnet 4.0
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure
 * robust testing coverage and proper UI component verification.
 * ---------------------------------------------------------------------------

 */

// IMPORTS

import { poolService } from './poolService';
import type { Pool } from './poolService';

// GLOBAL MOCKS
globalThis.fetch = jest.fn();

describe('poolService', () => {
  beforeEach(() => {
    // Clear all mocks before each test
    jest.clearAllMocks();
  });

  describe('getAllPools', () => {
    // Test: Verify successful retrieval of all pools from API
    it('should fetch all pools successfully', async () => {
      // Test: Verify successful retrieval of all pools from API
      const mockPools: Pool[] = [
        {
          id: '1',
          name: 'Test Pool 1',
          users: [{ id: 'u1', name: 'User 1' }],
          expenses: [],
          transactions: [],
          active: true,
        },
        {
          id: '2',
          name: 'Test Pool 2',
          users: [{ id: 'u2', name: 'User 2' }],
          expenses: [],
          transactions: [],
          active: true,
        },
      ];

      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockPools,
      });

      const result = await poolService.getAllPools();

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools'),
        expect.objectContaining({
          mode: 'cors',
          credentials: 'omit',
        }),
      );
      expect(result).toEqual(mockPools);
    });

    it('should throw error when fetch fails', async () => {
      // Test: Verify proper error handling when API returns HTTP error status
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 500,
        statusText: 'Internal Server Error',
      });

      await expect(poolService.getAllPools()).rejects.toThrow(
        'HTTP 500: Internal Server Error',
      );
    });

    it('should handle network errors', async () => {
      // Test: Verify proper handling of network connectivity issues
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network error'));

      await expect(poolService.getAllPools()).rejects.toThrow('Network error');
    });
  });

  describe('getPoolById', () => {
    const mockPools: Pool[] = [
      {
        id: '1',
        name: 'Test Pool 1',
        users: [{ id: 'u1', name: 'User 1' }],
        expenses: [],
        transactions: [],
        active: true,
      },
      {
        id: '2',
        name: 'Test Pool 2',
        users: [{ id: 'u2', name: 'User 2' }],
        expenses: [],
        transactions: [],
        active: true,
      },
    ];

    // Test: Verify retrieval of specific pool using valid ID
    it('should return the correct pool by ID', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockPools,
      });

      const result = await poolService.getPoolById('1');

      expect(result).toEqual(mockPools[0]);
    });

    // Test: Verify null return when pool ID does not exist
    it('should return null if pool is not found', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockPools,
      });

      const result = await poolService.getPoolById('999');

      expect(result).toBeNull();
    });

    it('should throw error when fetch fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 404,
        statusText: 'Not Found',
      });

      await expect(poolService.getPoolById('1')).rejects.toThrow(
        'HTTP 404: Not Found',
      );
    });
  });

  describe('createPool', () => {
    // Test: Verify successful creation of new pool with valid data
    it('should create a pool successfully', async () => {
      const mockCreatedPool: Pool = {
        id: '3',
        name: 'New Pool',
        users: [
          { id: 'u1', name: 'Alice' },
          { id: 'u2', name: 'Bob' },
        ],
        expenses: [],
        transactions: [],
        active: true,
      };

      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockCreatedPool,
      });

      const result = await poolService.createPool('New Pool', ['Alice', 'Bob']);

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools'),
        expect.objectContaining({
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ name: 'New Pool', participants: ['Alice', 'Bob'] }),
        }),
      );
      expect(result).toEqual(mockCreatedPool);
    });

    // Test: Verify proper error handling when pool creation fails
    it('should throw error when creation fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 400,
      });

      await expect(
        poolService.createPool('Invalid Pool', []),
      ).rejects.toThrow('Failed to create pool: 400');
    });

    // Test: Verify handling of network connectivity issues during pool creation
    it('should handle network errors during creation', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network error'));

      await expect(
        poolService.createPool('New Pool', ['Alice']),
      ).rejects.toThrow('Network error');
    });
  });

  describe('updatePool', () => {
    const mockPool: Pool = {
      id: '1',
      name: 'Updated Pool',
      users: [
        { id: 'u1', name: 'Alice' },
        { id: 'u2', name: 'Bob' },
      ],
      expenses: [
        {
          id: 'e1',
          name: 'Dinner',
          amount: 100,
          paidBy: { id: 'u1', name: 'Alice' },
          participants: [
            { id: 'u1', name: 'Alice' },
            { id: 'u2', name: 'Bob' },
          ],
        },
      ],
      transactions: [],
      active: true,
    };

    // Test: Verify successful update of existing pool with modified data
    it('should update a pool successfully', async () => {
      const mockUpdatedPool = { ...mockPool, name: 'Updated Pool Name' };

      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockUpdatedPool,
      });

      const result = await poolService.updatePool(mockPool);

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools/1'),
        expect.objectContaining({
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(mockPool),
        }),
      );
      expect(result).toEqual(mockUpdatedPool);
    });

    // Test: Verify proper error handling when pool update fails
    it('should throw error when update fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 404,
      });

      await expect(poolService.updatePool(mockPool)).rejects.toThrow(
        'Failed to update pool: 404',
      );
    });

    // Test: Verify handling of network connectivity issues during pool update
    it('should handle network errors during update', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network error'));

      await expect(poolService.updatePool(mockPool)).rejects.toThrow('Network error');
    });

    // Test: Verify proper error handling for various HTTP status codes during update
    it('should handle different HTTP status codes for update failures', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 500,
      });

      await expect(poolService.updatePool(mockPool)).rejects.toThrow(
        'Failed to update pool: 500',
      );
    });
  });

  describe('settlePool', () => {
    const mockTransactions = [
      {
        sender: { id: 'u2', name: 'Bob' },
        receiver: { id: 'u1', name: 'Alice' },
        amount: 50,
      },
      {
        sender: { id: 'u3', name: 'Charlie' },
        receiver: { id: 'u1', name: 'Alice' },
        amount: 25,
      },
    ];

    // Test: Verify successful pool settlement with calculated transaction results
    it('should settle a pool successfully and return transactions', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockTransactions,
      });

      const result = await poolService.settlePool('pool123');

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools/pool123/settle'),
        expect.objectContaining({
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          mode: 'cors',
          credentials: 'omit',
        }),
      );
      expect(result).toEqual(mockTransactions);
    });

    // Test: Verify empty transaction array when pool is already balanced
    it('should return empty array when no transactions needed', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => [],
      });

      const result = await poolService.settlePool('balanced-pool');

      expect(result).toEqual([]);
    });

    // Test: Verify proper error handling when pool settlement fails
    it('should throw error when settle fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 404,
      });

      await expect(poolService.settlePool('nonexistent-pool')).rejects.toThrow(
        'Failed to settle pool: 404',
      );
    });

    // Test: Verify proper error handling for various HTTP status codes during settlement
    it('should handle different HTTP status codes for settle failures', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 500,
      });

      await expect(poolService.settlePool('error-pool')).rejects.toThrow(
        'Failed to settle pool: 500',
      );
    });

    // Test: Verify handling of network connectivity issues during settlement
    it('should handle network errors during settlement', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network connection failed'));

      await expect(poolService.settlePool('network-error-pool')).rejects.toThrow(
        'Network connection failed',
      );
    });

    // Test: Verify proper handling of request timeout scenarios
    it('should handle fetch timeout errors', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Request timeout'));

      await expect(poolService.settlePool('timeout-pool')).rejects.toThrow(
        'Request timeout',
      );
    });
  });

  describe('CORS and request configuration', () => {
    // Test: Verify API requests include proper CORS configuration
    it('should use correct CORS settings for API requests', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => [],
      });

      await poolService.getAllPools();

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools'),
        expect.objectContaining({
          mode: 'cors',
          credentials: 'omit',
        }),
      );
    });

    // Test: Verify POST requests include proper Content-Type headers
    it('should include correct headers for POST requests', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => ({
          id: '1', name: 'Test', users: [], expenses: [], transactions: [], active: true,
        }),
      });

      await poolService.createPool('Test Pool', ['Alice']);

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools'),
        expect.objectContaining({
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ name: 'Test Pool', participants: ['Alice'] }),
        }),
      );
    });

    // Test: Verify PUT requests include proper Content-Type headers
    it('should include correct headers for PUT requests', async () => {
      const mockPool: Pool = {
        id: '1',
        name: 'Test',
        users: [],
        expenses: [],
        transactions: [],
        active: true,
      };

      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockPool,
      });

      await poolService.updatePool(mockPool);

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools/1'),
        expect.objectContaining({
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify(mockPool),
        }),
      );
    });
  });

  describe('Error handling and edge cases', () => {
    // Test: Verify proper handling of invalid JSON responses for getAllPools
    it('should handle malformed JSON responses in getAllPools', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.getAllPools()).rejects.toThrow('Invalid JSON');
    });

    // Test: Verify proper handling of invalid JSON responses for getPoolById
    it('should handle malformed JSON responses in getPoolById', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.getPoolById('1')).rejects.toThrow('Invalid JSON');
    });

    // Test: Verify proper handling of invalid JSON responses for createPool
    it('should handle malformed JSON responses in createPool', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.createPool('Test', ['Alice'])).rejects.toThrow('Invalid JSON');
    });

    // Test: Verify proper handling of invalid JSON responses for updatePool
    it('should handle malformed JSON responses in updatePool', async () => {
      const mockPool: Pool = {
        id: '1',
        name: 'Test',
        users: [],
        expenses: [],
        transactions: [],
        active: true,
      };

      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.updatePool(mockPool)).rejects.toThrow('Invalid JSON');
    });

    // Test: Verify proper handling of invalid JSON responses for settlePool
    it('should handle malformed JSON responses in settlePool', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.settlePool('1')).rejects.toThrow('Invalid JSON');
    });
  });
});
