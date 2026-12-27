import { useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { api, errorText } from "../api/client.js";
import logo from "../assets/auraxl-logo.jpg";

export default function ResetPasswordPage() {
  const [params] = useSearchParams();
  const token = params.get("token") || "";
  const [newPassword, setNewPassword] = useState("");
  const [confirmPassword, setConfirmPassword] = useState("");
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setMessage("");

    if (!token) {
      setError("Reset token is missing from the link.");
      return;
    }
    if (newPassword !== confirmPassword) {
      setError("Passwords do not match.");
      return;
    }

    setSubmitting(true);
    try {
      const res = await api.resetPassword(token, newPassword);
      setMessage(res.message);
      setNewPassword("");
      setConfirmPassword("");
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
              <h2>Reset password</h2>
              <p className="muted" style={{ marginTop: 4 }}>
                Choose a new password (8–100 characters, at least one letter and one digit).
              </p>
            </div>

            {error && <p className="alert" role="alert">{error}</p>}
            {message && (
              <p className="alert success">
                {message} <Link to="/login">Sign in</Link>
              </p>
            )}

            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="newPassword">New Password</label>
              <input
                id="newPassword"
                type="password"
                autoComplete="new-password"
                required
                minLength={8}
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
              />
            </div>

            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="confirmPassword">Confirm New Password</label>
              <input
                id="confirmPassword"
                type="password"
                autoComplete="new-password"
                required
                minLength={8}
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
              />
            </div>

            <button type="submit" className="btn btn--primary" disabled={submitting || !token} style={{ marginTop: 4 }}>
              {submitting ? "Resetting…" : "Reset password"}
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