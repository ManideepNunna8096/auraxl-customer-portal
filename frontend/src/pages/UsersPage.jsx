import { useCallback, useEffect, useState } from "react";
import { api, errorText } from "../api/client.js";
import { useAuth } from "../auth/AuthContext.jsx";
import { ROLE_LABEL } from "../lib/status.js";

const TABS = [
  { key: "ALL", label: "All users" },
  { key: "PENDING", label: "Pending approval" },
  { key: "APPROVED", label: "Approved" },
  { key: "REJECTED", label: "Rejected" },
];

const EMPTY_FORM = { role: "ENGINEER", fullName: "", email: "", password: "" };

export default function UsersPage() {
  const { user: currentUser } = useAuth();
  const [users, setUsers] = useState([]);
  const [tab, setTab] = useState("PENDING");
  const [showCreate, setShowCreate] = useState(false);
  const [form, setForm] = useState(EMPTY_FORM);
  const [error, setError] = useState("");
  const [notice, setNotice] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(
    () => api.adminUsers().then(setUsers).catch((e) => setError(errorText(e))),
    []
  );

  useEffect(() => {
    load();
  }, [load]);

  async function run(action, successMessage) {
    setBusy(true);
    setError("");
    setNotice("");
    try {
      await action();
      await load();
      if (successMessage) setNotice(successMessage);
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  function handleCreate(event) {
    event.preventDefault();
    run(async () => {
      await api.createStaffUser(form);
      setForm(EMPTY_FORM);
      setShowCreate(false);
    }, "Staff account created and approved.");
  }

  const pendingCount = users.filter((u) => u.approvalStatus === "PENDING").length;
  const filtered = users.filter((u) => tab === "ALL" || u.approvalStatus === tab);

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Users &amp; Approvals</h1>
          <p className="muted">
            Approve or reject registrations, manage account access, and create Engineer or Admin accounts.
          </p>
        </div>
        <button className="btn btn--primary" onClick={() => setShowCreate((s) => !s)}>
          {showCreate ? "Cancel" : "+ New Staff Account"}
        </button>
      </div>

      {error && <p className="alert" role="alert">{error}</p>}
      {notice && <p className="notice" role="status">{notice}</p>}

      {showCreate && (
        <form className="card" onSubmit={handleCreate}>
          <h2 style={{ marginBottom: 12 }}>Create Engineer or Admin account</h2>
          <div className="row">
            <div className="field">
              <label htmlFor="su-role">Role</label>
              <select id="su-role" value={form.role}
                onChange={(e) => setForm((f) => ({ ...f, role: e.target.value }))}>
                <option value="ENGINEER">Engineer</option>
                <option value="ADMIN">Admin</option>
              </select>
            </div>
            <div className="field">
              <label htmlFor="su-name">Full name</label>
              <input id="su-name" value={form.fullName}
                onChange={(e) => setForm((f) => ({ ...f, fullName: e.target.value }))} required />
            </div>
          </div>
          <div className="row">
            <div className="field">
              <label htmlFor="su-email">Email</label>
              <input id="su-email" type="email" value={form.email}
                onChange={(e) => setForm((f) => ({ ...f, email: e.target.value }))} required />
            </div>
            <div className="field">
              <label htmlFor="su-pass">Password (8+ chars, letter &amp; digit)</label>
              <input id="su-pass" type="password" value={form.password}
                onChange={(e) => setForm((f) => ({ ...f, password: e.target.value }))} required />
            </div>
          </div>
          <button className="btn btn--primary" disabled={busy}>
            {busy ? "Creating…" : "Create account"}
          </button>
        </form>
      )}

      <div>
        {TABS.map((t) => (
          <button key={t.key} className={"chip" + (tab === t.key ? " chip--on" : "")}
            aria-pressed={tab === t.key} onClick={() => setTab(t.key)}>
            {t.label}
            {t.key === "PENDING" && pendingCount > 0 ? ` (${pendingCount})` : ""}
          </button>
        ))}
      </div>

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Name</th>
              <th>Email</th>
              <th>Role</th>
              <th>Company</th>
              <th>Approval</th>
              <th>Access</th>
              <th />
            </tr>
          </thead>
          <tbody>
            {filtered.map((u) => {
              const isSelf = u.id === currentUser.id;
              return (
                <tr key={u.id}>
                  <td><strong>{u.fullName}</strong>{isSelf && <span className="muted"> (you)</span>}</td>
                  <td>{u.email}</td>
                  <td>{ROLE_LABEL[u.role] ?? u.role}</td>
                  <td>{u.organizationName}</td>
                  <td>
                    <span className={
                      "tag" +
                      (u.approvalStatus === "PENDING" ? " tag--internal" : "") +
                      (u.approvalStatus === "REJECTED" ? " tag--danger" : "")
                    }>
                      {u.approvalStatus}
                    </span>
                  </td>
                  <td>{u.enabled ? "Enabled" : "Disabled"}</td>
                  <td>
                    <div className="actions">
                      {u.approvalStatus === "PENDING" && (
                        <>
                          <button className="btn btn--primary" disabled={busy}
                            onClick={() => run(() => api.approveUser(u.id), `Approved ${u.fullName}.`)}>
                            Approve
                          </button>
                          <button className="btn btn--danger" disabled={busy}
                            onClick={() => run(() => api.rejectUser(u.id), `Rejected ${u.fullName}.`)}>
                            Reject
                          </button>
                        </>
                      )}
                      {u.approvalStatus === "REJECTED" && (
                        <button className="btn" disabled={busy}
                          onClick={() => run(() => api.approveUser(u.id), `Approved ${u.fullName}.`)}>
                          Approve
                        </button>
                      )}
                      {!isSelf && u.approvalStatus === "APPROVED" && (
                        u.enabled ? (
                          <button className="btn btn--danger" disabled={busy}
                            onClick={() => run(() => api.disableUser(u.id), `Disabled ${u.fullName}.`)}>
                            Disable
                          </button>
                        ) : (
                          <button className="btn" disabled={busy}
                            onClick={() => run(() => api.enableUser(u.id), `Enabled ${u.fullName}.`)}>
                            Enable
                          </button>
                        )
                      )}
                    </div>
                  </td>
                </tr>
              );
            })}
            {filtered.length === 0 && (
              <tr><td colSpan={7} className="muted">No users in this view.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}