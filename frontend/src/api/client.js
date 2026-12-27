const BASE = import.meta.env.VITE_API_URL ?? "http://localhost:8080";

let token = null;
let onUnauthorized = () => {};

export function setToken(value) { token = value; }
export function setUnauthorizedHandler(fn) { onUnauthorized = fn; }

export class ApiError extends Error {
  constructor(status, problem) {
    super(problem?.detail || problem?.title || `Request failed (${status})`);
    this.status = status;
    this.errors = problem?.errors ?? null;
  }
}

async function request(path, { method = "GET", body, params } = {}) {
  const url = new URL(BASE + path);
  if (params) {
    Object.entries(params).forEach(([key, value]) => {
      if (value !== undefined && value !== null && value !== "") url.searchParams.set(key, value);
    });
  }

  const isForm = body instanceof FormData;
  const headers = {};
  if (body && !isForm) headers["Content-Type"] = "application/json";
  if (token) headers.Authorization = `Bearer ${token}`;

  const res = await fetch(url, {
    method,
    headers,
    body: body ? (isForm ? body : JSON.stringify(body)) : undefined,
  });

  if (res.status === 401 && token) onUnauthorized();
  if (!res.ok) {
    let problem = null;
    try { problem = await res.json(); } catch { /* empty body */ }
    throw new ApiError(res.status, problem);
  }
  return res.json();
}

export const errorText = (e) =>
  e.errors ? Object.entries(e.errors).map(([k, v]) => `${k}: ${v}`).join("; ") : e.message;

/** Downloads with the Authorization header, then saves the blob (a plain link cannot send the token). */
export async function downloadFile(path, fileName) {
  const res = await fetch(BASE + path, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });
  if (res.status === 401 && token) onUnauthorized();
  if (!res.ok) {
    let problem = null;
    try { problem = await res.json(); } catch { /* empty body */ }
    throw new ApiError(res.status, problem);
  }
  const url = URL.createObjectURL(await res.blob());
  const link = document.createElement("a");
  link.href = url;
  link.download = fileName;
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

export const api = {
  login: (email, password, portal) =>
    request("/api/v1/auth/login", { method: "POST", body: { email, password, portal } }),
  register: (body) => request("/api/v1/auth/register", { method: "POST", body }),
  forgotPassword: (email) =>
    request("/api/v1/auth/forgot-password", { method: "POST", body: { email } }),
  resetPassword: (token, newPassword) =>
    request("/api/v1/auth/reset-password", { method: "POST", body: { token, newPassword } }),
  changePassword: (currentPassword, newPassword) =>
    request("/api/v1/auth/change-password", { method: "POST", body: { currentPassword, newPassword } }),
  standards: () => request("/api/v1/standards"),
  engineers: () => request("/api/v1/engineers"),
  listRequests: (params) => request("/api/v1/requests", { params }),
  getRequest: (id) => request(`/api/v1/requests/${id}`),
  createRequest: (body) => request("/api/v1/requests", { method: "POST", body }),
  updateRequest: (id, body) => request(`/api/v1/requests/${id}`, { method: "PUT", body }),
  transitions: (id) => request(`/api/v1/requests/${id}/transitions`),
  transition: (id, targetStatus, remark) =>
    request(`/api/v1/requests/${id}/transitions`, { method: "POST", body: { targetStatus, remark } }),
  history: (id) => request(`/api/v1/requests/${id}/history`),
  assign: (id, engineerId) =>
    request(`/api/v1/requests/${id}/assignee`, { method: "PUT", body: { engineerId } }),
  quotes: (id) => request(`/api/v1/requests/${id}/quotes`),
  issueQuote: (id, body) => request(`/api/v1/requests/${id}/quotes`, { method: "POST", body }),
  bookings: (id) => request(`/api/v1/requests/${id}/bookings`),
  createBooking: (id, body) => request(`/api/v1/requests/${id}/bookings`, { method: "POST", body }),
  cancelBooking: (id, bookingId) =>
    request(`/api/v1/requests/${id}/bookings/${bookingId}/cancel`, { method: "POST" }),
  schedule: (from, to) => request("/api/v1/bookings", { params: { from, to } }),
  labNotes: (id) => request(`/api/v1/requests/${id}/lab-notes`),
  addLabNote: (id, body) => request(`/api/v1/requests/${id}/lab-notes`, { method: "POST", body }),
  attachments: (id) => request(`/api/v1/requests/${id}/attachments`),
  uploadAttachment: (id, category, file) => {
    const form = new FormData();
    form.append("category", category);
    form.append("file", file);
    return request(`/api/v1/requests/${id}/attachments`, { method: "POST", body: form });
  },
  removeAttachment: (id, attachmentId) =>
    request(`/api/v1/requests/${id}/attachments/${attachmentId}/remove`, { method: "POST" }),
  downloadAttachment: (id, attachment) =>
    downloadFile(`/api/v1/requests/${id}/attachments/${attachment.id}/download`, attachment.fileName),
  queries: (id) => request(`/api/v1/requests/${id}/queries`),
  startQuery: (id, body) => request(`/api/v1/requests/${id}/queries`, { method: "POST", body }),
  queryThread: (id, threadId) => request(`/api/v1/requests/${id}/queries/${threadId}`),
  postQueryMessage: (id, threadId, body) =>
    request(`/api/v1/requests/${id}/queries/${threadId}/messages`, { method: "POST", body }),
  resolveQuery: (id, threadId) =>
    request(`/api/v1/requests/${id}/queries/${threadId}/resolve`, { method: "POST" }),
  escalateQuery: (id, threadId) =>
    request(`/api/v1/requests/${id}/queries/${threadId}/escalate`, { method: "POST" }),
  queryInbox: (params) => request("/api/v1/queries/inbox", { params }),
  adminUsers: () => request("/api/v1/admin/users"),
  createStaffUser: (body) => request("/api/v1/admin/users/staff", { method: "POST", body }),
  approveUser: (id) => request(`/api/v1/admin/users/${id}/approve`, { method: "POST" }),
  rejectUser: (id) => request(`/api/v1/admin/users/${id}/reject`, { method: "POST" }),
  enableUser: (id) => request(`/api/v1/admin/users/${id}/enable`, { method: "POST" }),
  disableUser: (id) => request(`/api/v1/admin/users/${id}/disable`, { method: "POST" }),
  notifications: () => request("/api/v1/notifications"),
  unreadNotificationCount: () => request("/api/v1/notifications/unread-count"),
  markNotificationRead: (id) =>
    request(`/api/v1/notifications/${id}/read`, { method: "POST" }),
  markAllNotificationsRead: () =>
    request("/api/v1/notifications/read-all", { method: "POST" }),
};