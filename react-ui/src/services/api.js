// react-ui/src/services/api.js

// ---- Auth helpers (stored in sessionStorage) -------------------------------
let auth = null;

export function setAuth(username, password) {
  auth = { username, password };
  sessionStorage.setItem("auth", JSON.stringify(auth));
}

export function getAuth() {
  if (auth) return auth;
  const stored = sessionStorage.getItem("auth");
  if (stored) auth = JSON.parse(stored);
  return auth;
}

export function clearAuth() {
  auth = null;
  sessionStorage.removeItem("auth");
}

function authHeader() {
  const a = getAuth();
  if (!a?.username || !a?.password) return {};
  // Basic auth (username:password -> base64)
  const token = btoa(`${a.username}:${a.password}`);
  return { Authorization: `Basic ${token}` };
}

// ---- Base URLs (use .env overrides if you want) ----------------------------
// Defaults match your current setup: System1 (router) :8080, System2 (core) :8082
const SYSTEM1 = import.meta.env.VITE_SYSTEM1 || "http://localhost:8080";
const SYSTEM2 = import.meta.env.VITE_SYSTEM2 || "http://localhost:8082";

// ---- Small fetch helper to get JSON + human errors -------------------------
async function fetchJSON(url, options = {}) {
  const res = await fetch(url, options);
  const text = await res.text(); // read once
  let data;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = { message: text };
  }

  if (!res.ok) {
    const msg =
      data?.message ||
      data?.error ||
      `${res.status} ${res.statusText}` ||
      "Request failed";
    const err = new Error(msg);
    err.status = res.status;
    err.data = data;
    throw err;
  }
  return data;
}

// ---- Public API you’ll use in the UI --------------------------------------
/**
 * Send a topup via System 1 router -> routes to System 2 if card starts with 4
 */
export async function topup(cardNumber, pin, amount) {
  const body = { cardNumber, pin, amount, type: "topup" };
  return fetchJSON(`${SYSTEM1}/transaction`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
      ...authHeader(),
    },
    body: JSON.stringify(body),
  });
}

/**
 * Send a withdraw via System 1 router -> routes to System 2 if card starts with 4
 */
export async function withdraw(cardNumber, pin, amount) {
  const body = { cardNumber, pin, amount, type: "withdraw" };
  return fetchJSON(`${SYSTEM1}/transaction`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      Accept: "application/json",
      ...authHeader(),
    },
    body: JSON.stringify(body),
  });
}

/**
 * Customer’s own txns from System 2
 */
export async function myTransactions() {
  return fetchJSON(`${SYSTEM2}/me/transactions`, {
    headers: {
      Accept: "application/json",
      ...authHeader(),
    },
  });
}

/**
 * Admin view: all txns from System 2
 */
export async function adminTransactions() {
  return fetchJSON(`${SYSTEM2}/admin/transactions`, {
    headers: {
      Accept: "application/json",
      ...authHeader(),
    },
  });
}

/**
 * Optional: balance endpoint (only if you implemented /me/balance on System 2)
 */
export async function meBalance() {
  return fetchJSON(`${SYSTEM2}/me/balance`, {
    headers: {
      Accept: "application/json",
      ...authHeader(),
    },
  });
}

// Expose base URLs for debugging in the UI if needed
export const endpoints = { SYSTEM1, SYSTEM2 };
