import '../styles/poolhistorycard.css';
import { useState } from 'react';
import { useNavigate } from 'react-router-dom';

interface User {
    name: string;
    id: string;
}

interface Expense {
    id: string;
    name: string;
    amount: number;
    paidBy: User;
    participants: User[];
}

interface Transaction {
    sender: User;
    receiver: User;
    amount: number;
}

interface Pool {
    id: string;
    name: string;
    users: User[];
    expenses: Expense[];
    transactions: Transaction[];
    active: boolean;
}

interface ActivePoolCardProps {
    pool: Pool;
}

export default function ActivePoolCard({ pool }: ActivePoolCardProps) {
  const navigate = useNavigate();

  const handleCardClick = () => {
    console.log('Card clicked! Pool ID:', pool.id);
    navigate(`/pools/${pool.id}`);
  };

  const [expandedSections, setExpandedSections] = useState({
    participants: false,
    expenses: false,
  });

  const total = pool.expenses.reduce((sum, expense) => sum + expense.amount, 0);

  const participantNames = pool.users.map((user) => user.name);

  const toggleSection = (section: keyof typeof expandedSections, event: React.MouseEvent) => {
    event.stopPropagation();
    setExpandedSections((prev) => ({
      ...prev,
      [section]: !prev[section],
    }));
  };

  return (
    <div
      className="box"
      onClick={handleCardClick}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          handleCardClick();
        }
      }}
    >
      <div className="box-header">
        <h2>{pool.name}</h2>
      </div>

      <div className="box-participants">
        <button
          type="button"
          onClick={(event) => toggleSection('participants', event)}
          className="expandable-header"
          style={{
            background: 'none',
            border: 'none',
            cursor: 'pointer',
            padding: 0,
            textAlign: 'left',
            width: '100%',
            fontSize: 'inherit',
            fontWeight: 'bold',
          }}
        >
          <span className="toggle-icon">
            {expandedSections.participants ? '▼' : '▶'}
          </span>
          Participants (
          {pool.users.length}
          )
        </button>
        {expandedSections.participants && (
        <ul className="expandable-content">
          {participantNames.map((name, index) => (
            <li key={pool.users[index].id}>{name}</li>
          ))}
        </ul>
        )}
      </div>

      <div className="box-expenses">
        <button
          type="button"
          onClick={(event) => toggleSection('expenses', event)}
          className="expandable-header"
          style={{
            background: 'none',
            border: 'none',
            cursor: 'pointer',
            padding: 0,
            textAlign: 'left',
            width: '100%',
            fontSize: 'inherit',
            fontWeight: 'bold',
          }}
        >
          <span className="toggle-icon">
            {expandedSections.expenses ? '▼' : '▶'}
          </span>
          Expenses (
          {pool.expenses.length}
          )
        </button>
        {expandedSections.expenses && (
        <div className="expandable-content">
          {pool.expenses.map((expense) => (
            <div key={expense.id} className="expense-item">
              <span>
                $
                {expense.amount.toFixed(2)}
                {' '}
                (
                {expense.name}
                {' '}
                paid by
                {expense.paidBy.name}
                )
              </span>
            </div>
          ))}
        </div>
        )}
      </div>

      <div className="box-total">
        <h3>Total Expenses</h3>
        <p>
          $
          {total.toFixed(2)}
        </p>
      </div>

    </div>
  );
}
