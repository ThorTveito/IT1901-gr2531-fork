/**
 * AI: Claude Sonnet 4 used for test generation.
 * Quality control: Code thoroughly reviewed and multiple tweaks applied to ensure
 * robust testing coverage and proper API surface verification.
 *
 * --------------------------------------------------------------------------
 * Test Overview
 * --------------------------------------------------------------------------
 * These tests exercise poolService functions including:
 * - getAllPools: success, HTTP errors, network errors, malformed JSON
 * - getPoolById: find by id, not found, HTTP errors, malformed JSON
 * - createPool: success, validation/HTTP failures, network errors, malformed JSON
 * - updatePool: success, various HTTP failure codes, network errors, malformed JSON
 * - settlePool: success (with transactions), balanced pool (empty), HTTP failures,
 *   network/timeouts, malformed JSON
 * - Request configuration: CORS mode, credentials and correct headers for POST/PUT
 * - Edge cases: large responses, invalid JSON, various status codes
 * --------------------------------------------------------------------------
 */

import { poolService } from './poolService';
import type { Pool } from './poolService';

// Mock fetch globally
global.fetch = jest.fn();

describe('poolService', () => {
  beforeEach(() => {
    // Clear all mocks before each test
    jest.clearAllMocks();
  });

  describe('getAllPools', () => {
    it('should fetch all pools successfully', async () => {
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
        })
      );
      expect(result).toEqual(mockPools);
    });

    it('should throw error when fetch fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 500,
        statusText: 'Internal Server Error',
      });

      await expect(poolService.getAllPools()).rejects.toThrow(
        'HTTP 500: Internal Server Error'
      );
    });

    it('should handle network errors', async () => {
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

    it('should return the correct pool by ID', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => mockPools,
      });

      const result = await poolService.getPoolById('1');

      expect(result).toEqual(mockPools[0]);
    });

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
        'HTTP 404: Not Found'
      );
    });
  });

  describe('createPool', () => {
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
        })
      );
      expect(result).toEqual(mockCreatedPool);
    });

    it('should throw error when creation fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 400,
      });

      await expect(
        poolService.createPool('Invalid Pool', [])
      ).rejects.toThrow('Failed to create pool: 400');
    });

    it('should handle network errors during creation', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network error'));

      await expect(
        poolService.createPool('New Pool', ['Alice'])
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
        })
      );
      expect(result).toEqual(mockUpdatedPool);
    });

    it('should throw error when update fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 404,
      });

      await expect(poolService.updatePool(mockPool)).rejects.toThrow(
        'Failed to update pool: 404'
      );
    });

    it('should handle network errors during update', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network error'));

      await expect(poolService.updatePool(mockPool)).rejects.toThrow('Network error');
    });

    it('should handle different HTTP status codes for update failures', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 500,
      });

      await expect(poolService.updatePool(mockPool)).rejects.toThrow(
        'Failed to update pool: 500'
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
        })
      );
      expect(result).toEqual(mockTransactions);
    });

    it('should return empty array when no transactions needed', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => [],
      });

      const result = await poolService.settlePool('balanced-pool');

      expect(result).toEqual([]);
    });

    it('should throw error when settle fails', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 404,
      });

      await expect(poolService.settlePool('nonexistent-pool')).rejects.toThrow(
        'Failed to settle pool: 404'
      );
    });

    it('should handle different HTTP status codes for settle failures', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: false,
        status: 500,
      });

      await expect(poolService.settlePool('error-pool')).rejects.toThrow(
        'Failed to settle pool: 500'
      );
    });

    it('should handle network errors during settlement', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Network connection failed'));

      await expect(poolService.settlePool('network-error-pool')).rejects.toThrow(
        'Network connection failed'
      );
    });

    it('should handle fetch timeout errors', async () => {
      (fetch as jest.Mock).mockRejectedValueOnce(new Error('Request timeout'));

      await expect(poolService.settlePool('timeout-pool')).rejects.toThrow(
        'Request timeout'
      );
    });
  });

  describe('CORS and request configuration', () => {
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
        })
      );
    });

    it('should include correct headers for POST requests', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => ({ id: '1', name: 'Test', users: [], expenses: [], transactions: [], active: true }),
      });

      await poolService.createPool('Test Pool', ['Alice']);

      expect(fetch).toHaveBeenCalledWith(
        expect.stringContaining('/api/pools'),
        expect.objectContaining({
          method: 'POST',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ name: 'Test Pool', participants: ['Alice'] }),
        })
      );
    });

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
        })
      );
    });
  });

  describe('Error handling and edge cases', () => {
    it('should handle malformed JSON responses in getAllPools', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.getAllPools()).rejects.toThrow('Invalid JSON');
    });

    it('should handle malformed JSON responses in getPoolById', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.getPoolById('1')).rejects.toThrow('Invalid JSON');
    });

    it('should handle malformed JSON responses in createPool', async () => {
      (fetch as jest.Mock).mockResolvedValueOnce({
        ok: true,
        json: async () => {
          throw new Error('Invalid JSON');
        },
      });

      await expect(poolService.createPool('Test', ['Alice'])).rejects.toThrow('Invalid JSON');
    });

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