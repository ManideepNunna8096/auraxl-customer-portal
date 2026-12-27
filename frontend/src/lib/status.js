export const STATUS_LABEL = {
  SUBMITTED: "Submitted",
  UNDER_REVIEW: "Under review",
  NEEDS_INFO: "Needs info",
  QUOTED: "Quoted",
  APPROVED: "Approved",
  SCHEDULED: "Scheduled",
  IN_TESTING: "In testing",
  DEBUGGING: "Debugging",
  REPORTING: "Reporting",
  REPORT_DELIVERED: "Report delivered",
  CLOSED: "Closed",
  REJECTED: "Rejected",
  CANCELLED: "Cancelled",
};

export const STATUSES = Object.keys(STATUS_LABEL);

export const MAIN_STEPS = [
  "SUBMITTED", "UNDER_REVIEW", "QUOTED", "APPROVED", "SCHEDULED",
  "IN_TESTING", "REPORTING", "REPORT_DELIVERED", "CLOSED",
];

const SIDE_TO_STEP = { NEEDS_INFO: "UNDER_REVIEW", DEBUGGING: "IN_TESTING" };

/** Position on the main path; -1 for REJECTED / CANCELLED. */
export function stepIndexOf(status) {
  return MAIN_STEPS.indexOf(SIDE_TO_STEP[status] ?? status);
}

export const ACTION_LABEL = {
  UNDER_REVIEW: "Resume review",
  NEEDS_INFO: "Request more info",
  QUOTED: "Mark as quoted",
  APPROVED: "Approve quote",
  SCHEDULED: "Mark as scheduled",
  IN_TESTING: "Start testing",
  DEBUGGING: "Move to debugging",
  REPORTING: "Move to reporting",
  REPORT_DELIVERED: "Report delivered",
  CLOSED: "Close request",
  REJECTED: "Reject request",
  CANCELLED: "Cancel request",
};

export const REMARK_REQUIRED = ["NEEDS_INFO", "REJECTED"];
export const EDITABLE = ["SUBMITTED", "NEEDS_INFO"];

export const CATEGORY_LABEL = {
  CONDUCTED_EMISSIONS: "Conducted emissions",
  RADIATED_EMISSIONS: "Radiated emissions",
  RADIATED_IMMUNITY: "Radiated immunity",
  CONDUCTED_IMMUNITY: "Conducted immunity",
  TRANSIENTS: "Electrical transients",
  ESD_MAGNETIC: "ESD and magnetic",
  REGULATORY: "Regulatory and OEM",
};

export const VOLTAGE_CLASSES = ["LV", "HV", "EV"];
export const INTERFACES = {
  CAN: "CAN", CAN_FD: "CAN FD", LIN: "LIN",
  ETHERNET: "Ethernet", ADAS_SENSOR: "ADAS sensor", OTHER: "Other",
};
export const PRIORITIES = ["NORMAL", "HIGH", "URGENT"];

export const fmt = (iso) => (iso ? new Date(iso).toLocaleString() : "-");
export const LAB_AREA_LABEL = {
  CONDUCTED_BENCH: "Conducted emissions bench",
  RADIATED_CHAMBER: "Radiated emissions chamber",
  IMMUNITY_CHAMBER: "Radiated immunity chamber",
  TRANSIENT_BENCH: "BCI and transient bench",
  ESD_BENCH: "ESD and magnetic bench",
};

export const NOTE_TYPE_LABEL = { SETUP: "Setup", TEST: "Test run", DEBUG: "Debug", NOTE: "Note" };

export const BOOKABLE = ["APPROVED", "SCHEDULED", "IN_TESTING", "DEBUGGING"];
export const TERMINAL = ["CLOSED", "REJECTED", "CANCELLED"];

export const ATTACHMENT_CATEGORY_LABEL = {
  SPEC_SHEET: "Spec sheet",
  DRAWING: "Drawing",
  TEST_PLAN: "Test plan",
  REPORT: "Test report",
  RAW_DATA: "Raw data (internal)",
  OTHER: "Other",
};

export const CUSTOMER_UPLOAD_CATEGORIES = ["SPEC_SHEET", "DRAWING", "TEST_PLAN", "OTHER"];

export const MAX_UPLOAD_BYTES = 10 * 1024 * 1024;

export const ACCEPT = ".pdf,.png,.jpg,.jpeg,.docx,.xlsx,.csv,.txt";

export function formatSize(bytes) {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
}

export const QUERY_STATUS_LABEL = {
  OPEN: "Waiting for AuraXL",
  ANSWERED: "Waiting for customer",
  RESOLVED: "Resolved",
};
export const ROLE_LABEL = { CUSTOMER: "Customer", ENGINEER: "Engineer", ADMIN: "Admin" };
export const REFERENCEABLE_CATEGORIES = ["SPEC_SHEET", "DRAWING", "TEST_PLAN", "OTHER"];