import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api } from "../api/client.js";
import { useAuth } from "../auth/AuthContext.jsx";
import StatusBadge from "../components/StatusBadge.jsx";
import { CATEGORY_LABEL, STATUSES, STATUS_LABEL, PRIORITIES, fmt } from "../lib/status.js";

const PAGE_SIZE = 10;

export default function RequestListPage() {
  const { user } = useAuth();
  const isStaff = user.role !== "CUSTOMER";

  const [filters, setFilters] = useState({ status: "", priority: "", category: "", engineerId: "", q: "" });
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [engineers, setEngineers] = useState([]);
  const [error, setError] = useState("");

  useEffect(() => {
    if (isStaff) api.engineers().then(setEngineers).catch(() => {});
  }, [isStaff]);

  useEffect(() => {
    let cancelled = false;
    api.listRequests({ ...filters, page, size: PAGE_SIZE })
      .then((res) => { if (!cancelled) { setData(res); setError(""); } })
      .catch((e) => { if (!cancelled) setError(e.message); });
    return () => { cancelled = true; };
  }, [filters, page]);

  function change(key, value) {
    setFilters((f) => ({ ...f, [key]: value }));
    setPage(0);
  }

  function submitSearch(event) {
    event.preventDefault();
    change("q", search.trim());
  }

  return (
    <>
      <div className="page-head">
        <div>
          <h1>{isStaff ? "Request Queue" : "My Requests"}</h1>
          <p className="muted">{isStaff ? "All customers" : user.organizationName}</p>
        </div>
        {!isStaff && <Link className="btn btn--primary" to="/requests/new">+ New Request</Link>}
      </div>

      <form className="row" onSubmit={submitSearch} style={{ alignItems: "flex-end" }}>
        <div className="field" style={{ marginBottom: 0, flex: 2 }}>
          <label htmlFor="q">Search</label>
          <input id="q" value={search} placeholder="Request no., title or EUT" onChange={(e) => setSearch(e.target.value)} />
        </div>
        <div className="field" style={{ marginBottom: 0 }}>
          <label htmlFor="status">Status</label>
          <select id="status" value={filters.status} onChange={(e) => change("status", e.target.value)}>
            <option value="">All statuses</option>
            {STATUSES.map((s) => <option key={s} value={s}>{STATUS_LABEL[s]}</option>)}
          </select>
        </div>
        <div className="field" style={{ marginBottom: 0 }}>
          <label htmlFor="category">Category</label>
          <select id="category" value={filters.category} onChange={(e) => change("category", e.target.value)}>
            <option value="">All categories</option>
            {Object.entries(CATEGORY_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
          </select>
        </div>
        <div className="field" style={{ marginBottom: 0 }}>
          <label htmlFor="priority">Priority</label>
          <select id="priority" value={filters.priority} onChange={(e) => change("priority", e.target.value)}>
            <option value="">Any priority</option>
            {PRIORITIES.map((p) => <option key={p} value={p}>{p}</option>)}
          </select>
        </div>
        {isStaff && (
          <div className="field" style={{ marginBottom: 0 }}>
            <label htmlFor="engineer">Engineer</label>
            <select id="engineer" value={filters.engineerId} onChange={(e) => change("engineerId", e.target.value)}>
              <option value="">Any engineer</option>
              {engineers.map((e) => <option key={e.id} value={e.id}>{e.fullName}</option>)}
            </select>
          </div>
        )}
        <button className="btn" style={{ flex: "0 0 auto" }}>Search</button>
      </form>

      {error && <p className="alert" role="alert">{error}</p>}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr>
              <th>Request</th><th>Title</th><th>EUT</th>
              {isStaff && <th>Customer</th>}
              {isStaff && <th>Engineer</th>}
              <th>Priority</th><th>Status</th><th>Updated</th>
            </tr>
          </thead>
          <tbody>
            {data?.items.map((r) => (
              <tr key={r.id}>
                <td><Link to={`/requests/${r.id}`}><strong>{r.requestNo}</strong></Link></td>
                <td>{r.title}</td>
                <td>{r.eutName}</td>
                {isStaff && <td>{r.organizationName}</td>}
                {isStaff && <td>{r.engineerName ?? "-"}</td>}
                <td>{r.priority}</td>
                <td><StatusBadge status={r.status} /></td>
                <td>{fmt(r.updatedAt)}</td>
              </tr>
            ))}
            {data && data.items.length === 0 && (
              <tr><td colSpan={isStaff ? 8 : 6} className="muted">No requests match these filters.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {data && (
        <div className="pager">
          <button className="btn" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span className="muted">
            Page {data.page + 1} of {Math.max(data.totalPages, 1)} · {data.totalElements} requests
          </span>
          <button className="btn" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      )}
    </>
  );
}