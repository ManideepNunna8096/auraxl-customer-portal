import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { api, errorText } from "../api/client.js";

export default function NotificationsPage() {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);

  async function load() {
    setError("");
    try {
      const data = await api.notifications();
      setItems(data);
    } catch (e) {
      setError(errorText(e));
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    load();
  }, []);

  async function handleMarkRead(id) {
    try {
      await api.markNotificationRead(id);
      setItems((prev) => prev.map((n) => (n.id === id ? { ...n, read: true } : n)));
    } catch (e) {
      setError(errorText(e));
    }
  }

  async function handleMarkAllRead() {
    setBusy(true);
    try {
      await api.markAllNotificationsRead();
      setItems((prev) => prev.map((n) => ({ ...n, read: true })));
    } catch (e) {
      setError(errorText(e));
    } finally {
      setBusy(false);
    }
  }

  const unreadCount = items.filter((n) => !n.read).length;

  return (
    <div>
      <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: 16 }}>
        <div>
          <h1>Notifications</h1>
          <p className="muted" style={{ marginTop: 4 }}>
            {unreadCount > 0 ? `${unreadCount} unread` : "You're all caught up."}
          </p>
        </div>
        {unreadCount > 0 && (
          <button className="btn" onClick={handleMarkAllRead} disabled={busy}>
            {busy ? "Updating…" : "Mark all read"}
          </button>
        )}
      </div>

      {error && <p className="alert" role="alert">{error}</p>}
      {loading && <p className="muted">Loading notifications…</p>}

      {!loading && items.length === 0 && (
        <div className="card">
          <p className="muted">No notifications yet.</p>
        </div>
      )}

      <div style={{ display: "flex", flexDirection: "column", gap: 10 }}>
        {items.map((n) => (
          <div
            key={n.id}
            className="card"
            style={{
              borderLeft: n.read ? undefined : "4px solid var(--brand, #2563eb)",
              opacity: n.read ? 0.8 : 1,
            }}
          >
            <div style={{ display: "flex", justifyContent: "space-between", alignItems: "flex-start", gap: 12 }}>
              <div>
                <strong>{n.title}</strong>
                <p style={{ margin: "4px 0" }}>{n.message}</p>
                <span className="muted" style={{ fontSize: 12 }}>
                  {new Date(n.createdAt).toLocaleString()}
                </span>
              </div>
              <div style={{ display: "flex", gap: 8, flexShrink: 0 }}>
                {n.link && (
                  <Link className="btn" to={n.link} onClick={() => !n.read && handleMarkRead(n.id)}>
                    Open
                  </Link>
                )}
                {!n.read && (
                  <button className="btn" onClick={() => handleMarkRead(n.id)}>
                    Mark read
                  </button>
                )}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}