import { useCallback, useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { api } from "../api/client.js";
import { useAuth } from "../auth/AuthContext.jsx";
import StatusBadge from "../components/StatusBadge.jsx";
import Stepper from "../components/Stepper.jsx";
import QuotePanel from "../components/QuotePanel.jsx";
import BookingPanel from "../components/BookingPanel.jsx";
import LabNotesPanel from "../components/LabNotesPanel.jsx";
import AttachmentsPanel from "../components/AttachmentsPanel.jsx";
import QueriesPanel from "../components/QueriesPanel.jsx";
import { ACTION_LABEL, EDITABLE, INTERFACES, REMARK_REQUIRED, STATUS_LABEL, fmt } from "../lib/status.js";

export default function RequestDetailPage() {
  const { id } = useParams();
  const { user } = useAuth();

  const [request, setRequest] = useState(null);
  const [transitions, setTransitions] = useState([]);
  const [history, setHistory] = useState([]);
  const [engineers, setEngineers] = useState([]);
  const [engineerId, setEngineerId] = useState("");
  const [pending, setPending] = useState(null);
  const [remark, setRemark] = useState("");
  const [error, setError] = useState("");
  const [notFound, setNotFound] = useState(false);
  const [busy, setBusy] = useState(false);

  const loadAll = useCallback(async () => {
    try {
      const [r, t, h] = await Promise.all([api.getRequest(id), api.transitions(id), api.history(id)]);
      setRequest(r);
      setTransitions(t);
      setHistory(h);
      setEngineerId(r.engineerId ?? "");
      setNotFound(false);
    } catch (e) {
      if (e.status === 404) setNotFound(true); else setError(e.message);
    }
  }, [id]);

  useEffect(() => { loadAll(); }, [loadAll]);

  useEffect(() => {
    if (user.role === "ADMIN") api.engineers().then(setEngineers).catch(() => {});
  }, [user.role]);

  async function run(action) {
    setBusy(true);
    setError("");
    try {
      await action();
      await loadAll();
    } catch (e) {
      setError(e.message);
    } finally {
      setBusy(false);
    }
  }

  const confirmTransition = () => run(async () => {
    await api.transition(id, pending, remark.trim() || null);
    setPending(null);
    setRemark("");
  });

  const assign = () => run(() => api.assign(id, Number(engineerId)));

  if (notFound) return <p className="alert" role="alert">Request not found.</p>;
  if (!request) return error ? <p className="alert" role="alert">{error}</p> : <p className="muted">Loading…</p>;

  const canEdit = user.role === "CUSTOMER" && EDITABLE.includes(request.status);
  const isStaff = user.role !== "CUSTOMER";
  const canWork = user.role === "ADMIN" || (user.role === "ENGINEER" && request.engineerId === user.id);

  return (
    <>
      <div className="page-head">
        <div>
          <h1>{request.requestNo} · {request.title}</h1>
          <p className="muted">{request.organizationName} · Engineer: {request.engineerName ?? "not assigned"}</p>
        </div>
        <div className="actions">
          <StatusBadge status={request.status} />
          {canEdit && <Link className="btn" to={`/requests/${id}/edit`}>Edit request</Link>}
        </div>
      </div>

      {error && <p className="alert" role="alert">{error}</p>}

      <Stepper status={request.status} />

      {transitions.length > 0 && (
        <div className="card">
          <h2>Actions</h2>
          <div className="actions" style={{ marginTop: 10 }}>
            {transitions.map((t) => (
              <button key={t} disabled={busy}
                className={"btn" + (t === "REJECTED" || t === "CANCELLED" ? " btn--danger" : " btn--primary")}
                onClick={() => { setPending(t); setRemark(""); }}>
                {ACTION_LABEL[t] ?? STATUS_LABEL[t]}
              </button>
            ))}
          </div>

          {pending && (
            <div style={{ marginTop: 14 }}>
              <div className="field">
                <label htmlFor="remark">
                  Remark {REMARK_REQUIRED.includes(pending) ? "(required)" : "(optional)"}
                </label>
                <textarea id="remark" rows={2} value={remark} onChange={(e) => setRemark(e.target.value)} />
              </div>
              <div className="actions">
                <button className="btn btn--primary" disabled={busy} onClick={confirmTransition}>
                  Confirm: {ACTION_LABEL[pending]}
                </button>
                <button className="btn" onClick={() => setPending(null)}>Back</button>
              </div>
            </div>
          )}
        </div>
      )}

      {user.role === "ADMIN" && (
        <div className="card">
          <h2>Assign engineer</h2>
          <div className="row" style={{ alignItems: "flex-end", marginTop: 10 }}>
            <div className="field" style={{ marginBottom: 0 }}>
              <label htmlFor="assignee">Engineer</label>
              <select id="assignee" value={engineerId} onChange={(e) => setEngineerId(e.target.value)}>
                <option value="">Select engineer</option>
                {engineers.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
              </select>
            </div>
            <button className="btn" style={{ flex: "0 0 auto" }} disabled={busy || !engineerId} onClick={assign}>
              Assign
            </button>
          </div>
        </div>
      )}

      <div className="card">
        <h2 style={{ marginBottom: 12 }}>Details</h2>
        <dl className="details">
          <div><dt>EUT</dt><dd>{request.eutName}</dd></div>
          <div><dt>Priority</dt><dd>{request.priority}</dd></div>
          <div><dt>Voltage class</dt><dd>{request.voltageClasses.join(", ")}</dd></div>
          <div><dt>Interfaces</dt><dd>{request.interfaces.map((i) => INTERFACES[i] ?? i).join(", ") || "-"}</dd></div>
          <div><dt>Target report date</dt><dd>{request.targetReportDate ?? "-"}</dd></div>
          <div><dt>Submitted by</dt><dd>{request.createdByName}</dd></div>
          <div><dt>Created</dt><dd>{fmt(request.createdAt)}</dd></div>
          <div><dt>Last updated</dt><dd>{fmt(request.updatedAt)}</dd></div>
        </dl>
        <p className="label" style={{ marginTop: 16 }}>Description</p>
        <p>{request.eutDescription}</p>
        <p className="label" style={{ marginTop: 16 }}>Test standards</p>
        <ul>
          {request.standards.map((s) => <li key={s.id}>{s.code} <span className="muted">· {s.title}</span></li>)}
        </ul>
      </div>

      <QuotePanel request={request} canWork={canWork} />
      <AttachmentsPanel request={request} user={user} canWork={canWork} />
      <QueriesPanel request={request} user={user} canWork={canWork} />
      <BookingPanel request={request} canWork={canWork} />
      <LabNotesPanel request={request} canWork={canWork} isStaff={isStaff} />

      <div className="card">
        <h2>Status history</h2>
        <ol className="timeline">
          {history.map((h) => (
            <li key={h.id}>
              <strong>{STATUS_LABEL[h.toStatus]}</strong>
              {h.fromStatus && <span className="muted"> (from {STATUS_LABEL[h.fromStatus]})</span>}
              <div className="muted">{h.changedByName} · {fmt(h.changedAt)}</div>
              {h.remark && <div>{h.remark}</div>}
            </li>
          ))}
        </ol>
      </div>
    </>
  );
}