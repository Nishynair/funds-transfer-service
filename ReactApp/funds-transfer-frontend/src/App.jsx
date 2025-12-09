import React, { useEffect, useState } from "react";
import "./styles.css";
import { login, getAccounts, createTransfer } from "./api/client";
import { LoginForm } from "./components/LoginForm";
import { AccountList } from "./components/AccountList";
import { TransferForm } from "./components/TransferForm";

const DEMO_USER_ID = 1;

function App() {
  const [token, setToken] = useState(null);

  const [loginForm, setLoginForm] = useState({
    username: "",
    password: "",
  });
  const [loginError, setLoginError] = useState("");

  const [accounts, setAccounts] = useState([]);
  const [accountsError, setAccountsError] = useState("");

  const [transferForm, setTransferForm] = useState({
    sourceAccountNumber: "",
    destinationAccountNumber: "",
    amount: "",
    currency: "IDR",
  });
  const [transferResult, setTransferResult] = useState("");

  const [loadingLogin, setLoadingLogin] = useState(false);
  const [loadingAccounts, setLoadingAccounts] = useState(false);
  const [loadingTransfer, setLoadingTransfer] = useState(false);

  // Load token on first render for simplicity in this demo
  useEffect(() => {
    const stored = window.localStorage.getItem("jwt");
    if (stored) {
      setToken(stored);
    }
  }, []);

  const handleLoginChange = (e) => {
    const { name, value } = e.target;
    setLoginForm((prev) => ({ ...prev, [name]: value }));
  };

  const handleLoginSubmit = async (e) => {
    e.preventDefault();
    setLoginError("");
    setAccountsError("");
    setTransferResult("");

    setLoadingLogin(true);
    try {
      const jwt = await login(loginForm.username, loginForm.password);
      setToken(jwt);
      window.localStorage.setItem("jwt", jwt);
      await handleFetchAccounts(jwt); // pre-load accounts
    } catch (err) {
      setLoginError(err.message || "Login failed");
    } finally {
      setLoadingLogin(false);
    }
  };

  const handleFetchAccounts = async (jwtOverride) => {
    const jwt = jwtOverride || token;
    if (!jwt) {
      setAccountsError("You must be logged in first");
      return;
    }

    setAccountsError("");
    setTransferResult("");
    setLoadingAccounts(true);

    try {
      const data = await getAccounts(jwt, DEMO_USER_ID);
      setAccounts(data || []);

      if (data && data.length > 0) {
        setTransferForm((prev) => ({
          ...prev,
          sourceAccountNumber: data[0].accountNumber,
          currency: data[0].currency || "IDR",
        }));
      }
    } catch (err) {
      setAccountsError(err.message || "Failed to load accounts");
    } finally {
      setLoadingAccounts(false);
    }
  };

  const handleTransferChange = (e) => {
    const { name, value } = e.target;
    setTransferForm((prev) => ({
      ...prev,
      [name]: value,
    }));
  };

  const handleTransferSubmit = async (e) => {
    e.preventDefault();
    setTransferResult("");

    if (!token) {
      setTransferResult("You must be logged in to perform transfers");
      return;
    }

    const payload = {
      sourceAccountNumber: transferForm.sourceAccountNumber,
      destinationAccountNumber: transferForm.destinationAccountNumber,
      amount: Number(transferForm.amount),
      currency: transferForm.currency,
    };

    setLoadingTransfer(true);
    try {
      const response = await createTransfer(token, payload);
      setTransferResult(
        `Transfer SUCCESS: ${response.amount} ${response.currency} from ${response.sourceAccount} to ${response.destinationAccount}`
      );
      await handleFetchAccounts(); // refresh balances
    } catch (err) {
      setTransferResult(`Transfer failed: ${err.message}`);
    } finally {
      setLoadingTransfer(false);
    }
  };

  const handleLogout = () => {
    setToken(null);
    window.localStorage.removeItem("jwt");
    setAccounts([]);
    setTransferForm({
      sourceAccountNumber: "",
      destinationAccountNumber: "",
      amount: "",
      currency: "IDR",
    });
    setTransferResult("");
    setLoginError("");
    setAccountsError("");
  };

  return (
    <div className="app-root">
      <header className="app-header">
        <h1>Funds Transfer Demo</h1>
        <p className="app-subtitle">
          Simple React client for the Spring Boot Funds Transfer Service.
        </p>
      </header>

      <main className="app-main">
        <LoginForm
          username={loginForm.username}
          password={loginForm.password}
          onChange={handleLoginChange}
          onSubmit={handleLoginSubmit}
          loading={loadingLogin}
          error={loginError}
          token={token}
          onLogout={handleLogout}
        />

        {token && (
          <>
            <AccountList
              accounts={accounts}
              onRefresh={handleFetchAccounts}
              loading={loadingAccounts}
              error={accountsError}
              userId={DEMO_USER_ID}
            />

            <TransferForm
              accounts={accounts}
              form={transferForm}
              onChange={handleTransferChange}
              onSubmit={handleTransferSubmit}
              loading={loadingTransfer}
              resultMessage={transferResult}
            />
          </>
        )}
      </main>
    </div>
  );
}

export default App;
