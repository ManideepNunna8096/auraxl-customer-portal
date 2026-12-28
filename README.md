# AuraXL Customer Portal

A full-stack automotive **EMC (Electromagnetic Compatibility) Testing Management Portal** built for **Auraexcel Private Limited (AuraXL), Pune**. It streamlines the end-to-end testing lifecycle—from customer request intake and quoting to lab scheduling, secure file delivery, escalated Q&A threads, and automated email/in-app notifications.

> **Live Demo:** https://auraxl-customer-portal.vercel.app  
> **Note:** Hosted on Render's free tier — please allow **~50–90 seconds** for the backend to wake up on the first request.  
> **Data Notice:** This live demo runs on **synthetic `.test` demo accounts** and sample product data only. No real client specs or confidential data are stored here.

---

## ✨ Key Features

- **Role-Based Auth & Multi-Portal Login (JWT + RBAC)**
  - Separate **Customer**, **Engineer**, and **Admin** sign-in tabs with strict company-scoped data isolation.
  - Self-registration with **Admin approval workflow**: new customer companies activate immediately; additional users for existing companies and new engineers require admin approval.
  - **Admin Users Console** (`/users`): filter by `ALL`, `PENDING`, `APPROVED`, `REJECTED`, approve/reject/disable users, and create staff accounts.
- **13-State EMC Testing Workflow Engine**
  - Enforced server-side via the decoupled **`TransitionGuard`** pattern (`SUBMITTED` → `UNDER_REVIEW` → `QUOTED` → `APPROVED` → `SCHEDULED` → `IN_TESTING` ↔ `DEBUGGING` → `REPORTING` → `REPORT_DELIVERED` → `CLOSED`, plus cancellation/hold paths).
  - Prevents invalid transitions (e.g., cannot quote without an active quote, cannot schedule without a lab booking, cannot deliver without a `REPORT` PDF).
  - **Optimistic locking** (`@Version`) on test requests prevents stale concurrent edits.
- **Quotes & Lab Scheduling**
  - Quote generation, approval, and validity enforcement before testing begins.
  - Overlap-safe lab slot booking across chambers/benches (`CONDUCTED_BENCH`, `RADIATED_CHAMBER`, `IMMUNITY_CHAMBER`, `TRANSIENT_BENCH`, `ESD_BENCH`) preventing double-booked equipment or engineers.
- **Secure File Handling & Lab Notes**
  - **Magic-byte + extension validation** (stops spoofed file types), SHA-256 checksums, and soft-delete support.
  - Strict visibility separation: customers see `REPORT` and customer-visible lab notes, while `RAW_DATA` and `INTERNAL` lab notes stay restricted to lab staff.
- **Request-Scoped Q&A & Escalation**
  - Customer-to-engineer query threads (`OPEN`, `ANSWERED`, `RESOLVED`) with optional file references, 24-hour overdue tracking, and an **Admin Escalation Inbox** with live sidebar badge counts.
- **Password Reset, Account Settings & Notifications (Phase 9C)**
  - **Forgot / Reset Password** using one-time tokens stored **SHA-256 hashed** with 30-minute expiry.
  - **Change Password** while logged in (`/account`) with BCrypt verification.
  - **In-App Notifications** (`/notifications`) + **SMTP Email Alerts** automatically triggered on status changes via `NotificationTransitionGuard`.
- **37 Brochure-Aligned Automotive EMC Standards (`V1`–`V12`)**
  - Full coverage across **LV, HV, EV, and ADAS** systems: `CISPR 25`, `ISO 11452-2` (up to **300 V/m** Radar Bands), `ISO 11452-4` (**BCI up to 2.1 GHz**), `ISO 7637-2/-3/-4` (incl. HV Pulse A & B), `ISO 10605`, `UN-ECE R10 Rev. 7`, `AIS 004 (Part 3)`, `LV 123 / 124 / 148`, `VW 80000 / 80300 / 80303`, `ISO 16750`, `ISO 21498`, `VDA 320`, and more.
  - Designed to complement AuraXL's live interactive EMC test data platform, **Aquair**.

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 4.2.0, Spring Security (OAuth2 Resource Server / JWT), Spring Data JPA, Spring Mail, Maven |
| **Frontend** | React, Vite, React Router, Pure CSS (Responsive split-screen auth & dashboard) |
| **Database** | PostgreSQL 18 (Neon Serverless) + **Flyway** (12 versioned migrations, `V1`–`V12`) |
| **Deployment** | Docker on **Render** (API), **Vercel** (Frontend), **Neon** (PostgreSQL) |

---

## 🔑 Demo Accounts

All demo accounts share the password: **`Password@123`**

