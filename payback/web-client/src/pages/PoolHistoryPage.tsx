import PoolHistoryCard from '../components/PoolHistoryCard';
import '../styles/poolhistory.css';
import usePoolData from '../hooks/usePoolData';
import Header from '../components/Header';

export default function PoolHistoryPage() {
  const {
    inactivePools, isLoading, error, refetch,
  } = usePoolData();

  if (isLoading) {
    return (
      <div className="page-container">
        <div className="loading">Loading pool history...</div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="page-container">
        <div className="error">
          <p>
            {' '}
            Error:
            {error}
          </p>
          <button type="button" onClick={refetch}>Try Again</button>
        </div>
      </div>
    );
  }

  // Defensive coding: ensure inactivePools is always an array
  const safeInactivePools = inactivePools || [];

  return (
    <>
      <Header />
      <div className="page-container">
        <div>
          <p>
            Pool History Page (
            {inactivePools.length}
            {' '}
            pools)
          </p>
          <button type="button" onClick={refetch}>Refresh</button>
        </div>
        <div>
          {safeInactivePools.length === 0 ? (
            <p>No completed pools Found</p>
          ) : (
            safeInactivePools.filter(pool => pool?.id).map((pool) => (
              <PoolHistoryCard key={pool.id} pool={pool} />
            ))
          )}
        </div>
      </div>
    </>
  );
}
