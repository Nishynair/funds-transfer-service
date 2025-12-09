import React from "react";

export function TransferForm({
  accounts,
  form,
  onChange,
  onSubmit,
  loading,
  resultMessage,
}) {
  const hasAccounts = accounts && accounts.length > 0;

  return (
    <div className="card">
      <div className="card-header">
        <h2>Transfer Funds</h2>
      </div>

      <div className="card-body">
        {!hasAccounts && (
          <p className="text-muted mb-sm">
            Load accounts first and ensure the user has at least one account.
          </p>
        )}

        <form onSubmit={onSubmit} className="form">
          <div className="form-row">
            <label>Source Account</label>
            <select
              name="sourceAccountNumber"
              value={form.sourceAccountNumber}
              onChange={onChange}
              disabled={!hasAccounts}
            >
              <option value="">Select account</option>
              {accounts.map((acc) => (
                <option key={acc.accountNumber} value={acc.accountNumber}>
                  {acc.accountNumber} ({acc.currency}) – balance: {acc.balance}
                </option>
              ))}
            </select>
          </div>

          <div className="form-row">
            <label>Destination Account</label>
            <input
              name="destinationAccountNumber"
              value={form.destinationAccountNumber}
              onChange={onChange}
              placeholder="ACC-2001"
            />
          </div>

          <div className="form-row">
            <label>Amount</label>
            <input
              type="number"
              name="amount"
              min="0"
              step="1"
              value={form.amount}
              onChange={onChange}
              placeholder="1000000"
            />
          </div>

          <div className="form-row">
            <label>Currency</label>
            <select
              name="currency"
              value={form.currency}
              onChange={onChange}
            >
              <option value="IDR">IDR</option>
              <option value="USD">USD</option>
            </select>
          </div>

          <button
            className="btn btn-primary"
            type="submit"
            disabled={loading || !form.sourceAccountNumber}
          >
            {loading ? "Processing..." : "Submit Transfer"}
          </button>
        </form>

        {resultMessage && (
          <p
            className={`mt-sm ${
              resultMessage.toLowerCase().startsWith("transfer success")
                ? "text-success"
                : "text-error"
            }`}
          >
            {resultMessage}
          </p>
        )}
      </div>
    </div>
  );
}
