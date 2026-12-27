import { useCallback, useEffect, useState } from "react";
import { api, errorText } from "../api/client.js";
import { LAB_EMAIL, LAB_PHONE } from "../config.js";
import { QUERY_STATUS_LABEL, ROLE_LABEL, fmt } from "../lib/status.js";

function HelpBlock({ request, thread }) {
  if (!LAB_EMAIL && !LAB_PHONE) return null;

  const subject = `[${request.requestNo}] ${thread.subject}`;
  const body =
    `Hello AuraXL team,\n\nRegarding request ${request.requestNo} (${request.title}), ` +
    `query "${thread.subject}":\n\n`;
  const mailto = `mailto:${LAB_EMAIL}?subject=${encodeURIComponent(subject)}&body=${encodeURIComponent(body)}`;
  const tel = `tel:${LAB_PHONE.replace(/[^+\d]/g, "")}`;

  return (
    <div className="help-block">
      <strong>Still need help?</strong>
      <p className="muted">If this thread does not solve your issue, contact the lab directly.</p>
      <div className="actions">
        {LAB_EMAIL && <a className="btn" href={mailto}>Email the lab</a>}
        {LAB_PHONE && <a className="btn" href={tel}>Call {LAB_PHONE}</a>}
      </div>
    </div>
  );
}

export default function QueryThreadView({ request, threadId, user, canPost, files, onClose, onChanged }) {
  const [detail, setDetail] = useState(null);
  const [body, setBody] = useState("");
  const [fileId, setFileId] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(
    () => api.queryThread(request.id, threadId).then(setDetail).catch((e) => setError(errorText(e))),
    [request.id, threadId]
  );

  useEffect(() => {
    load();
    const timer = setInterval(load, 30000);
    return () => clearInterval(timer);
  }, [load]);

  async function run(action) {
    setBusy(true);
    setError("");
    try {
      const result = await action();
      if (result) setDetail(result);
      onChanged();
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  function send(event) {
    event.preventDefault();
    run(async () => {
      const result = await api.postQueryMessage(request.id, threadId, {
        body,
        attachmentId: fileId ? Number(fileId) : null,
      });
      setBody("");
      setFileId("");
      return result;
    });
  }

  if (!detail) return <div className="card">{error ? <p className="alert" role="alert">{error}</p> : "Loading…"}</div>;

  const { thread, messages } = detail;
  const isCustomer = user.role === "CUSTOMER";
  const resolved = thread.status === "RESOLVED";

  return (
    <div className="card">
      <div className="page-head">
        <div>
          <h2>{thread.subject}</h2>
          <p className="muted">
            {QUERY_STATUS_LABEL[thread.status]} · started by {thread.createdByName} · {fmt(thread.createdAt)}
          </p>
        </div>
        <div className="actions">
          {thread.escalated && <span className="tag tag--danger">Escalated</span>}
          {thread.overdue && <span className="tag tag--internal">Overdue</span>}
          <button className="btn" onClick={() => { onClose(); }}>Close</button>
        </div>
      </div>

      {error && <p className="alert" role="alert">{error}</p>}

      <div className="thread">
        {messages.map((m) => (
          <div key={m.id} className={"bubble" + (m.authorId === user.id ? " bubble--mine" : "")}>
            <div className="bubble__meta">
              <strong>{m.authorName}</strong> ({ROLE_LABEL[m.authorRole]}) · {fmt(m.createdAt)}
            </div>
            <p>{m.body}</p>
            {m.attachmentId && (
              <button className="btn" style={{ marginTop: 8 }} disabled={busy}
                onClick={() => run(() => api.downloadAttachment(request.id, { id: m.attachmentId, fileName: m.attachmentName }))}>
                File: {m.attachmentName}
              </button>
            )}
          </div>
        ))}
      </div>

      {canPost && (
        <form onSubmit={send}>
          <div className="field">
            <label htmlFor="reply">{resolved ? "Reply (this reopens the thread)" : "Reply"}</label>
            <textarea id="reply" rows={3} value={body} onChange={(e) => setBody(e.target.value)} />
          </div>
          {files.length > 0 && (
            <div className="field">
              <label htmlFor="ref">Refer to a file (optional)</label>
              <select id="ref" value={fileId} onChange={(e) => setFileId(e.target.value)}>
                <option value="">No file</option>
                {files.map((f) => <option key={f.id} value={f.id}>{f.fileName}</option>)}
              </select>
            </div>
          )}
          <div className="actions">
            <button className="btn btn--primary" disabled={busy || !body.trim()}>Send reply</button>
            {!resolved && (
              <button type="button" className="btn" disabled={busy}
                onClick={() => run(() => api.resolveQuery(request.id, threadId))}>Mark resolved</button>
            )}
            {isCustomer && thread.status === "OPEN" && !thread.escalated && (
              <button type="button" className="btn btn--danger" disabled={busy}
                onClick={() => run(() => api.escalateQuery(request.id, threadId))}>Escalate to admin</button>
            )}
          </div>
        </form>
      )}

      {isCustomer && <HelpBlock request={request} thread={thread} />}
    </div>
  );
}