| Role | Email | Portal Tab | Notes |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@auraxl.test` | Admin | Full access: users, approvals, assignment, escalations |
| **Engineer** | `kiran.menon@auraxl.test` | Engineer | Lab engineer (quotes, bookings, notes, uploads) |
| **Engineer** | `rohit.bansode@auraxl.test` | Engineer | Second engineer (demonstrates read-only unassigned view) |
| **Customer** | `priya@demomotors.test` | Customer | Demo Motors (company-isolated requests) |
| **Customer** | `arjun@apextier1.test` | Customer | Apex Tier-1 (isolated from Demo Motors) |

---

## 📂 Project Structure

```text
auraxl-customer-portal/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/auraxl/portal/
│       │   ├── auth/            # Login, register, JWT, forgot/reset/change password
│       │   ├── mail/            # Spring Mail SMTP service (dev-console & real SMTP modes)
│       │   ├── notification/    # In-app notifications & NotificationTransitionGuard
│       │   ├── request/         # TestRequest entity, 13-state workflow & TransitionGuards
│       │   ├── security/        # SecurityConfig, CurrentUser, RBAC rules
│       │   └── user/            # AppUser, Admin user management & approvals
│       └── resources/
│           ├── application.yml
│           └── db/migration/    # Flyway SQL migrations V1 through V12
└── frontend/
    ├── index.html
    ├── package.json
    └── src/
        ├── api/client.js        # Typed API client
        ├── auth/                # AuthContext & ProtectedRoute
        ├── components/          # Layout (sidebar, live badges)
        └── pages/               # Login, Register, Requests, Schedule, Queries, Users, Account, Notifications
Here is a complete, recruiter-ready README.md tailored to your exact codebase (auraxl-customer-portal — Phases 1–9C + V11 brochure standards + V12 password reset & notifications + Neon/Render/Vercel deployment).
You can copy and paste this directly into your root README.md file on GitHub.
# AuraXL Customer Portal

A full-stack automotive **EMC (Electromagnetic Compatibility) Testing Management Portal** built for **Auraexcel Private Limited (AuraXL), Pune**. It streamlines the end-to-end testing lifecycle—from customer request intake and quoting to lab scheduling, secure file delivery, escalated Q&A threads, and automated email/in-app notifications.

> **Live Demo:** https://auraxl-customer-portal.vercel.app  
> **Note:** Hosted on Render's free tier — please allow **~50–90 seconds** for the backend to wake up on the first request.  
> **Data Notice:** This live demo runs on **synthetic `.test` demo accounts** and sample product data only. No real client specs or confidential data are stored here.

---

## ✨ Key Features

- **Role-Based Auth & Multi-Portal Login (JWT + RBAC)**
  - Separate **Customer**, **Engineer**, and **Admin** sign-in tabs with strict company-scoped data isolation.
  - Self-registration with **Admin approval workflow**: new customer companies activate immediately; additional users for existing companies and new engineers require admin approval.
  - **Admin Users Console** (`/users`): filter by `ALL`, `PENDING`, `APPROVED`, `REJECTED`, approve/reject/disable users, and create staff accounts.
- **13-State EMC Testing Workflow Engine**
  - Enforced server-side via the decoupled **`TransitionGuard`** pattern (`SUBMITTED` → `UNDER_REVIEW` → `QUOTED` → `APPROVED` → `SCHEDULED` → `IN_TESTING` ↔ `DEBUGGING` → `REPORTING` → `REPORT_DELIVERED` → `CLOSED`, plus cancellation/hold paths).
  - Prevents invalid transitions (e.g., cannot quote without an active quote, cannot schedule without a lab booking, cannot deliver without a `REPORT` PDF).
  - **Optimistic locking** (`@Version`) on test requests prevents stale concurrent edits.
- **Quotes & Lab Scheduling**
  - Quote generation, approval, and validity enforcement before testing begins.
  - Overlap-safe lab slot booking across chambers/benches (`CONDUCTED_BENCH`, `RADIATED_CHAMBER`, `IMMUNITY_CHAMBER`, `TRANSIENT_BENCH`, `ESD_BENCH`) preventing double-booked equipment or engineers.
- **Secure File Handling & Lab Notes**
  - **Magic-byte + extension validation** (stops spoofed file types), SHA-256 checksums, and soft-delete support.
  - Strict visibility separation: customers see `REPORT` and customer-visible lab notes, while `RAW_DATA` and `INTERNAL` lab notes stay restricted to lab staff.
- **Request-Scoped Q&A & Escalation**
  - Customer-to-engineer query threads (`OPEN`, `ANSWERED`, `RESOLVED`) with optional file references, 24-hour overdue tracking, and an **Admin Escalation Inbox** with live sidebar badge counts.
