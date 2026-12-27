import { createContext, useCallback, useContext, useEffect, useMemo, useState } from "react";
import { api, setToken, setUnauthorizedHandler } from "../api/client.js";

const AuthContext = createContext(null);
const KEY = "auraxl.session";

function loadSession() {
  try {
    const session = JSON.parse(sessionStorage.getItem(KEY));
    if (session?.token) setToken(session.token);
    return session;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const [session, setSession] = useState(loadSession);

  const logout = useCallback(() => {
    setToken(null);
    sessionStorage.removeItem(KEY);
    setSession(null);
  }, []);

  const login = useCallback(async (email, password, portal) => {
    const res = await api.login(email, password, portal);
    const next = { token: res.accessToken, user: res.user };
    setToken(next.token);
    sessionStorage.setItem(KEY, JSON.stringify(next));
    setSession(next);
  }, []);

  useEffect(() => { setUnauthorizedHandler(logout); }, [logout]);

  const value = useMemo(() => ({ user: session?.user ?? null, login, logout }), [session, login, logout]);
  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  return useContext(AuthContext);
}