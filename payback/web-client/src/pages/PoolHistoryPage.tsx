import { useNavigate } from "react-router-dom";
import PoolHistoryCard from "../components/PoolHistoryCard";
import "../styles/poolhistory.css";
import poolData from "../data/Active_pools.json";

export default function PoolHistoryPage() {
  const navigate = useNavigate();

  const inactivePools = poolData.filter((pool) => !pool.isActive);

  return (
    <div className="page-container">
      <div>
        <button onClick={() => navigate(-1)}> Back</button>
        <p>Pool History Page</p>
      </div>
      <div>
        {inactivePools.map((pool) => (
          <PoolHistoryCard key={pool.id} pool={pool} />
        ))}
      </div>
    </div>
  );
}
