import { useParams, useNavigate } from 'react-router-dom';
import { useState, useEffect } from 'react';
import poolData from '../data/Active_pools.json';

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
    isActive: boolean;
}

export default function PoolDetailsPage() {
    const { poolId } = useParams<{poolId: string}>();
    const navigate = useNavigate();
    const [pool, setPool] = useState<Pool | null>(null);

    useEffect(() => {
        const foundPool = poolData.find(p => p.id === poolId);
        setPool(foundPool || null);
    }, [poolId]);

    if (!pool) {
        return (
            <div>
                <h1>Pool not found</h1>
                <button onClick={() => navigate(`/active-pools`)}>
                    Back to Active Pools
                </button>
            </div>
        );
    }

    return (
        <div>
        <div className='pool-detail-page'>
            <div className='page-header'>
                <button onClick={() => navigate(`/active-pools`)}>
                    ← Back to Active Pools
                </button>
                <h1>{pool.name}</h1>
            </div>
        </div>

        <div className="pool-content">
                <div className="participants-section">
                    <h2>Participants ({pool.users.length})</h2>
                    <ul>
                        {pool.users.map(user => (
                            <li key={user.id}>{user.name}</li>
                        ))}
                    </ul>
                </div>

                <div className="expenses-section">
                    <h2>Expenses ({pool.expenses.length})</h2>
                    {pool.expenses.map(expense => (
                        <div key={expense.id} className="expense-detail">
                            <h3>{expense.name}</h3>
                            <p>Amount: ${expense.amount.toFixed(2)}</p>
                            <p>Paid by: {expense.paidBy.name}</p>
                            <p>Participants: {expense.participants.map(p => p.name).join(', ')}</p>
                        </div>
                    ))}
                </div>

                <div className="total-section">
                    <h2>Total: ${pool.expenses.reduce((sum, expense) => sum + expense.amount, 0).toFixed(2)}</h2>
                </div>
            </div>
        </div>
    )
}