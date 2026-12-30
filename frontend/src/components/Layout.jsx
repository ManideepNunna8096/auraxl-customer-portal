import { useEffect, useState } from "react";
import { NavLink, Outlet, useLocation } from "react-router-dom";
import { api } from "../api/client.js";
import { useAuth } from "../auth/AuthContext.jsx";
import logo from "../assets/auraxl-logo.jpg";

const navClass = ({ isActive }) => "nav" + (isActive ? " nav--active" : "");

export default function Layout() {
  const { user, logout } = useAuth();
  const location = useLocation();
  const isCustomer = user.role === "CUSTOMER";
  const isAdmin = user.role === "ADMIN";

  const [openQueries, setOpenQueries] = useState(0);
  const [pendingUsers, setPendingUsers] = useState(0);
  const [unreadNotifications, setUnreadNotifications] = useState(0);
  const [menuOpen, setMenuOpen] = useState(false);

  const totalAlerts = unreadNotifications + openQueries + pendingUsers;

  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname]);

  useEffect(() => {
    let cancelled = false;

    function loadBadges() {
      api.unreadNotificationCount()
        .then((res) => { if (!cancelled) setUnreadNotifications(res.count ?? 0); })
        .catch(() => {});

      if (!isCustomer) {
        api.queryInbox({ status: "OPEN", page: 0, size: 1 })
          .then((res) => { if (!cancelled) setOpenQueries(res.totalElements ?? 0); })
          .catch(() => {});
      }

      if (isAdmin) {
        api.adminUsers()
          .then((list) => {
            if (!cancelled) {
              setPendingUsers(list.filter((u) => u.approvalStatus === "PENDING").length);
            }
          })
          .catch(() => {});
      }
    }

    loadBadges();
    const timer = setInterval(loadBadges, 30000);
    return () => {
      cancelled = true;
      clearInterval(timer);
    };
  }, [isCustomer, isAdmin, location.pathname]);

  return (
    <div className="shell">
      <header className="mobile-bar">
        <button
          type="button"
          className="mobile-bar__menu"
          onClick={() => setMenuOpen(true)}
          aria-label="Open navigation menu"
        >
          <span className="mobile-bar__icon">☰</span>
          {totalAlerts > 0 && <span className="nav-badge">{totalAlerts}</span>}
        </button>
        <img className="mobile-bar__logo" src={logo} alt="AuraXL, Radiating Excellence" />
      </header>

      {menuOpen && (
        <div
          className="sidebar-backdrop"
          onClick={() => setMenuOpen(false)}
          aria-hidden="true"
        />
      )}

      <aside className={"sidebar" + (menuOpen ? " sidebar--open" : "")}>
        <div className="sidebar__head">
          <img className="logo" src={logo} alt="AuraXL, Radiating Excellence" />
          <button
            type="button"
            className="sidebar__close"
            onClick={() => setMenuOpen(false)}
            aria-label="Close navigation menu"
          >
            ✕
          </button>
        </div>

        <nav>
          <NavLink end to="/requests" className={navClass}>
            <span>{isCustomer ? "My Requests" : "Request Queue"}</span>
          </NavLink>
          {isCustomer && (
            <NavLink to="/requests/new" className={navClass}>
              <span>New Request</span>
            </NavLink>
          )}
          {!isCustomer && (
            <NavLink to="/schedule" className={navClass}>
              <span>Schedule</span>
            </NavLink>
          )}
          {!isCustomer && (
            <NavLink to="/queries" className={navClass}>
              <span>Queries</span>
              {openQueries > 0 && <span className="nav-badge">{openQueries}</span>}
            </NavLink>
          )}
          {isAdmin && (
            <NavLink to="/users" className={navClass}>
              <span>Users</span>
              {pendingUsers > 0 && <span className="nav-badge">{pendingUsers}</span>}
            </NavLink>
          )}
          <NavLink to="/notifications" className={navClass}>
            <span>Notifications</span>
            {unreadNotifications > 0 && <span className="nav-badge">{unreadNotifications}</span>}
          </NavLink>
          <NavLink to="/change-password" className={navClass}>
            <span>Change Password</span>
          </NavLink>
        </nav>

        <div className="sidebar__user">
          <strong>{user.fullName}</strong>
          <span>{user.role} · {user.organizationName}</span>
          <button className="btn btn--ghost" onClick={logout}>Sign out</button>
        </div>
      </aside>

      <main className="content">
        <Outlet />
      </main>
    </div>
  );
}