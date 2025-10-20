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
          isActive: true,
        },
        {
          id: '2',
          name: 'Test Pool 2',
          users: [{ id: 'u2', name: 'User 2' }],
          expenses: [],
          transactions: [],
          isActive: true,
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
        isActive: true,
      },
      {
        id: '2',
        name: 'Test Pool 2',
        users: [{ id: 'u2', name: 'User 2' }],
        expenses: [],
        transactions: [],
        isActive: true,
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
        isActive: true,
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
});
