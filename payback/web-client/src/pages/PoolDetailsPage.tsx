import { useParams, useNavigate } from "react-router-dom";
import { useState, useEffect } from "react";
import {
  poolService,
  Pool,
  User,
  Expense,
  Transaction,
} from "../services/poolService";
import "../styles/pooldetails.css";
import { Coins, Edit, Save, Trash2, X } from "lucide-react";
import Header from "../components/Header";

export default function PoolDetailsPage() {
  const { poolId } = useParams<{ poolId: string }>();
  const navigate = useNavigate();
  const [pool, setPool] = useState<Pool | null>(null);
  const [isEditing, setIsEditing] = useState(false);
  const [settlements, setSettlements] = useState<Transaction[] | null>(null);
  const [editForm, setEditForm] = useState({
    name: "",
    users: [] as User[],
    expenses: [] as Expense[],
  });
  const [newExpense, setNewExpense] = useState({
    name: "",
    amount: "",
    paidById: "",
    participantIds: [] as string[],
  });
  const [editErrors, setEditErrors] = useState({
    poolName: "",
    users: "",
    expenses: "",
  });
  const [addExpenseError, setAddExpenseError] = useState("");
  const [settleError, setSettleError] = useState("");

  useEffect(() => {
    if (poolId) {
      poolService
        .getPoolById(poolId)
        .then((foundPool) => {
          setPool(foundPool);
          if (foundPool) {
            setEditForm({
              name: foundPool.name,
              users: [...foundPool.users],
              expenses: [...foundPool.expenses],
            });
          }
        })
        .catch((error) => {
          console.error("Error fetching pool:", error);
          setPool(null);
        });
    }
  }, [poolId]);

  const handleSave = async () => {
    if (pool) {
      setEditErrors({ poolName: "", users: "", expenses: "" });

      // Validate pool name
      if (!editForm.name.trim()) {
        setEditErrors((prev) => ({
          ...prev,
          poolName: "Pool name cannot be empty",
        }));
        return;
      }

      // Validate users: no empty names, all unique
      const userNames = new Set<string>();
      for (const user of editForm.users) {
        const trimmedName = user.name.trim();
        if (!trimmedName) {
          setEditErrors((prev) => ({
            ...prev,
            users: "User names cannot be empty. Please provide a name for all participants.",
          }));
          return;
        }
        if (userNames.has(trimmedName)) {
          setEditErrors((prev) => ({
            ...prev,
            users: `Duplicate user name found: "${trimmedName}". All user names must be unique.`,
          }));
          return;
        }
        userNames.add(trimmedName);
      }

      // Validate expenses: no empty names, all unique, amount > 0, has payer, has at least one participant
      const expenseNames = new Set<string>();
      for (const expense of editForm.expenses) {
        const trimmedName = expense.name.trim();
        if (!trimmedName) {
          setEditErrors((prev) => ({
            ...prev,
            expenses: "Expense names cannot be empty. Please provide a name for all expenses.",
          }));
          return;
        }
        if (expenseNames.has(trimmedName)) {
          setEditErrors((prev) => ({
            ...prev,
            expenses: `Duplicate expense name found: "${trimmedName}". All expense names must be unique.`,
          }));
          return;
        }
        expenseNames.add(trimmedName);

        if (expense.amount <= 0) {
          setEditErrors((prev) => ({
            ...prev,
            expenses: `Expense "${trimmedName}" must have an amount greater than 0.`,
          }));
          return;
        }
        if (!expense.paidBy) {
          setEditErrors((prev) => ({
            ...prev,
            expenses: `Expense "${trimmedName}" must have a payer.`,
          }));
          return;
        }
        if (!expense.participants || expense.participants.length === 0) {
          setEditErrors((prev) => ({
            ...prev,
            expenses: `Expense "${trimmedName}" must have at least one participant.`,
          }));
          return;
        }
      }

      const userMap = new Map(editForm.users.map(u => [u.id, u]));

      const updatedExpenses = editForm.expenses.map(expense => ({
        ...expense,
        paidBy: userMap.get(expense.paidBy.id) || expense.paidBy,
        participants: expense.participants.map(p => userMap.get(p.id) || p)
      }));

      const updatedPool = {
        ...pool,
        name: editForm.name,
        users: editForm.users,
        expenses: updatedExpenses,
      };

      try {
        await poolService.updatePool(updatedPool);
        setPool(updatedPool);
        setIsEditing(false);
        console.log("Pool saved successfully:", updatedPool);
      } catch (error) {
        console.error("Failed to save pool:", error);
        setEditErrors((prev) => ({
          ...prev,
          expenses: "Failed to save pool changes",
        }));
      }
    }
  };

  const addParticipant = () => {
    setEditForm((prev) => ({
      ...prev,
      users: [...prev.users, { id: crypto.randomUUID(), name: "" }],
    }));
  };

  const updateParticipant = (index: number, name: string) => {
    setEditForm((prev) => ({
      ...prev,
      users: prev.users.map((user, i) =>
        i === index ? { ...user, name } : user
      ),
    }));
    if (editErrors.users) {
      setEditErrors((prev) => ({ ...prev, users: "" }));
    }
  };

  const removeParticipant = (index: number) => {
    setEditForm((prev) => ({
      ...prev,
      users: prev.users.filter((_, i) => i !== index),
    }));
  };

  const addExpense = async () => {
    setAddExpenseError("");

    const trimmedName = newExpense.name.trim();
    if (!trimmedName) {
      setAddExpenseError("Expense name cannot be empty");
      return;
    }
    if (!newExpense.amount || parseFloat(newExpense.amount) <= 0) {
      setAddExpenseError("Please enter a valid amount greater than 0");
      return;
    }
    if (!newExpense.paidById) {
      setAddExpenseError("Please select who paid for this expense");
      return;
    }
    if (newExpense.participantIds.length === 0) {
      setAddExpenseError("Please select at least one participant for this expense");
      return;
    }

    const currentExpenses = isEditing
      ? editForm.expenses
      : pool
      ? pool.expenses
      : [];
    const existingExpenseNames = new Set(
      currentExpenses.map((e) => e.name.trim())
    );
    if (existingExpenseNames.has(trimmedName)) {
      setAddExpenseError(
        `An expense named "${trimmedName}" already exists. Please use a unique name.`
      );
      return;
    }

    const userList = isEditing ? editForm.users : pool ? pool.users : [];
    const paidByUser = userList.find((u) => u.id === newExpense.paidById);
    const participants = userList.filter((u) =>
      newExpense.participantIds.includes(u.id)
    );
    if (!paidByUser) {
      setAddExpenseError("Invalid payer selected");
      return;
    }

    const expense: Expense = {
      id: Date.now().toString(),
      name: trimmedName,
      amount: parseFloat(newExpense.amount),
      paidBy: paidByUser,
      participants: participants,
    };

    if (isEditing) {
      setEditForm((prev) => ({
        ...prev,
        expenses: [...prev.expenses, expense],
      }));
    } else if (pool) {
      const updatedPool = {
        ...pool,
        expenses: [...pool.expenses, expense],
      };
      try {
        await poolService.updatePool(updatedPool);
        setPool(updatedPool);
        setEditForm((prev) => ({
          ...prev,
          expenses: [...prev.expenses, expense],
        }));
      } catch (error) {
        setAddExpenseError("Failed to save expense");
        return;
      }
    }

    setNewExpense({
      name: "",
      amount: "",
      paidById: "",
      participantIds: [],
    });
  };

  const removeExpense = (expenseId: string) => {
    setEditForm((prev) => ({
      ...prev,
      expenses: prev.expenses.filter((e) => e.id !== expenseId),
    }));
  };

  const toggleParticipant = (userId: string) => {
    setNewExpense((prev) => {
      const isCurrentlySelected = prev.participantIds.includes(userId);
      const newParticipantIds = isCurrentlySelected
        ? prev.participantIds.filter((id) => id !== userId)
        : [...prev.participantIds, userId];

      return {
        ...prev,
        participantIds: newParticipantIds,
      };
    });
  };

  const handleSettlePool = async () => {
    if (!poolId) return;
    
    setSettleError("");
    
    try {
      const transactions = await poolService.settlePool(poolId);
      if (pool) {
        setPool({ ...pool, active: false, transactions });
      }
      setSettlements(transactions);
    } catch (error) {
      console.error("Error settling pool:", error);
      setSettleError("Failed to settle pool");
    }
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
    <div className="root">
        <Header />
      <div className="pool-detail-page">
        <div className="page-header">
          <h1>{isEditing ? "Edit Pool" : pool.name}</h1>
          <div className="header-actions">
            {!isEditing ? (
              <>
                {pool.active && (
                  <>
                    <button onClick={handleSettlePool} className="settle-btn">
                      <Coins size={20} /> Settle
                    </button>
                    <button onClick={() => setIsEditing(true)} className="edit-btn">
                      <Edit size={20} /> Edit Pool
                    </button>
                  </>
                )}
              </>
            ) : (
              <>
                <button onClick={handleSave} className="save-btn">
                  <Save size={20} /> Save
                </button>
                <button
                  onClick={() => setIsEditing(false)}
                  className="cancel-btn"
                >
                  <X size={20} /> Cancel
                </button>
              </>
            )}
          </div>
        </div>
        {settleError && (
          <div className="error-message">{settleError}</div>
        )}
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
                onChange={(e) => {
                  setEditForm((prev) => ({ ...prev, name: e.target.value }));
                  if (editErrors.poolName) {
                    setEditErrors((prev) => ({ ...prev, poolName: "" }));
                  }
                }}
              />
              {editErrors.poolName && (
                <div className="error-message">{editErrors.poolName}</div>
              )}
            </div>

            <div className="form-section">
              <div className="section-header">
                <h2>Participants ({editForm.users.length})</h2>
                <button onClick={addParticipant} className="add-btn">
                  + Add Participant
                </button>
              </div>
              {editErrors.users && (
                <div className="error-message">{editErrors.users}</div>
              )}
              {editForm.users.map((user, index) => (
                <div key={user.id} className="participant-edit">
                  <input
                    type="text"
                    value={user.name}
                    onChange={(e) => updateParticipant(index, e.target.value)}
                    placeholder="Participant name"
                  />
                  <button onClick={() => removeParticipant(index)}>
                    Remove
                  </button>
                </div>
              ))}
            </div>

            <div className="form-section">
              <div className="section-header">
                <h2>Expenses ({editForm.expenses.length})</h2>
              </div>
              {editErrors.expenses && (
                <div className="error-message">{editErrors.expenses}</div>
              )}

              {/* Existing Expenses List */}
              {editForm.expenses.map((expense) => (
                <div key={expense.id} className="expense-edit">
                  <div className="expense-info">
                    <h4>{expense.name}</h4>
                    <p>Amount: ${expense.amount.toFixed(2)}</p>
                    <p>Paid by: {expense.paidBy.name}</p>
                    <p>
                      Split between:{" "}
                      {expense.participants.map((p) => p.name).join(", ")}
                    </p>
                  </div>
                  <button
                    onClick={() => removeExpense(expense.id)}
                    className="remove-btn"
                  >
                    <Trash2 size={20} /> Remove
                  </button>
                </div>
              ))}
            </div>
          </div>
        ) : (
          <>
            {settlements ? (
              <div className="settlements-section">
                <h2>Final Settlement</h2>
                {settlements.length === 0 ? (
                  <p>All expenses are already balanced. No transactions needed.</p>
                ) : (
                  <ul className="settlements-list">
                    {settlements.map((transaction, index) => (
                      <li key={index} className="settlement-item">
                        <strong>{transaction.sender.name}</strong> pays{" "}
                        <strong>{transaction.receiver.name}</strong>{" "}
                        <span className="amount">${transaction.amount.toFixed(2)}</span>
                      </li>
                    ))}
                  </ul>
                )}
                
                <div className="participants-section">
                  <h2>Participants ({pool.users.length})</h2>
                  <ul>
                    {pool.users.map((user) => (
                      <li key={user.id}>{user.name}</li>
                    ))}
                  </ul>
                </div>

                <div className="expenses-section">
                  <h2>Expenses ({pool.expenses.length})</h2>
                  {pool.expenses.map((expense) => (
                    <div key={expense.id} className="expense-detail">
                      <h3>{expense.name}</h3>
                      <p>Amount: ${expense.amount.toFixed(2)}</p>
                      <p>Paid by: {expense.paidBy.name}</p>
                      <p>
                        Participants:{" "}
                        {expense.participants.map((p) => p.name).join(", ")}
                      </p>
                    </div>
                  ))}
                </div>

                <div className="total-section">
                  <h2>
                    Total: $
                    {pool.expenses
                      .reduce((sum, expense) => sum + expense.amount, 0)
                      .toFixed(2)}
                  </h2>
                </div>
              </div>
            ) : (
              <>
                <div className="expense-form">
                  <h2>Add New Expense</h2>
                  {addExpenseError && (
                    <div className="error-message">{addExpenseError}</div>
                  )}
                  <div className="expense-inputs">
                    <div>
                      <label htmlFor="expenseName">Name: </label>
                      <input
                        id="expenseName"
                        name="expenseName"
                        type="text"
                        placeholder="e.g: concert tickets"
                        value={newExpense.name}
                        onChange={(e) => {
                          setNewExpense((prev) => ({ ...prev, name: e.target.value }));
                          if (addExpenseError) setAddExpenseError("");
                        }}
                      />
                    </div>
                    <div>
                      <label htmlFor="expenseAmount">Amount</label>
                      <input
                        id="expenseAmount"
                        name="expenseAmount"
                        type="number"
                        placeholder="e.g: 1700"
                        step="0.01"
                        value={newExpense.amount}
                        onChange={(e) => {
                          setNewExpense((prev) => ({
                            ...prev,
                            amount: e.target.value,
                          }));
                          if (addExpenseError) setAddExpenseError("");
                        }}
                      />
                    </div>
                  </div>

                  <div className="paid-by-section">
                    <label>Paid by:</label>
                    <select
                      value={newExpense.paidById}
                      onChange={(e) => {
                        setNewExpense((prev) => ({
                          ...prev,
                          paidById: e.target.value,
                        }));
                        if (addExpenseError) setAddExpenseError("");
                      }}
                    >
                      <option value="">Select payer</option>
                      {(isEditing ? editForm.users : pool.users).map((user) => (
                        <option key={user.id} value={user.id}>
                          {user.name}
                        </option>
                      ))}
                    </select>
                  </div>

                  <div className="participants-section">
                    <label>Split between:</label>
                    {(isEditing ? editForm.users : pool.users).map((user) => (
                      <div key={user.id} className="participant-checkbox">
                        <input
                          type="checkbox"
                          id={`participant-${user.id}`}
                          checked={newExpense.participantIds.includes(user.id)}
                          onChange={() => toggleParticipant(user.id)}
                        />
                        <label htmlFor={`participant-${user.id}`}>
                          {user.name}
                        </label>
                      </div>
                    ))}
                  </div>

                  <button onClick={addExpense} className="add-btn">
                    + Add Expense
                  </button>
                </div>
                
                <div className="participants-section">
                  <h2>Participants ({pool.users.length})</h2>
                  <ul>
                    {pool.users.map((user) => (
                      <li key={user.id}>{user.name}</li>
                    ))}
                  </ul>
                </div>

                <div className="expenses-section">
                  <h2>Expenses ({pool.expenses.length})</h2>
                  {pool.expenses.map((expense) => (
                    <div key={expense.id} className="expense-detail">
                      <h3>{expense.name}</h3>
                      <p>Amount: ${expense.amount.toFixed(2)}</p>
                      <p>Paid by: {expense.paidBy.name}</p>
                      <p>
                        Participants:{" "}
                        {expense.participants.map((p) => p.name).join(", ")}
                      </p>
                    </div>
                  ))}
                </div>

                <div className="total-section">
                  <h2>
                    Total: $
                    {pool.expenses
                      .reduce((sum, expense) => sum + expense.amount, 0)
                      .toFixed(2)}
                  </h2>
                </div>
              </>
            )}
          </>
        )}
      </div>
    </div>
  );
}
