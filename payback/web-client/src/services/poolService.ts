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

const API_BASE_URL = window.location.hostname.includes('che.stud.ntnu.no') ? `${process.env.REACT_APP_API_BASE_URL}/api` : "http://localhost:8080/api"

export const poolService = {
  async getAllPools(): Promise<Pool[]> {
    try {
      const response = await fetch(`${API_BASE_URL}/pools`, {
        mode: 'cors',          
        credentials: 'omit'     
      });
      if (!response.ok) {
        throw new Error(`HTTP ${response.status}: ${response.statusText}`);
      }
      return await response.json();
    } catch (error) {
      console.error("Failed to fetch pools:", error);
      throw error;
    }
  },

  async getPoolById(id: string): Promise<Pool | null> {
    try {
      const pools = await this.getAllPools();
      return pools.find((pool) => pool.id === id) || null;
    } catch (error) {
      console.error("Failed to fetch pool by ID:", error);
      throw error;
    }
  },

  async createPool(name: string, participants: string[]) {
    const response = await fetch(`${API_BASE_URL}/pools`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ name: name, participants: participants }),
    });

    if (!response.ok) {
      throw new Error(`Failed to create pool: ${response.status}`);
    }

    return response.json();
  },

  async updatePool(pool: Pool) {
    const response = await fetch(`${API_BASE_URL}/pools/${pool.id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(pool)
    });

    if(!response.ok) {
      throw new Error(`Failed to update pool: ${response.status}`);
    }

    return response.json();
  },

   async settlePool(poolId: string): Promise<Transaction[]> {
    try {
      const response = await fetch(`${API_BASE_URL}/pools/${poolId}/settle`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        mode: 'cors',
        credentials: 'omit'
      });

      if (!response.ok) {
        throw new Error(`Failed to settle pool: ${response.status}`);
      }

      return await response.json();
    } catch (error) {
      console.error("Failed to settle pool:", error);
      throw error;
    }
  }
};


export type { Pool, User, Expense, Transaction };
