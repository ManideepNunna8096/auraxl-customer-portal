import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, errorText } from "../api/client.js";
import { QUERY_STATUS_LABEL, fmt } from "../lib/status.js";

const TABS = [
  { key: "open", label: "Awaiting reply", params: { status: "OPEN" } },
  { key: "escalated", label: "Escalated", params: { escalated: true } },
  { key: "all", label: "All", params: {} },
];

export default function QueryInboxPage() {
  const [tab, setTab] = useState("open");
  const [page, setPage] = useState(0);
  const [data, setData] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;
    const params = TABS.find((t) => t.key === tab).params;
    api.queryInbox({ ...params, page, size: 10 })
      .then((res) => { if (!cancelled) { setData(res); setError(""); } })
      .catch((e) => { if (!cancelled) setError(errorText(e)); });
    return () => { cancelled = true; };
  }, [tab, page]);

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Customer Queries</h1>
          <p className="muted">Oldest waiting first</p>
        </div>
      </div>

      <div>
        {TABS.map((t) => (
          <button key={t.key} className={"chip" + (tab === t.key ? " chip--on" : "")}
            aria-pressed={tab === t.key} onClick={() => { setTab(t.key); setPage(0); }}>
            {t.label}
          </button>
        ))}
      </div>

      {error && <p className="alert" role="alert">{error}</p>}

      <div className="card table-wrap">
        <table>
          <thead>
            <tr><th>Request</th><th>Subject</th><th>Raised by</th><th>Status</th><th>Waiting since</th><th /></tr>
          </thead>
          <tbody>
            {data?.items.map((t) => (
              <tr key={t.id}>
                <td><strong>{t.requestNo}</strong></td>
                <td>{t.subject}</td>
                <td>{t.createdByName}</td>
                <td>
                  {QUERY_STATUS_LABEL[t.status]}{" "}
                  {t.escalated && <span className="tag tag--danger">Escalated</span>}{" "}
                  {t.overdue && <span className="tag tag--internal">Overdue</span>}
                </td>
                <td>{fmt(t.lastActivityAt)}</td>
                <td><Link className="btn" to={`/requests/${t.requestId}?thread=${t.id}`}>Open</Link></td>
              </tr>
            ))}
            {data && data.items.length === 0 && (
              <tr><td colSpan={6} className="muted">Nothing here.</td></tr>
            )}
          </tbody>
        </table>
      </div>

      {data && (
        <div className="pager">
          <button className="btn" disabled={page === 0} onClick={() => setPage(page - 1)}>Previous</button>
          <span className="muted">Page {data.page + 1} of {Math.max(data.totalPages, 1)} · {data.totalElements} threads</span>
          <button className="btn" disabled={page + 1 >= data.totalPages} onClick={() => setPage(page + 1)}>Next</button>
        </div>
      )}
    </>
  );
}