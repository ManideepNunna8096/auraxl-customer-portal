import { useState } from "react";
import { Link, Navigate, useSearchParams } from "react-router-dom";
import { api, errorText } from "../api/client.js";
import { useAuth } from "../auth/AuthContext.jsx";
import logo from "../assets/auraxl-logo.jpg";

const PASSWORD_RULE = /^(?=.*[A-Za-z])(?=.*\d).{8,100}$/;

function AuthHero() {
  return (
    <section className="auth-hero" aria-label="AuraXL EMC testing platform">
      <div className="auth-brand-pill">
        <img className="logo" src={logo} alt="AuraXL, Radiating Excellence" />
      </div>

      <div className="auth-hero__copy">
        <span className="auth-eyebrow">Create Your Portal Account</span>
        <h1>Start submitting and tracking EMC test requests online.</h1>
        <p>
          New customer companies are activated immediately. Accounts joining an existing
          company or registering as lab engineers are verified by an AuraXL admin.
        </p>
      </div>

      <div className="auth-metrics">
        <div className="auth-metric">
          <strong>Company Isolation</strong>
          <span>Your team sees only your organization&apos;s requests</span>
        </div>
        <div className="auth-metric">
          <strong>Secure File Handling</strong>
          <span>PDF, drawings, test plans &amp; final reports</span>
        </div>
        <div className="auth-metric">
          <strong>50+ Years Experience</strong>
          <span>India, Germany &amp; Japan automotive EMC expertise</span>
        </div>
        <div className="auth-metric">
          <strong>Authorized Partner</strong>
          <span>MK-Messtechnik GmbH &amp; BOLAB Systems GmbH</span>
        </div>
      </div>

      <p className="auth-hero__foot">
        Auraexcel Private Limited, Pune, India · Radiating Excellence
      </p>
    </section>
  );
}

export default function RegisterPage() {
  const { user } = useAuth();
  const [params] = useSearchParams();

  const [role, setRole] = useState(params.get("type") === "engineer" ? "ENGINEER" : "CUSTOMER");
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [companyName, setCompanyName] = useState("");
  const [password, setPassword] = useState("");
  const [confirm, setConfirm] = useState("");
  const [error, setError] = useState("");
  const [result, setResult] = useState(null);
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/requests" replace />;

  async function handleSubmit(event) {
    event.preventDefault();
    setError("");
    if (!PASSWORD_RULE.test(password)) {
      setError("Password must be 8 to 100 characters with at least one letter and one digit");
      return;
    }
    if (password !== confirm) {
      setError("The two passwords do not match");
      return;
    }
    setBusy(true);
    try {
      const res = await api.register({
        role, fullName, email, password,
        companyName: role === "CUSTOMER" ? companyName : null,
      });
      setResult(res);
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  if (result) {
    return (
      <div className="auth-split">
        <AuthHero />
        <section className="auth-pane">
          <div className="auth-card">
            <img className="logo auth-card__mobile-logo" src={logo} alt="AuraXL, Radiating Excellence" />
            <h2>Registration received</h2>
            <p className="notice" role="status">{result.message}</p>
            <Link className="btn btn--primary" to={`/login?portal=${role}`}>Go to sign in</Link>
          </div>
        </section>
      </div>
    );
  }

  return (
    <div className="auth-split">
      <AuthHero />
      <section className="auth-pane">
        <form className="auth-card" onSubmit={handleSubmit}>
          <img className="logo auth-card__mobile-logo" src={logo} alt="AuraXL, Radiating Excellence" />
          <h2>Create an account</h2>

          <div className="tabs" role="tablist" aria-label="Account type">
            {["CUSTOMER", "ENGINEER"].map((r) => (
              <button type="button" key={r} role="tab" aria-selected={role === r}
                className={"tab" + (role === r ? " tab--active" : "")}
                onClick={() => { setRole(r); setError(""); }}>
                {r === "CUSTOMER" ? "Customer" : "Engineer"}
              </button>
            ))}
          </div>

          <p className="muted" style={{ fontSize: 13 }}>
            {role === "CUSTOMER"
              ? "A new company is activated at once. If your company is already registered, an admin must approve you first."
              : "Engineer accounts are activated after an AuraXL admin approves them."}
          </p>

          {error && <p className="alert" role="alert">{error}</p>}

          <div className="field" style={{ marginBottom: 0 }}>
            <label htmlFor="name">Full name</label>
            <input id="name" value={fullName} onChange={(e) => setFullName(e.target.value)} required />
          </div>
          <div className="field" style={{ marginBottom: 0 }}>
            <label htmlFor="remail">Email</label>
            <input id="remail" type="email" autoComplete="username" value={email}
              onChange={(e) => setEmail(e.target.value)} required />
          </div>
          {role === "CUSTOMER" && (
            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="company">Company name</label>
              <input id="company" value={companyName} onChange={(e) => setCompanyName(e.target.value)} required />
            </div>
          )}
          <div className="field" style={{ marginBottom: 0 }}>
            <label htmlFor="rpass">Password</label>
            <input id="rpass" type="password" autoComplete="new-password" value={password}
              onChange={(e) => setPassword(e.target.value)} required />
          </div>
          <div className="field" style={{ marginBottom: 0 }}>
            <label htmlFor="rconf">Confirm password</label>
            <input id="rconf" type="password" autoComplete="new-password" value={confirm}
              onChange={(e) => setConfirm(e.target.value)} required />
          </div>

          <button className="btn btn--primary" disabled={busy} style={{ marginTop: 4 }}>
            {busy ? "Creating…" : "Register"}
          </button>

          <p className="auth-links">
            <span className="muted">Already registered?</span>
            <Link to={`/login?portal=${role}`}>Sign in</Link>
          </p>
        </form>
      </section>
    </div>
  );
}