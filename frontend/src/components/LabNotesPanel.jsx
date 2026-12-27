import { useCallback, useEffect, useState } from "react";
import { api, errorText } from "../api/client.js";
import { NOTE_TYPE_LABEL, TERMINAL, fmt } from "../lib/status.js";

export default function LabNotesPanel({ request, canWork, isStaff }) {
  const [notes, setNotes] = useState([]);
  const [type, setType] = useState("NOTE");
  const [body, setBody] = useState("");
  const [visible, setVisible] = useState(false);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(
    () => api.labNotes(request.id).then(setNotes).catch((e) => setError(errorText(e))),
    [request.id]
  );
  useEffect(() => { load(); }, [load]);

  const canAdd = canWork && !TERMINAL.includes(request.status);

  async function submit(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      await api.addLabNote(request.id, { type, body, customerVisible: visible });
      setBody("");
      setVisible(false);
      await load();
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  return (
    <div className="card">
      <h2>Lab notes</h2>
      {error && <p className="alert" role="alert" style={{ marginTop: 10 }}>{error}</p>}

      {notes.length === 0 && <p className="muted" style={{ marginTop: 10 }}>No lab notes yet.</p>}
      {notes.map((n) => (
        <div className="note" key={n.id}>
          <div className="muted">
            <span className="tag">{NOTE_TYPE_LABEL[n.type]}</span>{" "}
            {isStaff && (
              <span className={"tag" + (n.customerVisible ? "" : " tag--internal")}>
                {n.customerVisible ? "Visible to customer" : "Internal"}
              </span>
            )}{" "}
            {n.authorName} · {fmt(n.createdAt)}
          </div>
          <p style={{ marginTop: 4 }}>{n.body}</p>
        </div>
      ))}

      {canAdd && (
        <form onSubmit={submit} style={{ marginTop: 14 }}>
          <div className="field">
            <label htmlFor="nt">Type</label>
            <select id="nt" value={type} onChange={(e) => setType(e.target.value)}>
              {Object.entries(NOTE_TYPE_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
            </select>
          </div>
          <div className="field">
            <label htmlFor="nb">Note</label>
            <textarea id="nb" rows={3} value={body} onChange={(e) => setBody(e.target.value)} />
          </div>
          <label className="inline-check" style={{ marginBottom: 14 }}>
            <input type="checkbox" checked={visible} onChange={(e) => setVisible(e.target.checked)} />
            Visible to the customer
          </label>
          <button className="btn btn--primary" disabled={busy}>Add note</button>
        </form>
      )}
    </div>
  );
}