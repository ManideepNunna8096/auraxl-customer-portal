import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, errorText } from "../api/client.js";
import { LAB_AREA_LABEL } from "../lib/status.js";

const iso = (d) => d.toLocaleDateString("en-CA");

export default function SchedulePage() {
  const [from, setFrom] = useState(iso(new Date()));
  const [to, setTo] = useState(iso(new Date(Date.now() + 30 * 86400000)));
  const [rows, setRows] = useState(null);
  const [error, setError] = useState("");

  useEffect(() => {
    let cancelled = false;
    api.schedule(from, to)
      .then((r) => { if (!cancelled) { setRows(r); setError(""); } })
      .catch((e) => { if (!cancelled) setError(errorText(e)); });
    return () => { cancelled = true; };
  }, [from, to]);

  return (
    <>
      <div className="page-head">
        <div>
          <h1>Lab Schedule</h1>
          <p className="muted">Active bookings in the selected period</p>
        </div>
      </div>

      <div className="row" style={{ maxWidth: 480 }}>
        <div className="field" style={{ marginBottom: 0 }}>
          <label htmlFor="from">From</label>
          <input id="from" type="date" value={from} onChange={(e) => setFrom(e.target.value)} />
        </div>
        <div className="field" style={{ marginBottom: 0 }}>
          <label htmlFor="to">To</label>
          <input id="to" type="date" value={to} onChange={(e) => setTo(e.target.value)} />
        </div>
      </div>

      {error && <p className="alert" role="alert">{error}</p>}

      <div className="card table-wrap">
        <table>
          <thead><tr><th>From</th><th>To</th><th>Lab area</th><th>Request</th><th>Engineer</th></tr></thead>
          <tbody>
            {rows?.map((b) => (
              <tr key={b.id}>
                <td>{b.startDate}</td>
                <td>{b.endDate}</td>
                <td>{LAB_AREA_LABEL[b.labArea]}</td>
                <td><Link to={`/requests/${b.requestId}`}><strong>{b.requestNo}</strong></Link></td>
                <td>{b.engineerName}</td>
              </tr>
            ))}
            {rows && rows.length === 0 && (
              <tr><td colSpan={5} className="muted">No bookings in this period.</td></tr>
            )}
          </tbody>
        </table>
      </div>
    </>
  );
}