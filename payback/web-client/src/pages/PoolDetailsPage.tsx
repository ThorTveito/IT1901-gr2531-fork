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
    const [isEditing, setIsEditing] = useState(false);
    const [editForm, setEditForm] = useState({
        name: '',
        users: [] as User[]
    })

    useEffect(() => {
        const foundPool = poolData.find(p => p.id === poolId);
        setPool(foundPool || null);
        if (foundPool) {
            setEditForm({
                name: foundPool.name,
                users: [...foundPool.users]
            })
        }
    }, [poolId]);

    const handleSave = () => {
        if (pool) {
            const updatedPool = {
                ...pool,
                name: editForm.name,
                users: editForm.users
            };
            setPool(updatedPool);
            setIsEditing(false);
            console.log('Saving pool:', updatedPool);
        }
    };

    const addParticipant = () => {
        setEditForm(prev => ({
            ...prev,
            users: [...prev.users, { id: Date.now.toString(), name: ''}]
        }));
    };

    const updateParticipant = (index: number, name: string) => {
        setEditForm(prev => ({
            ...prev,
            users: prev.users.map((user, i) =>
                i === index ? { ...user, name } : user
            )
        }));
    };

    const removeParticipant = (index: number) => {
        setEditForm(prev => ({
            ...prev,
            users: prev.users.filter((_, i) => i !== index)
        }));
    };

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
                    <h1>{isEditing ? 'Edit Pool' : pool.name}</h1>
                    <div className="header-actions">
                        {!isEditing ? (
                            <button onClick={() => setIsEditing(true)} className="edit-btn">
                                ✏️ Edit Pool
                            </button>
                        ) : (
                            <>
                                <button onClick={handleSave} className="save-btn">
                                    💾 Save
                                </button>
                                <button onClick={() => setIsEditing(false)} className="cancel-btn">
                                    ❌ Cancel
                                </button>
                            </>
                        )}
                    </div>
                </div>
            </div>

            <div className="pool-content">
                {isEditing ? (
                    // EDIT MODE
                    <div className="edit-form">
                        <div className="form-section">
                            <label>Pool Name:</label>
                            <input
                                type="text"
                                value={editForm.name}
                                onChange={(e) => setEditForm(prev => ({ ...prev, name: e.target.value }))}
                            />
                        </div>

                        <div className="form-section">
                            <div className="section-header">
                                <h2>Participants ({editForm.users.length})</h2>
                                <button onClick={addParticipant} className="add-btn">
                                    + Add Participant
                                </button>
                            </div>
                            {editForm.users.map((user, index) => (
                                <div key={user.id} className="participant-edit">
                                    <input
                                        type="text"
                                        value={user.name}
                                        onChange={(e) => updateParticipant(index, e.target.value)}
                                        placeholder="Participant name"
                                    />
                                    <button onClick={() => removeParticipant(index)}>Remove</button>
                                </div>
                            ))}
                        </div>
                    </div>
                ) : (
                    // VIEW MODE (your existing code)
                    <>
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
                    </>
                )}
            </div>
        </div>
    )
}