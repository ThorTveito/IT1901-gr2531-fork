import { useEffect, useState } from 'react';
import { poolService, Pool } from '../services/poolService';

export function usePoolData() {
    const [pools, setPools] = useState<Pool[]>([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);

    const loadPools = async () => {
        try {
            setIsLoading(true);
            setError(null);
            const poolData = await poolService.getAllPools();
            setPools(poolData);
        } catch (err) {
            setError(err instanceof Error ? err.message : 'Failed to load pool');
            console.error('Error loading pools:', err);
        } finally {
            setIsLoading(false);
        }
    };

    useEffect(() => {
        loadPools();
    }, []);

    const activePools = pools.filter(pool => pool.isActive);
    const inactivePools = pools.filter(pool => !pool.isActive);

    return {
        pools,
        activePools,
        inactivePools,
        isLoading,
        error,
        refetch: loadPools
    }
}