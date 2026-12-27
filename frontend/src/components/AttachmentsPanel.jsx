import { useCallback, useEffect, useState } from "react";
import { api, errorText } from "../api/client.js";
import {
  ACCEPT, ATTACHMENT_CATEGORY_LABEL, CUSTOMER_UPLOAD_CATEGORIES,
  MAX_UPLOAD_BYTES, TERMINAL, fmt, formatSize,
} from "../lib/status.js";

export default function AttachmentsPanel({ request, user, canWork }) {
  const isCustomer = user.role === "CUSTOMER";
  const categories = isCustomer ? CUSTOMER_UPLOAD_CATEGORIES : Object.keys(ATTACHMENT_CATEGORY_LABEL);

  const [files, setFiles] = useState([]);
  const [category, setCategory] = useState(categories[0]);
  const [file, setFile] = useState(null);
  const [inputKey, setInputKey] = useState(0);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(
    () => api.attachments(request.id).then(setFiles).catch((e) => setError(errorText(e))),
    [request.id]
  );
  useEffect(() => { load(); }, [load, request.status]);

  const open = !TERMINAL.includes(request.status);
  const canUpload = open && (isCustomer || canWork);

  async function run(action) {
    setBusy(true);
    setError("");
    try {
      await action();
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  function upload(event) {
    event.preventDefault();
    if (!file) { setError("Choose a file first"); return; }
    if (file.size > MAX_UPLOAD_BYTES) { setError("The file is larger than 10 MB"); return; }
    run(async () => {
      await api.uploadAttachment(request.id, category, file);
      setFile(null);
      setInputKey((k) => k + 1);
      await load();
    });
  }

  return (
    <div className="card">
      <h2>Files</h2>
      {error && <p className="alert" role="alert" style={{ marginTop: 10 }}>{error}</p>}

      {files.length === 0 ? (
        <p className="muted" style={{ marginTop: 10 }}>No files yet.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead>
              <tr><th>File</th><th>Category</th><th>Size</th><th>Uploaded by</th><th>Uploaded</th><th /></tr>
            </thead>
            <tbody>
              {files.map((a) => (
                <tr key={a.id}>
                  <td><strong>{a.fileName}</strong></td>
                  <td>{ATTACHMENT_CATEGORY_LABEL[a.category]}</td>
                  <td>{formatSize(a.sizeBytes)}</td>
                  <td>{a.uploadedByName}</td>
                  <td>{fmt(a.createdAt)}</td>
                  <td>
                    <div className="actions">
                      <button className="btn" disabled={busy}
                        onClick={() => run(() => api.downloadAttachment(request.id, a))}>Download</button>
                      {open && (user.role === "ADMIN" || a.uploadedById === user.id) && (
                        <button className="btn btn--danger" disabled={busy}
                          onClick={() => run(async () => { await api.removeAttachment(request.id, a.id); await load(); })}>
                          Remove
                        </button>
                      )}
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {canUpload && (
        <form onSubmit={upload} style={{ marginTop: 14 }}>
          <div className="row">
            <div className="field">
              <label htmlFor="cat">Category</label>
              <select id="cat" value={category} onChange={(e) => setCategory(e.target.value)}>
                {categories.map((c) => <option key={c} value={c}>{ATTACHMENT_CATEGORY_LABEL[c]}</option>)}
              </select>
            </div>
            <div className="field">
              <label htmlFor="file">File (PDF, PNG, JPG, DOCX, XLSX, CSV, TXT, up to 10 MB)</label>
              <input id="file" key={inputKey} type="file" accept={ACCEPT}
                onChange={(e) => setFile(e.target.files[0] ?? null)} />
            </div>
          </div>
          <button className="btn btn--primary" disabled={busy}>{busy ? "Working…" : "Upload"}</button>
        </form>
      )}
    </div>
  );
}