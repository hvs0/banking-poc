import React, { useState, useEffect } from "react";
import { adminTransactions } from "../services/api";

export default function AdminDashboard() {
  const [transactions, setTransactions] = useState([]);
  const [message, setMessage] = useState("");

  useEffect(() => {
    loadTransactions();
  }, []);

  const loadTransactions = async () => {
    try {
      const data = await adminTransactions();
      setTransactions(data);
    } catch (err) {
      setMessage("Failed to load transactions");
    }
  };

  return (
    <div className="min-h-screen bg-gray-100 p-8">
      <h1 className="text-3xl font-bold text-purple-700 mb-6">Super Admin Dashboard</h1>
      <div className="bg-white p-6 rounded-xl shadow-lg">
        <h2 className="text-xl font-semibold mb-4">All Transactions</h2>
        {message && <p className="text-red-600">{message}</p>}
        <table className="w-full border">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2 border">User</th>
              <th className="px-4 py-2 border">Card Number</th>
              <th className="px-4 py-2 border">Type</th>
              <th className="px-4 py-2 border">Amount</th>
              <th className="px-4 py-2 border">Status</th>
            </tr>
          </thead>
          <tbody>
            {transactions.map((t, i) => (
              <tr key={i} className="text-center">
                <td className="border px-4 py-2">{t.username}</td>
                <td className="border px-4 py-2">{t.cardNumber}</td>
                <td className="border px-4 py-2">{t.type}</td>
                <td className="border px-4 py-2">{t.amount}</td>
                <td
                  className={`border px-4 py-2 ${
                    t.status === "APPROVED" ? "text-green-600" : "text-red-600"
                  }`}
                >
                  {t.status}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
