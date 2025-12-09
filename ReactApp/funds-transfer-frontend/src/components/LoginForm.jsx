import React from "react";

export function LoginForm({
  username,
  password,
  onChange,
  onSubmit,
  loading,
  error,
  token,
  onLogout,
}) {
  return (
    <div className="card">
      <div className="card-header">
        <h2>Login</h2>
      </div>

      <div className="card-body">
        {token ? (
          <div className="logged-in-box">
            <p className="text-success">
              Logged in. JWT stored in memory (and localStorage).
            </p>
            <button className="btn btn-outline" onClick={onLogout}>
              Logout
            </button>
          </div>
        ) : (
          <form onSubmit={onSubmit} className="form">
            <div className="form-row">
              <label>Username</label>
              <input
                name="username"
                value={username}
                onChange={onChange}
                placeholder="Username"
                autoComplete="username"
              />
            </div>
            <div className="form-row">
              <label>Password</label>
              <input
                type="password"
                name="password"
                value={password}
                onChange={onChange}
                placeholder="Password"
                autoComplete="current-password"
              />
            </div>
            <button className="btn btn-primary" type="submit" disabled={loading}>
              {loading ? "Logging in..." : "Login"}
            </button>
            {error && <p className="text-error mt-sm">{error}</p>}
          </form>
        )}
      </div>
    </div>
  );
}