- **Password Reset, Account Settings & Notifications (Phase 9C)**
  - **Forgot / Reset Password** using one-time tokens stored **SHA-256 hashed** with 30-minute expiry.
  - **Change Password** while logged in (`/account`) with BCrypt verification.
  - **In-App Notifications** (`/notifications`) + **SMTP Email Alerts** automatically triggered on status changes via `NotificationTransitionGuard`.
- **37 Brochure-Aligned Automotive EMC Standards (`V1`–`V12`)**
  - Full coverage across **LV, HV, EV, and ADAS** systems: `CISPR 25`, `ISO 11452-2` (up to **300 V/m** Radar Bands), `ISO 11452-4` (**BCI up to 2.1 GHz**), `ISO 7637-2/-3/-4` (incl. HV Pulse A & B), `ISO 10605`, `UN-ECE R10 Rev. 7`, `AIS 004 (Part 3)`, `LV 123 / 124 / 148`, `VW 80000 / 80300 / 80303`, `ISO 16750`, `ISO 21498`, `VDA 320`, and more.
  - Designed to complement AuraXL's live interactive EMC test data platform, **Aquair**.

---

## 🛠️ Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Backend** | Java 21, Spring Boot 4.2.0, Spring Security (OAuth2 Resource Server / JWT), Spring Data JPA, Spring Mail, Maven |
| **Frontend** | React, Vite, React Router, Pure CSS (Responsive split-screen auth & dashboard) |
| **Database** | PostgreSQL 18 (Neon Serverless) + **Flyway** (12 versioned migrations, `V1`–`V12`) |
| **Deployment** | Docker on **Render** (API), **Vercel** (Frontend), **Neon** (PostgreSQL) |

---

## 🔑 Demo Accounts

All demo accounts share the password: **`Password@123`**

| Role | Email | Portal Tab | Notes |
| :--- | :--- | :--- | :--- |
| **Admin** | `admin@auraxl.test` | Admin | Full access: users, approvals, assignment, escalations |
| **Engineer** | `kiran.menon@auraxl.test` | Engineer | Lab engineer (quotes, bookings, notes, uploads) |
| **Engineer** | `rohit.bansode@auraxl.test` | Engineer | Second engineer (demonstrates read-only unassigned view) |
| **Customer** | `priya@demomotors.test` | Customer | Demo Motors (company-isolated requests) |
| **Customer** | `arjun@apextier1.test` | Customer | Apex Tier-1 (isolated from Demo Motors) |

---

## 📂 Project Structure

```text
auraxl-customer-portal/
├── backend/
│   ├── Dockerfile
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/auraxl/portal/
│       │   ├── auth/            # Login, register, JWT, forgot/reset/change password
│       │   ├── mail/            # Spring Mail SMTP service (dev-console & real SMTP modes)
│       │   ├── notification/    # In-app notifications & NotificationTransitionGuard
│       │   ├── request/         # TestRequest entity, 13-state workflow & TransitionGuards
│       │   ├── security/        # SecurityConfig, CurrentUser, RBAC rules
│       │   └── user/            # AppUser, Admin user management & approvals
│       └── resources/
│           ├── application.yml
│           └── db/migration/    # Flyway SQL migrations V1 through V12
└── frontend/
    ├── index.html
    ├── package.json
    └── src/
        ├── api/client.js        # Typed API client
        ├── auth/                # AuthContext & ProtectedRoute
        ├── components/          # Layout (sidebar, live badges)
        └── pages/               # Login, Register, Requests, Schedule, Queries, Users, Account, Notifications

🚀 Local Setup
Prerequisites
 * Java 21, Maven, Node.js 18+, PostgreSQL 18
1. Database
Create a PostgreSQL database named auraxl_portal_db. Flyway automatically runs migrations V1–V12 on backend startup.
2. Backend (backend/)
Set environment variables (or use defaults in application.yml for local dev):
DB_USERNAME=postgres
DB_PASSWORD=postgres
JWT_SECRET=your-32-plus-char-secret
MAIL_ENABLED=false # true for real SMTP
FRONTEND_URL=http://localhost:5173

Run the backend:
cd backend
mvn spring-boot:run

API runs at http://localhost:8080.
3. Frontend (frontend/)
Create frontend/.env:
VITE_API_URL=http://localhost:8080
VITE_LAB_EMAIL=lab-support@example.com
VITE_LAB_PHONE=+91 00000 00000

Install and start:
cd frontend
npm install
npm run dev

App runs at http://localhost:5173.
👤 Author
Manideep Nunna — Software Developer Intern, Auraexcel Private Limited (AuraXL)
GitHub: @ManideepNunna8096

*(Just swap `VITE_LAB_EMAIL` / `VITE_LAB_PHONE` if you want real contact placeholders shown, and you're all set to commit and push!)*

