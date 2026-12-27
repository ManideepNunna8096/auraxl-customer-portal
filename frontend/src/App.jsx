import { Navigate, Route, Routes } from "react-router-dom";
import ProtectedRoute from "./auth/ProtectedRoute.jsx";
import Layout from "./components/Layout.jsx";
import LoginPage from "./pages/LoginPage.jsx";
import RegisterPage from "./pages/RegisterPage.jsx";
import ForgotPasswordPage from "./pages/ForgotPasswordPage.jsx";
import ResetPasswordPage from "./pages/ResetPasswordPage.jsx";
import NotificationsPage from "./pages/NotificationsPage.jsx";
import ChangePasswordPage from "./pages/ChangePasswordPage.jsx";
import RequestListPage from "./pages/RequestListPage.jsx";
import NewRequestPage from "./pages/NewRequestPage.jsx";
import EditRequestPage from "./pages/EditRequestPage.jsx";
import RequestDetailPage from "./pages/RequestDetailPage.jsx";
import SchedulePage from "./pages/SchedulePage.jsx";
import QueryInboxPage from "./pages/QueryInboxPage.jsx";
import UsersPage from "./pages/UsersPage.jsx";

export default function App() {
  return (
    <Routes>
      <Route path="/login" element={<LoginPage />} />
      <Route path="/register" element={<RegisterPage />} />
      <Route path="/forgot-password" element={<ForgotPasswordPage />} />
      <Route path="/reset-password" element={<ResetPasswordPage />} />
      <Route element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route path="/requests" element={<RequestListPage />} />
        <Route path="/requests/new"
          element={<ProtectedRoute roles={["CUSTOMER"]}><NewRequestPage /></ProtectedRoute>} />
        <Route path="/requests/:id" element={<RequestDetailPage />} />
        <Route path="/requests/:id/edit"
          element={<ProtectedRoute roles={["CUSTOMER"]}><EditRequestPage /></ProtectedRoute>} />
        <Route path="/schedule"
          element={<ProtectedRoute roles={["ENGINEER", "ADMIN"]}><SchedulePage /></ProtectedRoute>} />
        <Route path="/queries"
          element={<ProtectedRoute roles={["ENGINEER", "ADMIN"]}><QueryInboxPage /></ProtectedRoute>} />
        <Route path="/users"
          element={<ProtectedRoute roles={["ADMIN"]}><UsersPage /></ProtectedRoute>} />
        <Route path="/notifications" element={<NotificationsPage />} />
        <Route path="/change-password" element={<ChangePasswordPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/requests" replace />} />
    </Routes>
  );
}