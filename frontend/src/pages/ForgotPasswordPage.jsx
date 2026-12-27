import { useState } from "react";
import { Link } from "react-router-dom";
import { api, errorText } from "../api/client.js";
import logo from "../assets/auraxl-logo.jpg";

export default function ForgotPasswordPage() {
  const [email, setEmail] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setMessage("");
    setSubmitting(true);
    try {
      const res = await api.forgotPassword(email.trim());
      setMessage(res.message);
    } catch (err) {
      setError(errorText(err));
    } finally {
      setSubmitting(false);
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
          </p>
        </div>

        <p className="auth-hero__foot">
          Auraexcel Private Limited, Pune, India · Authorized partner of MK-Messtechnik GmbH &amp; BOLAB Systems GmbH
        </p>
      </section>

      <section className="auth-pane">
        <form className="auth-card" onSubmit={handleSubmit}>
          <img className="logo auth-card__mobile-logo" src={logo} alt="AuraXL, Radiating Excellence" />

          <div style={{ display: "flex", flexDirection: "column", gap: 14 }}>
            <div>
              <h2>Forgot password</h2>
              <p className="muted" style={{ marginTop: 4 }}>
                Enter your account email and we will send you a password reset link.
              </p>
            </div>

            {error && <p className="alert" role="alert">{error}</p>}
            {message && <p className="alert success">{message}</p>}

            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="email">Email</label>
              <input
                id="email"
                type="email"
                autoComplete="email"
                required
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                placeholder="name@company.com"
              />
            </div>

            <button type="submit" className="btn btn--primary" disabled={submitting} style={{ marginTop: 4 }}>
              {submitting ? "Sending…" : "Send reset link"}
            </button>

            <p className="auth-links">
              <Link to="/login">Back to Sign In</Link>
            </p>
          </div>
        </form>
      </section>
    </div>
  );
}