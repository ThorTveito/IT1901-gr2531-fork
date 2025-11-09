import '../styles/poolhistorycard.css';
import { useState } from 'react';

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

interface PoolHistoryCardProps {
    pool: Pool;
}

export default function PoolHistoryCard({ pool }: PoolHistoryCardProps) {
  const [expandedSections, setExpandedSections] = useState({
    participants: false,
    expenses: false,
    transactions: false,
  });

  const total = pool.expenses.reduce((sum, expense) => sum + expense.amount, 0);

  const participantNames = pool.users.map((user) => user.name);

  const toggleSection = (section: keyof typeof expandedSections) => {
    setExpandedSections((prev) => ({
      ...prev,
      [section]: !prev[section],
    }));
  };

  return (
    <div className="box">
      <div className="box-header">
        <h2>{pool.name}</h2>
      </div>

      <div className="box-participants">
        <button
          type="button"
          onClick={() => toggleSection('participants')}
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
          onClick={() => toggleSection('expenses')}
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
                {' '}
                {expense.paidBy.name}
                )
              </span>
            </div>
          ))}
        </div>
        )}
      </div>

      <div className="box-transactions">
        <button
          type="button"
          onClick={() => toggleSection('transactions')}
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
            {expandedSections.transactions ? '▼' : '▶'}
          </span>
          Transactions (
          {pool.transactions.length}
          )
        </button>
        {expandedSections.transactions && (
        <div className="expandable-content">
          {pool.transactions.length > 0 ? (
            pool.transactions.map((transaction) => (
              <div key={`${transaction.sender.id}-${transaction.receiver.id}-${transaction.amount}`} className="transaction-item">
                <span>
                  {transaction.sender.name}
                  {' '}
                  →
                  {' '}
                  {transaction.receiver.name}
                  : $
                  {transaction.amount.toFixed(2)}
                </span>
              </div>
            ))
          ) : (
            <p className="no-items">No settlements yet</p>
          )}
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
