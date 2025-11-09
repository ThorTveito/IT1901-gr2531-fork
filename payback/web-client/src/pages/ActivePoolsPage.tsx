import '../styles/poolhistory.css';
import ActivePoolCard from '../components/ActivePoolCard';
import usePoolData from '../hooks/usePoolData';
import Header from '../components/Header';

export default function ActivePoolsPage() {
  const {
    activePools, isLoading, error, refetch,
  } = usePoolData();

  if (isLoading) {
    return (
      <div className="page-container">
        <div className="loading">Loading active pools...</div>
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

  // Defensive coding: ensure activePools is always an array
  const safeActivePools = activePools || [];

  return (
    <>
      <Header />
      <div className="page-container">
        <div>
          <p>
            Active Pools Page (
            {activePools.length}
            {' '}
            pools)
          </p>
          <button type="button" onClick={refetch}>Refresh</button>
        </div>
        <div>
          {safeActivePools.length === 0 ? (
            <p>No active pools Found</p>
          ) : (
            safeActivePools.filter(pool => pool?.id).map((pool) => (
              <ActivePoolCard key={pool.id} pool={pool} />
            ))
          )}
        </div>
      </div>
    </>
  );
}
