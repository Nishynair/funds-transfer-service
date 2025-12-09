const API_BASE_URL = "http://localhost:8080";

// login and get token
export async function login(username, password) {
  const res = await fetch(`${API_BASE_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ username, password }),
  });

  if (!res.ok) {
    let message = `Login failed with status: ${res.status}`;
    try {
      const error = await res.json();
      if (error && error.message) message = error.message;
    } catch {
      console.warn("JSON parse error");
    }
    throw new Error(message);
  }

  const data = await res.json();
  if (!data.token) {
    throw new Error("No token returned from server");
  }
  return data.token;
}

export async function getAccounts(token, userId) {
  const res = await fetch(`${API_BASE_URL}/accounts/${userId}`, {
    headers: {
      Authorization: `Bearer ${token}`,
    },
  });

  if (!res.ok) {
    let message = `Failed to load account(s): ${res.status}`;
    try {
      const error = await res.json();
      if (error && error.message) message = error.message;
    } catch {
      console.warn("JSON parse error");
    }
    throw new Error(message);
  }

  return res.json();
}

export async function createTransfer(token, payload) {
  const res = await fetch(`${API_BASE_URL}/transfers`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
    },
    body: JSON.stringify(payload),
  });

  if (!res.ok) {
    let message = `Transfer failed with status: ${res.status}`;
    try {
      const error = await res.json();
      if (error && error.message) message = error.message;
    } catch {
      console.warn("JSON parse error")
    }
    throw new Error(message);
  }

  return res.json();
}
