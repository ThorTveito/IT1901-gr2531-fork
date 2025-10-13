const API_BASE_URL = "http://localhost:8080/api";

export const poolService = {
  async createPool(name: string, participants: string[]) {
    const res = await fetch(`${API_BASE_URL}/pools`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ name: name, participants: participants }),
    });

    if (!res.ok) {
      throw new Error(`Failed to create pool: ${res.status}`);
    }

    return res.json();
  },
};
