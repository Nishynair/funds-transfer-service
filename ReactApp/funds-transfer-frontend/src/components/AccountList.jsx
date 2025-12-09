import React from "react";

export function AccountList({ accounts, onRefresh, loading, error, userId }) {
  return (
    <div className="card">
      <div className="card-header header-row">
        <h2>Accounts</h2>
        <button className="btn btn-outline" onClick={onRefresh} disabled={loading}>
          {loading ? "Loading..." : `Refresh (userId = ${userId})`}
        </button>
      </div>

      <div className="card-body">
        {error && <p className="text-error mb-sm">{error}</p>}

        {accounts.length === 0 && !error && (
          <p className="text-muted">No accounts loaded yet.</p>
        )}

        {accounts.length > 0 && (
          <table className="accounts-table">
            <thead>
              <tr>
                <th>Account</th>
                <th>Type</th>
                <th>Currency</th>
                <th className="text-right">Balance</th>
              </tr>
            </thead>
            <tbody>
              {accounts.map((acc) => (
                <tr key={acc.accountNumber}>
                  <td>{acc.accountNumber}</td>
                  <td>{acc.accountType}</td>
                  <td>{acc.currency}</td>
                  <td className="text-right">{acc.balance}</td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}
