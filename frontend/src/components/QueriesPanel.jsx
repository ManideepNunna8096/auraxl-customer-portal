import { useCallback, useEffect, useState } from "react";
import { useSearchParams } from "react-router-dom";
import { api, errorText } from "../api/client.js";
import QueryThreadView from "./QueryThreadView.jsx";
import { QUERY_STATUS_LABEL, REFERENCEABLE_CATEGORIES, TERMINAL, fmt } from "../lib/status.js";

export default function QueriesPanel({ request, user, canWork }) {
  const [params] = useSearchParams();
  const [threads, setThreads] = useState([]);
  const [files, setFiles] = useState([]);
  const [openId, setOpenId] = useState(Number(params.get("thread")) || null);
  const [showNew, setShowNew] = useState(false);
  const [subject, setSubject] = useState("");
  const [body, setBody] = useState("");
  const [fileId, setFileId] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const canPost = !TERMINAL.includes(request.status) && (user.role === "CUSTOMER" || canWork);

  const load = useCallback(
    () => api.queries(request.id).then(setThreads).catch((e) => setError(errorText(e))),
    [request.id]
  );
  useEffect(() => { load(); }, [load, request.status]);

  useEffect(() => {
    api.attachments(request.id)
      .then((list) => setFiles(list.filter((f) => REFERENCEABLE_CATEGORIES.includes(f.category))))
      .catch(() => {});
  }, [request.id, request.status]);

  async function startThread(event) {
    event.preventDefault();
    setBusy(true);
    setError("");
    try {
      const created = await api.startQuery(request.id, {
        subject, body, attachmentId: fileId ? Number(fileId) : null,
      });
      setSubject("");
      setBody("");
      setFileId("");
      setShowNew(false);
      setOpenId(created.thread.id);
      await load();
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  return (
    <>
      <div className="card">
        <div className="page-head">
          <h2>Questions and answers</h2>
          {canPost && (
            <button className="btn btn--primary" onClick={() => setShowNew((s) => !s)}>
              {showNew ? "Cancel" : "+ Ask a question"}
            </button>
          )}
        </div>

        {error && <p className="alert" role="alert" style={{ marginTop: 10 }}>{error}</p>}

        {showNew && (
          <form onSubmit={startThread} style={{ marginTop: 14 }}>
            <div className="field">
              <label htmlFor="qs">Subject</label>
              <input id="qs" value={subject} onChange={(e) => setSubject(e.target.value)} />
            </div>
            <div className="field">
              <label htmlFor="qb">Your question</label>
              <textarea id="qb" rows={3} value={body} onChange={(e) => setBody(e.target.value)} />
            </div>
            {files.length > 0 && (
              <div className="field">
                <label htmlFor="qf">Refer to a file (optional)</label>
                <select id="qf" value={fileId} onChange={(e) => setFileId(e.target.value)}>
                  <option value="">No file</option>
                  {files.map((f) => <option key={f.id} value={f.id}>{f.fileName}</option>)}
                </select>
              </div>
            )}
            <button className="btn btn--primary" disabled={busy}>Send question</button>
          </form>
        )}

        {threads.length === 0 ? (
          <p className="muted" style={{ marginTop: 10 }}>No questions yet.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr><th>Subject</th><th>Status</th><th>Messages</th><th>Last activity</th><th /></tr>
              </thead>
              <tbody>
                {threads.map((t) => (
                  <tr key={t.id}>
                    <td><strong>{t.subject}</strong></td>
                    <td>
                      {QUERY_STATUS_LABEL[t.status]}{" "}
                      {t.escalated && <span className="tag tag--danger">Escalated</span>}{" "}
                      {t.overdue && <span className="tag tag--internal">Overdue</span>}
                    </td>
                    <td>{t.messageCount}</td>
                    <td>{fmt(t.lastActivityAt)}</td>
                    <td><button className="btn" onClick={() => setOpenId(t.id)}>Open</button></td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>

      {openId && (
        <QueryThreadView
          key={openId}
          request={request}
          threadId={openId}
          user={user}
          canPost={canPost}
          files={files}
          onClose={() => setOpenId(null)}
          onChanged={load}
        />
      )}
    </>
  );
}