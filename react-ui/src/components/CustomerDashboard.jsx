import React, { useState, useEffect } from "react";
import { getAuth, myTransactions, topup, withdraw } from "../services/api";

export default function CustomerDashboard() {
  const [transactions, setTransactions] = useState([]);
  const [amount, setAmount] = useState("");
  const [type, setType] = useState("topup");
  const [cardNumber, setCardNumber] = useState("");
  const [pin, setPin] = useState("");
  const [message, setMessage] = useState("");

  useEffect(() => {
    loadTransactions();
  }, []);

  const loadTransactions = async () => {
    try {
      const data = await myTransactions();
      setTransactions(data);
    } catch (err) {
      setMessage("Failed to load transactions");
    }
  };

  const handleTransaction = async (e) => {
    e.preventDefault();
    try {
      let result;
      if (type === "topup") {
        result = await topup(cardNumber, pin, parseFloat(amount));
      } else {
        result = await withdraw(cardNumber, pin, parseFloat(amount));
      }
      setMessage(result.message || "Transaction complete");
      loadTransactions();
    } catch (err) {
      setMessage("Transaction failed");
    }
  };

  return (
    <div className="min-h-screen bg-gray-100 p-8">
      <h1 className="text-3xl font-bold text-blue-700 mb-6">Customer Dashboard</h1>

      {/* Transaction Form */}
      <div className="bg-white p-6 rounded-xl shadow-lg mb-8">
        <h2 className="text-xl font-semibold mb-4">Make a Transaction</h2>
        <form onSubmit={handleTransaction} className="space-y-4">
          <input
            type="text"
            placeholder="Card Number"
            value={cardNumber}
            onChange={(e) => setCardNumber(e.target.value)}
            className="w-full px-4 py-2 border rounded-lg"
            required
          />
          <input
            type="password"
            placeholder="PIN"
            value={pin}
            onChange={(e) => setPin(e.target.value)}
            className="w-full px-4 py-2 border rounded-lg"
            required
          />
          <input
            type="number"
            placeholder="Amount"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            className="w-full px-4 py-2 border rounded-lg"
            required
          />
          <select
            value={type}
            onChange={(e) => setType(e.target.value)}
            className="w-full px-4 py-2 border rounded-lg"
          >
            <option value="topup">Top Up</option>
            <option value="withdraw">Withdraw</option>
          </select>
          <button
            type="submit"
            className="w-full bg-green-600 text-white py-2 rounded-lg hover:bg-green-700"
          >
            Submit
          </button>
        </form>
        {message && <p className="mt-4 text-red-600">{message}</p>}
      </div>

      {/* Transactions Table */}
      <div className="bg-white p-6 rounded-xl shadow-lg">
        <h2 className="text-xl font-semibold mb-4">My Transactions</h2>
        <table className="w-full border">
          <thead>
            <tr className="bg-gray-200">
              <th className="px-4 py-2 border">Date</th>
              <th className="px-4 py-2 border">Type</th>
              <th className="px-4 py-2 border">Amount</th>
              <th className="px-4 py-2 border">Status</th>
            </tr>
          </thead>
          <tbody>
            {transactions.map((t, i) => (
              <tr key={i} className="text-center">
                <td className="border px-4 py-2">{t.timestamp || "-"}</td>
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
