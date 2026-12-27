import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate, useSearchParams } from "react-router-dom";
import { useAuth } from "../auth/AuthContext.jsx";
import logo from "../assets/auraxl-logo.jpg";

const PORTALS = [
  { key: "CUSTOMER", label: "Customer", blurb: "Submit and track test requests for your company.", register: true },
  { key: "ENGINEER", label: "Engineer", blurb: "AuraXL lab staff: work on your assigned requests.", register: true },
  { key: "ADMIN", label: "Admin", blurb: "Administration, assignment and approvals.", register: false },
];

export default function LoginPage() {
  const { user, login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [params] = useSearchParams();

  const initial = PORTALS.find((p) => p.key === params.get("portal")?.toUpperCase())?.key ?? "CUSTOMER";
  const [portal, setPortal] = useState(initial);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  if (user) return <Navigate to="/requests" replace />;

  const current = PORTALS.find((p) => p.key === portal);

  function selectPortal(key) {
    setPortal(key);
    setError("");
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await login(email, password, portal);
      navigate(location.state?.from?.pathname ?? "/requests", { replace: true });
    } catch (e) {
      setError(e.message);
      setBusy(false);
    }
  }

  return (
    <div className="auth-split">
      <section className="auth-hero" aria-label="AuraXL EMC testing platform">
        <div className="auth-brand-pill">
          <img className="logo" src={logo} alt="AuraXL, Radiating Excellence" />
        </div>

        <div className="auth-hero__copy">
          <span className="auth-eyebrow">Your Partner in EMC Excellence</span>
          <h1>From request intake to delivered test report — in one tracked workspace.</h1>
          <p>
            Submit automotive LV, HV, EV &amp; ADAS EMC requests, share schematics securely,
            approve quotes, track lab bookings, and collaborate directly with AuraXL engineers.
            Built to complement <strong>Aquair</strong> live EMC test data.
          </p>
        </div>

        <div className="auth-metrics">
          <div className="auth-metric">
            <strong>Up to 3× Faster</strong>
            <span>Reports delivered in hours — critical cases in minutes</span>
          </div>
          <div className="auth-metric">
            <strong>Up to 2× More Economical</strong>
            <span>Lower validation cost &amp; debug-friendly lab setup</span>
          </div>
          <div className="auth-metric">
            <strong>50+ Years Experience</strong>
            <span>Combined EMC leadership across India, Germany &amp; Japan</span>
          </div>
          <div className="auth-metric">
            <strong>300 V/m &amp; 2.1 GHz BCI</strong>
            <span>UN-ECE R10 Rev. 7, AIS 004, ISO, LV123/124 &amp; VW 80000</span>
          </div>
        </div>

        <p className="auth-hero__foot">
          Auraexcel Private Limited, Pune, India · Authorized partner of MK-Messtechnik GmbH &amp; BOLAB Systems GmbH
        </p>
      </section>

      <section className="auth-pane">
        <form className="auth-card" onSubmit={handleSubmit}>
          <img className="logo auth-card__mobile-logo" src={logo} alt="AuraXL, Radiating Excellence" />

          <div className="tabs" role="tablist" aria-label="Sign in as">
            {PORTALS.map((p) => (
              <button type="button" key={p.key} role="tab" id={`tab-${p.key}`}
                aria-selected={portal === p.key} aria-controls="login-panel"
                className={"tab" + (portal === p.key ? " tab--active" : "")}
                onClick={() => selectPortal(p.key)}>
                {p.label}
              </button>
            ))}
          </div>

          <div id="login-panel" role="tabpanel" aria-labelledby={`tab-${portal}`}
            style={{ display: "flex", flexDirection: "column", gap: 14 }}>
            <div>
              <h2>{current.label} sign in</h2>
              <p className="muted" style={{ marginTop: 4 }}>{current.blurb}</p>
            </div>

            {error && <p className="alert" role="alert">{error}</p>}

            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="email">Email</label>
              <input id="email" type="email" autoComplete="username" value={email}
                onChange={(e) => setEmail(e.target.value)} required />
            </div>
            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="password">Password</label>
              <input id="password" type="password" autoComplete="current-password" value={password}
                onChange={(e) => setPassword(e.target.value)} required />
              <div style={{ textAlign: "right", marginTop: 6, fontSize: 13 }}>
                <Link to="/forgot-password">Forgot password?</Link>
              </div>
            </div>

            <button className="btn btn--primary" disabled={busy} style={{ marginTop: 4 }}>
              {busy ? "Signing in…" : `Sign in as ${current.label}`}
            </button>

            {current.register ? (
              <p className="auth-links">
                <span className="muted">New here?</span>
                <Link to={`/register?type=${current.key.toLowerCase()}`}>
                  Register as {current.label.toLowerCase()}
                </Link>
              </p>
            ) : (
              <p className="muted" style={{ textAlign: "center", fontSize: 12 }}>
                Admin accounts are created by an existing administrator.
              </p>
            )}
          </div>
        </form>
      </section>
    </div>
  );
}