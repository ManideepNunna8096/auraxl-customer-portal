import { useCallback, useEffect, useState } from "react";
import { api, errorText } from "../api/client.js";
import { BOOKABLE, LAB_AREA_LABEL, TERMINAL } from "../lib/status.js";

export default function BookingPanel({ request, canWork }) {
  const [bookings, setBookings] = useState([]);
  const [form, setForm] = useState({ labArea: "RADIATED_CHAMBER", startDate: "", endDate: "" });
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  const load = useCallback(
    () => api.bookings(request.id).then(setBookings).catch((e) => setError(errorText(e))),
    [request.id]
  );
  useEffect(() => { load(); }, [load, request.status]);

  const canAdd = canWork && BOOKABLE.includes(request.status);
  const canCancel = canWork && !TERMINAL.includes(request.status);
  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  async function run(action) {
    setBusy(true);
    setError("");
    try {
      await action();
      await load();
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  const add = (event) => {
    event.preventDefault();
    run(() => api.createBooking(request.id, form));
  };

  return (
    <div className="card">
      <h2>Lab schedule</h2>
      {error && <p className="alert" role="alert" style={{ marginTop: 10 }}>{error}</p>}

      {bookings.length === 0 ? (
        <p className="muted" style={{ marginTop: 10 }}>No lab slots booked yet.</p>
      ) : (
        <div className="table-wrap">
          <table>
            <thead><tr><th>Lab area</th><th>From</th><th>To</th><th>Engineer</th><th>Status</th><th /></tr></thead>
            <tbody>
              {bookings.map((b) => (
                <tr key={b.id}>
                  <td>{LAB_AREA_LABEL[b.labArea]}</td>
                  <td>{b.startDate}</td>
                  <td>{b.endDate}</td>
                  <td>{b.engineerName}</td>
                  <td>{b.cancelled ? "Cancelled" : "Booked"}</td>
                  <td>
                    {canCancel && !b.cancelled && (
                      <button className="btn btn--danger" disabled={busy}
                        onClick={() => run(() => api.cancelBooking(request.id, b.id))}>Cancel</button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {canAdd && (
        <form onSubmit={add} style={{ marginTop: 14 }}>
          <div className="row">
            <div className="field">
              <label htmlFor="la">Lab area</label>
              <select id="la" value={form.labArea} onChange={set("labArea")}>
                {Object.entries(LAB_AREA_LABEL).map(([k, v]) => <option key={k} value={k}>{v}</option>)}
              </select>
            </div>
            <div className="field">
              <label htmlFor="bs">Start date</label>
              <input id="bs" type="date" value={form.startDate} onChange={set("startDate")} />
            </div>
            <div className="field">
              <label htmlFor="be">End date</label>
              <input id="be" type="date" value={form.endDate} onChange={set("endDate")} />
            </div>
          </div>
          <button className="btn btn--primary" disabled={busy}>Book lab slot</button>
        </form>
      )}
    </div>
  );
}