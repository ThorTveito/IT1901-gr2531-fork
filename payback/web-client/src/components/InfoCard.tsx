import { Info, ChevronDown, ChevronUp } from 'lucide-react';
import { useState } from 'react';
import '../styles/infocard.css';

export default function InfoCard() {
  const [isExpanded, setIsExpanded] = useState(false);

  return (
    <div
      className="info-card"
      onClick={() => setIsExpanded(!isExpanded)}
      role="button"
      tabIndex={0}
      onKeyPress={(e) => e.key === 'Enter' && setIsExpanded(!isExpanded)}
    >
      <div className="info-card-header">
        <Info size={20} />
        <h3>About Payback</h3>
        {isExpanded ? <ChevronUp size={20} /> : <ChevronDown size={20} />}
      </div>

      <p className="info-card-text">
        Payback helps you split expenses with friends, family, or colleagues.
        Create pools, add expenses, and easily track who owes what.
      </p>

      {isExpanded && (
        <div className="info-card-expanded">
          <div className="info-section">
            <h4>Key Features</h4>
            <div className="info-card-features">
              <span>Create expense pools with multiple participants</span>
              <span>Track shared expenses in real-time</span>
              <span>Automatic settlement calculations</span>
              <span>View pool history and past transactions</span>
            </div>
          </div>

          <div className="info-section">
            <h4>How to Use</h4>
            <ol className="how-to-list">
              <li>
                <strong>Create a Pool:</strong>
                {' '}
                Click &quot;New Pool&quot;, name it (e.g., &quot;Weekend Trip&quot;),
                and add participants
              </li>
              <li>
                <strong>Add Expenses:</strong>
                {' '}
                Open your pool from &quot;Active Pools&quot;, add expenses
                with amounts and who paid
              </li>
              <li>
                <strong>Settle Up:</strong>
                {' '}
                When done, settle the pool to see who owes whom.
                View settled pools in &quot;Pool History&quot;
              </li>
            </ol>
          </div>
        </div>
      )}
    </div>
  );
}
