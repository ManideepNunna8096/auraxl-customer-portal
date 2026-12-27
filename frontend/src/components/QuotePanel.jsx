import { useCallback, useEffect, useState } from "react";
import { api, errorText } from "../api/client.js";
import { fmt } from "../lib/status.js";

const money = (amount, currency) =>
  new Intl.NumberFormat("en-IN", { style: "currency", currency }).format(amount);
const EMPTY = { amount: "", validUntil: "", notes: "" };

export default function QuotePanel({ request, canWork }) {
  const [quotes, setQuotes] = useState([]);
  const [form, setForm] = useState(EMPTY);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(
    () => api.quotes(request.id).then(setQuotes).catch((e) => setError(errorText(e))),
    [request.id]
  );
  useEffect(() => { load(); }, [load, request.status]);

  const canIssue = canWork && request.status === "UNDER_REVIEW";
  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.issueQuote(request.id, {
        amount: Number(form.amount),
        validUntil: form.validUntil,
        notes: form.notes || null,
      });
      setForm(EMPTY);
      await load();
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="card">
      <h2>Quote</h2>
      {error && <p className="alert" role="alert" style={{ marginTop: 10 }}>{error}</p>}

      {quotes.length === 0 ? (
        <p className="muted" style={{ marginTop: 10 }}>No quote available yet.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>Amount</th><th>Valid until</th><th>Status</th><th>Issued by</th><th>Issued</th><th>Notes</th></tr>
            </thead>
            <tbody>
              {quotes.map((q) => (
                <tr key={q.id}>
                  <td><strong>{money(q.amount, q.currency)}</strong></td>
                  <td>{q.validUntil}</td>
                  <td>{q.status}</td>
                  <td>{q.createdByName}</td>
                  <td>{fmt(q.createdAt)}</td>
                  <td style={{ whiteSpace: "normal" }}>{q.notes ?? "-"}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {canIssue && (
        <form onSubmit={submit} style={{ marginTop: 14 }}>
          <div className="row">
            <div className="field">
              <label htmlFor="qa">Amount (INR)</label>
              <input id="qa" type="number" min="0" step="0.01" value={form.amount} onChange={set("amount")} />
            </div>
            <div className="field">
              <label htmlFor="qv">Valid until</label>
              <input id="qv" type="date" value={form.validUntil} onChange={set("validUntil")} />
            </div>
          </div>
          <div className="field">
            <label htmlFor="qn">Notes</label>
            <input id="qn" value={form.notes} onChange={set("notes")} />
          </div>
          <button className="btn btn--primary" disabled={busy}>Issue quote</button>
        </form>
      )}
    </div>
  );
}