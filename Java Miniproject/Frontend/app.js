const API_URL = "http://localhost:8080/api";

// ── CREDENTIALS (persisted in localStorage) ──
const ADMIN_CRED = { password: "admin@123", role: "admin", displayName: "Administrator" };
const DEFAULT_EMP_PASSWORD = "pass@123";

function getCredentials() {
  const stored = localStorage.getItem("vy_credentials");
  const base = { "ADMIN": ADMIN_CRED };
  if (stored) {
    try {
      const parsed = JSON.parse(stored);
      return Object.assign({}, base, parsed);
    } catch(e) {}
  }
  return base;
}

function saveCredential(id, entry) {
  const stored = localStorage.getItem("vy_credentials");
  let creds = {};
  if (stored) { try { creds = JSON.parse(stored); } catch(e){} }
  creds[id] = entry;
  localStorage.setItem("vy_credentials", JSON.stringify(creds));
}

// ── ROOM DEFINITIONS ──
const rooms = [
  { roomNumber: "001",    roomId: "VY001",    capacity: 20, type: "conference", floor: "F0" },
  { roomNumber: "002",    roomId: "VY002",    capacity: 60, type: "classroom",  floor: "F0" },
  { roomNumber: "026",    roomId: "VY026",    capacity: 6,  type: "pdoffice",   floor: "F0", adminOnly: true },
  { roomNumber: "602",    roomId: "VY602",    capacity: 20, type: "conference", floor: "F6" },
  { roomNumber: "610",    roomId: "VY610",    capacity: 20, type: "conference", floor: "F6" },
  { roomNumber: "613",    roomId: "VY613",    capacity: 20, type: "conference", floor: "F6" },
  { roomNumber: "603-1",  roomId: "VY603-1",  capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-2",  roomId: "VY603-2",  capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-3",  roomId: "VY603-3",  capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-9",  roomId: "VY603-9",  capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-14", roomId: "VY603-14", capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-15", roomId: "VY603-15", capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-16", roomId: "VY603-16", capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-17", roomId: "VY603-17", capacity: 8,  type: "conference", floor: "F6" },
  { roomNumber: "603-18", roomId: "VY603-18", capacity: 8,  type: "conference", floor: "F6" }
];

// ── PD OFFICE STATUS ──
function getPDStatus() {
  return localStorage.getItem("vy_pd_status") || "available";
}
function setPDStatus(status) {
  localStorage.setItem("vy_pd_status", status);
  updatePDStatusUI();
}
function updatePDStatusUI() {
  const status = getPDStatus();
  const isOccupied = status === "occupied";

  const dot = document.getElementById("pd-indicator-dot");
  const txt = document.getElementById("pd-status-text");
  if (dot) dot.className = isOccupied ? "pd-dot-occupied" : "pd-dot-available";
  if (txt) txt.textContent = isOccupied ? "PD In Office" : "PD Available";

  const chip = document.getElementById("pd-status-chip");
  if (chip) {
    chip.className = isOccupied ? "pd-chip pd-chip-occupied" : "pd-chip pd-chip-available";
    chip.textContent = isOccupied ? "PD In Office" : "PD Available";
  }
}

// ── STATE ──
let bookings       = [];
let currentUser    = null;
let adminPollTimer = null;
let activeFloor    = 0;

let calYear  = new Date().getFullYear();
let calMonth = new Date().getMonth();
let selectedDate  = null;
let selectedStart = "10:00";

let modalRoomNum = null;

const TIME_SLOTS = ["08:00","09:00","10:00","11:00","12:00","13:00","14:00","15:00","16:00","17:00","18:00"];

// ════════════════════════════════════════
//  AUTH TABS
// ════════════════════════════════════════
function showAuthTab(tab) {
  document.getElementById("login-form-wrap").style.display   = tab === "login"    ? "block" : "none";
  document.getElementById("register-form-wrap").style.display = tab === "register" ? "block" : "none";
  document.getElementById("tab-login").classList.toggle("active",    tab === "login");
  document.getElementById("tab-register").classList.toggle("active", tab === "register");
}

// ════════════════════════════════════════
//  REGISTER
// ════════════════════════════════════════
function doRegister() {
  const id    = document.getElementById("reg-id").value.trim().toUpperCase();
  const name  = document.getElementById("reg-name").value.trim();
  const pass  = document.getElementById("reg-pass").value;
  const pass2 = document.getElementById("reg-pass2").value;
  const err   = document.getElementById("reg-error");
  const suc   = document.getElementById("reg-success");

  err.style.display = "none";
  suc.style.display = "none";

  if (!id.startsWith("EMD")) {
    err.textContent = "Employee ID must start with EMD (e.g. EMD123).";
    err.style.display = "block"; return;
  }
  if (id.length < 5) {
    err.textContent = "Employee ID too short. Example: EMD042";
    err.style.display = "block"; return;
  }
  if (!name) {
    err.textContent = "Please enter your full name.";
    err.style.display = "block"; return;
  }
  if (pass.length < 6) {
    err.textContent = "Password must be at least 6 characters.";
    err.style.display = "block"; return;
  }
  if (pass !== pass2) {
    err.textContent = "Passwords do not match.";
    err.style.display = "block"; return;
  }

  const creds = getCredentials();
  if (creds[id]) {
    err.textContent = `Employee ID ${id} is already registered.`;
    err.style.display = "block"; return;
  }

  saveCredential(id, { password: pass, role: "user", displayName: name });

  suc.textContent = `Account created for ${id}! You can now sign in.`;
  suc.style.display = "block";
  document.getElementById("reg-id").value    = "";
  document.getElementById("reg-name").value  = "";
  document.getElementById("reg-pass").value  = "";
  document.getElementById("reg-pass2").value = "";

  setTimeout(() => {
    showAuthTab("login");
    document.getElementById("login-id").value = id;
    suc.style.display = "none";
  }, 1500);
}

// ════════════════════════════════════════
//  LOGIN
// ════════════════════════════════════════
function doLogin() {
  const id   = document.getElementById("login-id").value.trim().toUpperCase();
  const pass = document.getElementById("login-pass").value;
  const err  = document.getElementById("login-error");

  const creds = getCredentials();
  const cred  = creds[id];

  if (!cred || cred.password !== pass) {
    err.textContent = "Invalid User ID or password.";
    err.classList.add("show");
    return;
  }
  err.classList.remove("show");
  currentUser = { id, role: cred.role, displayName: cred.displayName };
  startSession();
}

async function startSession() {
  document.getElementById("login-screen").style.display = "none";
  document.getElementById("main-app").style.display     = "block";

  const badge = document.getElementById("session-badge");
  const isAdmin = currentUser.role === "admin";
  badge.textContent = isAdmin ? "Admin" : "User";
  badge.className = `chip ${isAdmin ? "chip-badge-admin" : "chip-badge-user"}`;
  document.getElementById("session-name").textContent = currentUser.displayName;

  document.getElementById("admin-tabs").style.display        = isAdmin ? "flex"  : "none";
  document.getElementById("behalf-row").style.display        = isAdmin ? "flex"  : "none";
  document.getElementById("admin-filter-wrap").style.display = isAdmin ? "block" : "none";

  applyRoomVisibility();
  switchTab("main");

  await fetchBookings();
  initCalendar();
  buildTimeSlots();
  updatePDStatusUI();

  if (isAdmin) {
    renderAdminStats();
    startAdminPolling();
    populateBehalfDropdown();
  }
}

function applyRoomVisibility() {
  const adminRooms = document.querySelectorAll(".admin-only-room");
  adminRooms.forEach(g => {
    if (currentUser && currentUser.role === "admin") {
      g.classList.add("bookable");
      g.classList.remove("non-bookable-admin");
    } else {
      g.classList.remove("bookable");
      g.classList.add("non-bookable-admin");
    }
  });
}

function doLogout() {
  stopAdminPolling();
  currentUser = null;
  selectedDate = null; selectedStart = "10:00";
  document.getElementById("main-app").style.display    = "none";
  document.getElementById("login-screen").style.display = "flex";
  document.getElementById("login-id").value   = "";
  document.getElementById("login-pass").value = "";
}

function togglePass(fieldId) {
  const inp = document.getElementById(fieldId);
  inp.type = inp.type === "password" ? "text" : "password";
}

document.addEventListener("keydown", e => {
  if (e.key === "Enter" && document.getElementById("login-screen").style.display !== "none") {
    const loginWrap = document.getElementById("login-form-wrap");
    if (loginWrap.style.display !== "none") doLogin();
    else doRegister();
  }
  if (e.key === "Escape") closeModal();
});

// ════════════════════════════════════════
//  API
// ════════════════════════════════════════
function normalizeStatus(s) {
  if (!s) return "BOOKED";
  const u = s.toUpperCase();
  if (u === "CONFIRMED" || u === "BOOKED")   return "BOOKED";
  if (u === "CANCELLED" || u === "CANCELED") return "CANCELLED";
  return u;
}

async function fetchBookings() {
  try {
    const res = await fetch(`${API_URL}/history`);
    if (res.ok) {
      const data = await res.json();
      bookings = data.map(b => ({
        id: b.id, rollOrEmpNumber: b.user, floorId: "F0",
        roomNumber: b.room, date: b.date, startTime: b.startTime,
        endTime: b.endTime, title: b.title,
        status: normalizeStatus(b.status),
        bookedBy: b.user
      }));
    }
  } catch(e) { console.error("fetchBookings:", e); }
}

// ── FIXED: Returns { state, mine } instead of a plain string ──
// state: "available" | "booked" | "occupied" | "unknown"
// mine:  true if the booking belongs to the current user
async function getRoomAvailability(roomNumber) {
  if (!selectedDate || !selectedStart) return { state: "unknown", mine: false };

  // Check local bookings cache first — this is the source of truth for WHO booked
  const activeBooking = bookings.find(b =>
    b.roomNumber === roomNumber &&
    b.date === selectedDate &&
    b.status === "BOOKED" &&
    timeOverlaps(b.startTime, b.endTime, selectedStart)
  );

  if (activeBooking) {
    return {
      state: "booked",
      mine: activeBooking.rollOrEmpNumber === currentUser.id
    };
  }

  // Not in local cache — ask the API (handles backend-only occupancy states)
  try {
    const res = await fetch(
      `${API_URL}/rooms?date=${selectedDate}&time=${selectedStart}&userId=${currentUser.id}`
    );
    if (res.ok) {
      const data = await res.json();
      const r = data.find(r => r.roomNumber === roomNumber);
      if (r) {
        const u = (r.status || "").toUpperCase();
        if (u === "AVAILABLE" || u === "CANCELLED") return { state: "available", mine: false };
        if (u === "OCCUPIED")                       return { state: "occupied",  mine: false };
        // API says booked/confirmed but not in local cache → someone else's booking
        if (u === "BOOKED" || u === "CONFIRMED")    return { state: "booked",   mine: false };
      }
    }
  } catch(e) { console.error("getRoomAvailability:", e); }

  return { state: "available", mine: false };
}

// ════════════════════════════════════════
//  FLOOR SWITCHER
// ════════════════════════════════════════
function switchFloor(floorNum) {
  activeFloor = floorNum;
  document.getElementById("floor-map-0").style.display = floorNum === 0 ? "block" : "none";
  document.getElementById("floor-map-6").style.display = floorNum === 6 ? "block" : "none";
  document.getElementById("ftab-0").classList.toggle("active", floorNum === 0);
  document.getElementById("ftab-6").classList.toggle("active", floorNum === 6);
  refreshMap();
}

// ════════════════════════════════════════
//  CALENDAR
// ════════════════════════════════════════
function initCalendar() {
  const now = new Date();
  calYear  = now.getFullYear();
  calMonth = now.getMonth();
  renderCalendar();
}

function renderCalendar() {
  const label = document.getElementById("cal-month-label");
  const grid  = document.getElementById("cal-grid");
  const MONTHS = ["January","February","March","April","May","June",
                  "July","August","September","October","November","December"];
  const DAYS   = ["Su","Mo","Tu","We","Th","Fr","Sa"];

  label.textContent = `${MONTHS[calMonth]} ${calYear}`;
  grid.innerHTML = "";

  DAYS.forEach(d => {
    const el = document.createElement("div");
    el.className = "cal-day-name"; el.textContent = d;
    grid.appendChild(el);
  });

  const firstDay    = new Date(calYear, calMonth, 1).getDay();
  const daysInMonth = new Date(calYear, calMonth + 1, 0).getDate();
  const today = new Date();
  today.setHours(0,0,0,0);

  for (let i = 0; i < firstDay; i++) {
    const el = document.createElement("button");
    el.className = "cal-day cal-day-empty"; el.disabled = true;
    grid.appendChild(el);
  }

  for (let d = 1; d <= daysInMonth; d++) {
    const el = document.createElement("button");
    el.className = "cal-day";
    el.textContent = d;

    const dateStr = `${calYear}-${String(calMonth+1).padStart(2,"0")}-${String(d).padStart(2,"0")}`;
    const dayDate = new Date(calYear, calMonth, d);
    const isToday = dayDate.getTime() === today.getTime();
    const isPast  = dayDate < today;

    if (isPast) {
      el.classList.add("cal-day-past"); el.disabled = true;
    } else {
      if (isToday) el.classList.add("cal-day-today");
      if (dateStr === selectedDate) el.classList.add("cal-day-selected");
      el.onclick = () => selectDate(dateStr, el);
    }
    grid.appendChild(el);
  }
}

function selectDate(dateStr, el) {
  document.querySelectorAll(".cal-day-selected").forEach(d => d.classList.remove("cal-day-selected"));
  el.classList.add("cal-day-selected");
  selectedDate = dateStr;
  updateSummary();
  refreshMap();
}

function prevMonth() {
  calMonth--;
  if (calMonth < 0) { calMonth = 11; calYear--; }
  renderCalendar();
}

function nextMonth() {
  calMonth++;
  if (calMonth > 11) { calMonth = 0; calYear++; }
  renderCalendar();
}

// ════════════════════════════════════════
//  TIME SLOTS
// ════════════════════════════════════════
function buildTimeSlots() {
  const wrap = document.getElementById("time-slots");
  wrap.innerHTML = "";
  TIME_SLOTS.forEach(t => {
    const btn = document.createElement("button");
    btn.className = `time-slot${t === selectedStart ? " selected" : ""}`;
    btn.textContent = t;
    btn.onclick = () => selectTime(t, btn);
    wrap.appendChild(btn);
  });
}

function selectTime(t, btn) {
  document.querySelectorAll(".time-slot").forEach(b => b.classList.remove("selected"));
  btn.classList.add("selected");
  selectedStart = t;
  updateSummary();
  refreshMap();
}

function updateSummary() {
  const el = document.getElementById("date-time-summary");
  if (selectedDate && selectedStart) {
    const d = new Date(selectedDate + "T00:00:00");
    const opts = { weekday:"short", year:"numeric", month:"short", day:"numeric" };
    el.textContent = `${d.toLocaleDateString("en-IN", opts)}  ·  ${selectedStart}`;
    el.classList.add("ready");
  } else {
    el.textContent = "No date selected";
    el.classList.remove("ready");
  }
}

// ════════════════════════════════════════
//  MAP  — FIXED coloring logic
// ════════════════════════════════════════
async function refreshMap() {
  const sub = document.getElementById("map-sub");
  const floorRooms = rooms.filter(r => r.floor === `F${activeFloor}`);

  if (!selectedDate || !selectedStart) {
    sub.textContent = "Select a date first to see availability";
    floorRooms.forEach(r => {
      const g = document.querySelector(`.room-group[data-room="${r.roomId}"]`);
      if (g) g.className = `room-group bookable${r.adminOnly ? " admin-only-room" : ""}`;
    });
    applyRoomVisibility();
    updatePDStatusUI();
    return;
  }

  sub.textContent = "Loading availability…";

  for (const room of floorRooms) {
    const g = document.querySelector(`.room-group[data-room="${room.roomId}"]`);
    if (!g) continue;
    g.classList.remove("state-available","state-booked-me","state-occupied","state-pd-occupied");

    if (room.roomNumber === "026") {
      // PD office: check physical occupancy first
      const pdOccupied = getPDStatus() === "occupied";
      if (pdOccupied) {
        g.classList.add("state-pd-occupied");
      } else {
        const { state, mine } = await getRoomAvailability(room.roomNumber);
        if (state === "available")           g.classList.add("state-available");
        else if (state === "booked" && mine) g.classList.add("state-booked-me");   // yellow — your booking
        else if (state === "booked")         g.classList.add("state-occupied");    // red — booked by someone else
        else if (state === "occupied")       g.classList.add("state-occupied");    // red
      }
    } else {
      const { state, mine } = await getRoomAvailability(room.roomNumber);
      if (state === "available")           g.classList.add("state-available");     // green
      else if (state === "booked" && mine) g.classList.add("state-booked-me");    // yellow — only for you
      else if (state === "booked")         g.classList.add("state-occupied");     // red — booked by someone else
      else if (state === "occupied")       g.classList.add("state-occupied");     // red
    }

    g.classList.add("bookable");
  }

  applyRoomVisibility();
  updatePDStatusUI();
  sub.textContent = "Click any room to book it";
  renderHistory();
}

// ════════════════════════════════════════
//  MAP ROOM CLICK → MODAL
// ════════════════════════════════════════
document.addEventListener("click", function(e) {
  const g = e.target.closest(".room-group.bookable");
  if (!g) return;
  if (!currentUser) return;
  if (!selectedDate || !selectedStart) {
    alert("Please select a date and time first.");
    return;
  }
  if (g.classList.contains("admin-only-room") || g.classList.contains("non-bookable-admin")) {
    if (!currentUser || currentUser.role !== "admin") return;
  }
  openModal(g.dataset.room, g.dataset.roomNum, g.dataset.type, parseInt(g.dataset.cap));
});

async function openModal(roomId, roomNum, type, cap) {
  modalRoomNum = roomNum;
  const g = document.querySelector(`.room-group[data-room="${roomId}"]`);
  const isOccupied   = g.classList.contains("state-occupied");
  const isPDOccupied = g.classList.contains("state-pd-occupied");
  const isBookedMe   = g.classList.contains("state-booked-me");

  document.getElementById("modal-room-id").textContent = roomId;

  const typeBadge = document.getElementById("modal-room-type-badge");
  const typeLabels = { conference: "Conference Room", classroom: "Classroom", pdoffice: "PD Office", lab: "Lab", management: "Management" };
  typeBadge.textContent = typeLabels[type] || type;
  typeBadge.className = `modal-room-badge badge-${type}`;

  document.getElementById("modal-meta").innerHTML = `
    <span class="modal-meta-item">
      <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>
      Capacity: ${cap}
    </span>
    <span class="modal-meta-item">
      <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="4" width="18" height="18" rx="2" ry="2"/><line x1="16" y1="2" x2="16" y2="6"/><line x1="8" y1="2" x2="8" y2="6"/><line x1="3" y1="10" x2="21" y2="10"/></svg>
      ${formatDateDisplay(selectedDate)}
    </span>
    <span class="modal-meta-item">
      <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><polyline points="12 6 12 12 16 14"/></svg>
      From: ${selectedStart}
    </span>
  `;

  const occEl  = document.getElementById("modal-occupied-info");
  const formEl = document.getElementById("modal-form");

  // Find active booking for this room at the selected time
  const activeBooking = bookings.find(b =>
    b.roomNumber === roomNum &&
    b.date === selectedDate &&
    b.status === "BOOKED" &&
    timeOverlaps(b.startTime, b.endTime, selectedStart)
  );

  const isMyBooking = activeBooking && activeBooking.rollOrEmpNumber === currentUser.id;

  if (isPDOccupied) {
    document.getElementById("modal-occupied-text").innerHTML =
      "PD is currently in the office. This room is not available for booking.";
    occEl.style.display  = "flex";
    formEl.style.display = "none";

  } else if (isOccupied || isBookedMe) {
    let infoHTML = "";
    if (activeBooking) {
      if (isMyBooking) {
        infoHTML = `<strong>Your booking:</strong> "${activeBooking.title}"<br>
          <span style="margin-top:4px;display:inline-block;">⏱ ${activeBooking.startTime} – ${activeBooking.endTime}</span>`;
      } else {
        infoHTML = `<strong>Booked by ${activeBooking.rollOrEmpNumber}</strong><br>
          <span style="margin-top:4px;display:inline-block;">📋 "${activeBooking.title}" &nbsp;·&nbsp; ⏱ ${activeBooking.startTime} – ${activeBooking.endTime}</span>`;
      }
    } else {
      infoHTML = "This room is occupied at the selected time.";
    }
    document.getElementById("modal-occupied-text").innerHTML = infoHTML;
    occEl.style.display = "flex";

    const canCancel = activeBooking && (isMyBooking || currentUser.role === "admin");
    const cancelSection = document.getElementById("modal-cancel-section");
    if (cancelSection) {
      if (canCancel) {
        cancelSection.style.display = "block";
        cancelSection.innerHTML = `
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            <button class="btn-cancel-booking" onclick="openCancelModal('${activeBooking.id}')">
              Cancel this booking
            </button>
            <button class="btn-reschedule-booking" onclick="openRescheduleModal('${activeBooking.id}')">
              Reschedule
            </button>
          </div>`;
      } else {
        cancelSection.style.display = "none";
        cancelSection.innerHTML = "";
      }
    }

    // Admin can still rebook on top; regular employee cannot
    formEl.style.display = currentUser.role === "admin" ? "block" : "none";

  } else {
    occEl.style.display  = "none";
    formEl.style.display = "block";
    const cancelSection = document.getElementById("modal-cancel-section");
    if (cancelSection) { cancelSection.style.display = "none"; cancelSection.innerHTML = ""; }
  }

  document.getElementById("modal-title").value       = "";
  document.getElementById("modal-msg").style.display = "none";
  document.getElementById("dur-slider").value        = 4;
  updateDuration();

  renderRoomBookings(roomNum);

  document.getElementById("modal-overlay").classList.add("open");
  setTimeout(() => document.getElementById("modal-title").focus(), 120);
}

function closeModal(e) {
  if (e && e.target !== document.getElementById("modal-overlay")) return;
  document.getElementById("modal-overlay").classList.remove("open");
  modalRoomNum = null;
}

function timeOverlaps(start, end, check) {
  if (!start || !end) return false;
  return check >= start && check < end;
}

function formatDateDisplay(dateStr) {
  if (!dateStr) return "";
  const d = new Date(dateStr + "T00:00:00");
  return d.toLocaleDateString("en-IN", { weekday:"short", day:"numeric", month:"short", year:"numeric" });
}

// ════════════════════════════════════════
//  DURATION SLIDER
// ════════════════════════════════════════
function updateDuration() {
  const slider   = document.getElementById("dur-slider");
  const steps    = parseInt(slider.value);
  const totalMin = steps * 15;
  const hrs      = Math.floor(totalMin / 60);
  const min      = totalMin % 60;

  const label = hrs > 0 && min > 0 ? `${hrs} hr ${min} min`
              : hrs > 0             ? `${hrs} hr${hrs > 1 ? "s" : ""}`
              :                       `${min} min`;

  document.getElementById("dur-display").textContent = label;

  const pct = ((steps - 1) / 31) * 100;
  slider.style.setProperty("--pct", pct + "%");

  const fill = document.querySelector(".dur-fill") || createTimelineFill();
  fill.style.width = pct + "%";

  if (selectedStart) {
    const endTime = addMinutes(selectedStart, totalMin);
    document.getElementById("modal-time-summary").textContent =
      `${selectedStart}  →  ${endTime}  (${label})`;
    document.querySelector(".dur-end-label").textContent = endTime;
  }
}

function createTimelineFill() {
  const tl = document.getElementById("dur-timeline");
  tl.innerHTML = `<div class="dur-fill"></div><div class="dur-end-label"></div>`;
  return tl.querySelector(".dur-fill");
}

function addMinutes(timeStr, mins) {
  const [h, m] = timeStr.split(":").map(Number);
  const total  = h * 60 + m + mins;
  return `${String(Math.floor(total / 60) % 24).padStart(2,"0")}:${String(total % 60).padStart(2,"0")}`;
}

// ════════════════════════════════════════
//  SUBMIT BOOKING
// ════════════════════════════════════════
async function submitBooking() {
  const title    = document.getElementById("modal-title").value.trim();
  const steps    = parseInt(document.getElementById("dur-slider").value);
  const totalMin = steps * 15;
  const endTime  = addMinutes(selectedStart, totalMin);

  if (!title) {
    showModalMsg("Please select a meeting type.", "error"); return;
  }

  const isAdmin    = currentUser.role === "admin";
  const behalfVal  = document.getElementById("behalf-user").value.trim();
  const targetUser = isAdmin && behalfVal ? behalfVal.toUpperCase() : currentUser.id;

  const payload = {
    userId: targetUser,
    roomNumber: modalRoomNum,
    date: selectedDate,
    startTime: selectedStart,
    endTime,
    title
  };

  document.getElementById("modal-book-btn").textContent = "Booking…";
  document.getElementById("modal-book-btn").disabled    = true;

  try {
    const res = await fetch(`${API_URL}/bookings`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    const data = await res.json();

    if (res.ok) {
      const forText = isAdmin && behalfVal ? ` for ${targetUser}` : "";
      showModalMsg(`Booked successfully${forText}! ${selectedStart}–${endTime}`, "success");
      await fetchBookings();
      await refreshMap();
      renderHistory();
      if (isAdmin) { renderAdminStats(); renderAdminTable(); }
      setTimeout(() => {
        document.getElementById("modal-overlay").classList.remove("open");
        modalRoomNum = null;
      }, 1600);
    } else {
      showModalMsg(`Error: ${data.error || "Could not complete booking."}`, "error");
    }
  } catch(e) {
    showModalMsg(`Network error: ${e.message}`, "error");
  } finally {
    document.getElementById("modal-book-btn").textContent = "Confirm booking";
    document.getElementById("modal-book-btn").disabled    = false;
  }
}

function showModalMsg(text, type) {
  const el = document.getElementById("modal-msg");
  el.textContent  = text;
  el.className    = `modal-msg ${type}`;
  el.style.display = "block";
}

// ════════════════════════════════════════
//  HISTORY TABLE
// ════════════════════════════════════════
function roomLabel(roomNumber) {
  const r = rooms.find(r => r.roomNumber === roomNumber);
  return r ? r.roomId : `VY${roomNumber}`;
}

function renderHistory() {
  const tbody   = document.getElementById("history-body");
  const statusF = document.getElementById("status-filter").value;
  const adminF  = currentUser && currentUser.role === "admin"
                  ? (document.getElementById("admin-filter").value || "").trim().toUpperCase()
                  : null;
  tbody.innerHTML = "";

  const filtered = [...bookings].reverse().filter(b => {
    if (statusF !== "ALL" && b.status !== statusF) return false;
    if (currentUser.role !== "admin" && b.rollOrEmpNumber !== currentUser.id) return false;
    if (adminF && !b.rollOrEmpNumber.toUpperCase().includes(adminF)) return false;
    return true;
  });

  if (filtered.length === 0) {
    tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;color:var(--subtle);padding:20px;">No bookings found.</td></tr>`;
    return;
  }

  filtered.forEach(b => {
    const bClass   = b.status === "BOOKED" ? "badge-booked" : b.status === "CANCELLED" ? "badge-cancelled" : "badge-other";
    const isAdmin  = currentUser.role === "admin";
    const canCancel = b.status === "BOOKED" && (isAdmin || b.rollOrEmpNumber === currentUser.id);
    const actionCell = canCancel
      ? `<div class="action-btns">
           <button class="cancel-btn" onclick="openCancelModal('${b.id}')">Cancel</button>
           <button class="reschedule-btn" onclick="openRescheduleModal('${b.id}')">Reschedule</button>
         </div>`
      : `<span class="no-action">—</span>`;
    const behalfTag = isAdmin && b.bookedBy && b.bookedBy !== b.rollOrEmpNumber
      ? `<span class="behalf-tag">via ${b.bookedBy}</span>` : "";
    const timeStr = b.endTime ? `${b.startTime} – ${b.endTime}` : b.startTime;

    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${b.rollOrEmpNumber}${behalfTag}</td>
      <td>${roomLabel(b.roomNumber)}</td>
      <td>${b.date}</td>
      <td style="font-family:var(--mono);font-size:12px;">${timeStr}</td>
      <td>${b.title}</td>
      <td><span class="badge ${bClass}">${b.status}</span></td>
      <td>${actionCell}</td>`;
    tbody.appendChild(row);
  });
}

// ════════════════════════════════════════
//  CANCEL MODAL
// ════════════════════════════════════════
let pendingCancelId = null;

function openCancelModal(id) {
  const booking = bookings.find(b => b.id === id);
  if (!booking) return;
  if (currentUser.role !== "admin" && booking.rollOrEmpNumber !== currentUser.id) {
    alert("You can only cancel your own bookings."); return;
  }
  pendingCancelId = id;
  const d = new Date(booking.date + "T00:00:00");
  const dateLabel = d.toLocaleDateString("en-IN", { weekday:"long", day:"numeric", month:"long", year:"numeric" });
  document.getElementById("cancel-confirm-detail").innerHTML =
    `<strong>${roomLabel(booking.roomNumber)}</strong><br>
     ${dateLabel}<br>
     <span style="font-family:var(--mono);font-size:13px;">${booking.startTime} – ${booking.endTime}</span><br>
     <em>"${booking.title}"</em>`;
  document.getElementById("cancel-msg").style.display = "none";
  document.getElementById("cancel-confirm-btn").disabled = false;
  document.getElementById("cancel-confirm-btn").textContent = "Yes, cancel";
  document.getElementById("cancel-overlay").classList.add("open");
}

function closeCancelModal(e) {
  if (e && e.target !== document.getElementById("cancel-overlay")) return;
  document.getElementById("cancel-overlay").classList.remove("open");
  pendingCancelId = null;
}

async function confirmCancelBooking() {
  if (!pendingCancelId) return;
  const id = pendingCancelId;
  const btn = document.getElementById("cancel-confirm-btn");
  btn.textContent = "Cancelling…"; btn.disabled = true;

  try {
    const res = await fetch(`${API_URL}/bookings/cancel`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ bookingId: id, userId: currentUser.id })
    });
    if (res.ok) {
      document.getElementById("cancel-overlay").classList.remove("open");
      pendingCancelId = null;
      document.getElementById("modal-overlay").classList.remove("open");
      modalRoomNum = null;
      await fetchBookings();
      renderHistory();
      refreshMap();
      if (currentUser.role === "admin") { renderAdminStats(); renderAdminTable(); }
    } else {
      const msg = document.getElementById("cancel-msg");
      msg.textContent = "Failed to cancel. Please try again.";
      msg.className = "modal-msg error"; msg.style.display = "block";
      btn.textContent = "Yes, cancel"; btn.disabled = false;
    }
  } catch(e) {
    const msg = document.getElementById("cancel-msg");
    msg.textContent = "Network error. Please try again.";
    msg.className = "modal-msg error"; msg.style.display = "block";
    btn.textContent = "Yes, cancel"; btn.disabled = false;
  }
}

async function cancelFromModal(id) { openCancelModal(id); }
async function cancelBooking(id)    { openCancelModal(id); }

// ════════════════════════════════════════
//  RESCHEDULE
// ════════════════════════════════════════
let rescheduleBookingId = null;
let rsCalYear   = new Date().getFullYear();
let rsCalMonth  = new Date().getMonth();
let rsSelDate   = null;
let rsSelStart  = null;

function openRescheduleModal(id) {
  const booking = bookings.find(b => b.id === id);
  if (!booking) return;
  if (currentUser.role !== "admin" && booking.rollOrEmpNumber !== currentUser.id) {
    alert("You can only reschedule your own bookings."); return;
  }

  rescheduleBookingId = id;
  rsSelDate  = booking.date;
  rsSelStart = booking.startTime;
  rsCalYear  = new Date(booking.date + "T00:00:00").getFullYear();
  rsCalMonth = new Date(booking.date + "T00:00:00").getMonth();

  document.getElementById("rs-room-id").textContent = roomLabel(booking.roomNumber);
  const typeLabels = { conference:"Conference Room", classroom:"Classroom", pdoffice:"PD Office" };
  const rm = rooms.find(r => r.roomNumber === booking.roomNumber);
  const typeLbl = rm ? (typeLabels[rm.type] || rm.type) : "Room";
  const badge = document.getElementById("rs-room-badge");
  badge.textContent = typeLbl;
  badge.className = `modal-room-badge badge-${rm ? rm.type : "conference"}`;

  const d = new Date(booking.date + "T00:00:00");
  document.getElementById("rs-current-info").innerHTML =
    `<span class="rs-label">Current:</span>
     <span class="rs-val">${d.toLocaleDateString("en-IN",{weekday:"short",day:"numeric",month:"short"})}</span>
     <span class="rs-sep">·</span>
     <span class="rs-val" style="font-family:var(--mono);font-size:12px;">${booking.startTime} – ${booking.endTime}</span>
     <span class="rs-sep">·</span>
     <span class="rs-val">${booking.title}</span>`;

  const roomSel = document.getElementById("rs-room");
  roomSel.innerHTML = "";
  rooms.filter(r => !r.adminOnly || currentUser.role === "admin").forEach(r => {
    const opt = document.createElement("option");
    opt.value = r.roomNumber;
    opt.textContent = `${r.roomId} — ${r.type === "conference" ? "Conference" : r.type === "classroom" ? "Classroom" : "PD Office"} (cap. ${r.capacity})`;
    if (r.roomNumber === booking.roomNumber) opt.selected = true;
    roomSel.appendChild(opt);
  });

  const origMins  = timeDiffMins(booking.startTime, booking.endTime);
  const origSteps = Math.max(1, Math.round(origMins / 15));
  document.getElementById("rs-dur-slider").value = origSteps;

  document.getElementById("rs-msg").style.display = "none";
  document.getElementById("rs-confirm-btn").disabled = false;
  document.getElementById("rs-confirm-btn").textContent = "Confirm reschedule";

  rsRenderCalendar();
  rsBuildTimeSlots();
  rsUpdateDuration();

  document.getElementById("reschedule-overlay").classList.add("open");
}

function closeRescheduleModal(e) {
  if (e && e.target !== document.getElementById("reschedule-overlay")) return;
  document.getElementById("reschedule-overlay").classList.remove("open");
  rescheduleBookingId = null;
}

function timeDiffMins(start, end) {
  const [sh, sm] = start.split(":").map(Number);
  const [eh, em] = end.split(":").map(Number);
  return (eh * 60 + em) - (sh * 60 + sm);
}

function rsRenderCalendar() {
  const label = document.getElementById("rs-cal-month-label");
  const grid  = document.getElementById("rs-cal-grid");
  const MONTHS = ["January","February","March","April","May","June",
                  "July","August","September","October","November","December"];
  const DAYS   = ["Su","Mo","Tu","We","Th","Fr","Sa"];

  label.textContent = `${MONTHS[rsCalMonth]} ${rsCalYear}`;
  grid.innerHTML = "";

  DAYS.forEach(d => {
    const el = document.createElement("div");
    el.className = "cal-day-name"; el.textContent = d;
    grid.appendChild(el);
  });

  const firstDay    = new Date(rsCalYear, rsCalMonth, 1).getDay();
  const daysInMonth = new Date(rsCalYear, rsCalMonth + 1, 0).getDate();
  const today = new Date(); today.setHours(0,0,0,0);

  for (let i = 0; i < firstDay; i++) {
    const el = document.createElement("button");
    el.className = "cal-day cal-day-empty"; el.disabled = true;
    grid.appendChild(el);
  }
  for (let d = 1; d <= daysInMonth; d++) {
    const el = document.createElement("button");
    el.className = "cal-day";
    el.textContent = d;
    const dateStr = `${rsCalYear}-${String(rsCalMonth+1).padStart(2,"0")}-${String(d).padStart(2,"0")}`;
    const dayDate = new Date(rsCalYear, rsCalMonth, d);
    if (dayDate < today) {
      el.classList.add("cal-day-past"); el.disabled = true;
    } else {
      if (dayDate.getTime() === today.getTime()) el.classList.add("cal-day-today");
      if (dateStr === rsSelDate) el.classList.add("cal-day-selected");
      el.onclick = () => rsSelectDate(dateStr, el);
    }
    grid.appendChild(el);
  }
}

function rsSelectDate(dateStr, el) {
  document.querySelectorAll("#rs-cal-grid .cal-day-selected").forEach(d => d.classList.remove("cal-day-selected"));
  el.classList.add("cal-day-selected");
  rsSelDate = dateStr;
  rsUpdateSummary();
}

function rsPrevMonth() {
  rsCalMonth--;
  if (rsCalMonth < 0) { rsCalMonth = 11; rsCalYear--; }
  rsRenderCalendar();
}
function rsNextMonth() {
  rsCalMonth++;
  if (rsCalMonth > 11) { rsCalMonth = 0; rsCalYear++; }
  rsRenderCalendar();
}

function rsBuildTimeSlots() {
  const wrap = document.getElementById("rs-time-slots");
  wrap.innerHTML = "";
  TIME_SLOTS.forEach(t => {
    const btn = document.createElement("button");
    btn.className = `time-slot${t === rsSelStart ? " selected" : ""}`;
    btn.textContent = t;
    btn.onclick = () => {
      document.querySelectorAll("#rs-time-slots .time-slot").forEach(b => b.classList.remove("selected"));
      btn.classList.add("selected");
      rsSelStart = t;
      rsUpdateSummary();
    };
    wrap.appendChild(btn);
  });
}

function rsUpdateDuration() {
  const slider   = document.getElementById("rs-dur-slider");
  const steps    = parseInt(slider.value);
  const totalMin = steps * 15;
  const hrs = Math.floor(totalMin / 60), min = totalMin % 60;
  const label = hrs > 0 && min > 0 ? `${hrs} hr ${min} min`
              : hrs > 0 ? `${hrs} hr${hrs > 1 ? "s" : ""}` : `${min} min`;

  document.getElementById("rs-dur-display").textContent = label;
  const pct = ((steps - 1) / 31) * 100;
  slider.style.setProperty("--pct", pct + "%");
  const fill = document.querySelector("#rs-dur-timeline .dur-fill");
  if (fill) fill.style.width = pct + "%";

  if (rsSelStart) {
    const endTime = addMinutes(rsSelStart, totalMin);
    document.getElementById("rs-time-summary").textContent =
      `${rsSelStart}  →  ${endTime}  (${label})`;
    const endLbl = document.querySelector("#rs-dur-timeline .dur-end-label");
    if (endLbl) endLbl.textContent = endTime;
  }
}

function rsUpdateSummary() { rsUpdateDuration(); }

async function submitReschedule() {
  if (!rescheduleBookingId) return;
  if (!rsSelDate)  { rsShowMsg("Please select a date.", "error"); return; }
  if (!rsSelStart) { rsShowMsg("Please select a start time.", "error"); return; }

  const steps    = parseInt(document.getElementById("rs-dur-slider").value);
  const totalMin = steps * 15;
  const endTime  = addMinutes(rsSelStart, totalMin);
  const roomNum  = document.getElementById("rs-room").value;

  const btn = document.getElementById("rs-confirm-btn");
  btn.textContent = "Rescheduling…"; btn.disabled = true;

  try {
    const cancelRes = await fetch(`${API_URL}/bookings/cancel`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ bookingId: rescheduleBookingId, userId: currentUser.id })
    });
    if (!cancelRes.ok) {
      rsShowMsg("Failed to cancel original booking. Please try again.", "error");
      btn.textContent = "Confirm reschedule"; btn.disabled = false; return;
    }

    const oldBooking = bookings.find(b => b.id === rescheduleBookingId);
    const payload = {
      userId: oldBooking ? oldBooking.rollOrEmpNumber : currentUser.id,
      roomNumber: roomNum,
      date: rsSelDate,
      startTime: rsSelStart,
      endTime,
      title: oldBooking ? oldBooking.title : "Meeting"
    };

    const bookRes = await fetch(`${API_URL}/bookings`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });

    if (bookRes.ok) {
      rsShowMsg("Rescheduled successfully!", "success");
      await fetchBookings();
      renderHistory();
      refreshMap();
      if (currentUser.role === "admin") { renderAdminStats(); renderAdminTable(); }
      setTimeout(() => {
        document.getElementById("reschedule-overlay").classList.remove("open");
        document.getElementById("modal-overlay").classList.remove("open");
        modalRoomNum = null;
        rescheduleBookingId = null;
      }, 1400);
    } else {
      const data = await bookRes.json();
      rsShowMsg(`Could not rebook: ${data.error || "Slot may be taken."}`, "error");
      await fetchBookings(); renderHistory(); refreshMap();
      btn.textContent = "Confirm reschedule"; btn.disabled = false;
    }
  } catch(e) {
    rsShowMsg(`Network error: ${e.message}`, "error");
    btn.textContent = "Confirm reschedule"; btn.disabled = false;
  }
}

function rsShowMsg(text, type) {
  const el = document.getElementById("rs-msg");
  el.textContent = text; el.className = `modal-msg ${type}`; el.style.display = "block";
}

// ════════════════════════════════════════
//  ROOM BOOKINGS PANEL (inside modal)
// ════════════════════════════════════════
function renderRoomBookings(roomNum) {
  const wrap = document.getElementById("modal-room-bookings");
  const list = document.getElementById("modal-bookings-list");

  const today = new Date().toISOString().slice(0, 10);
  const roomBookings = bookings
    .filter(b => b.roomNumber === roomNum && b.status === "BOOKED" && b.date >= today)
    .sort((a, b) => (a.date + a.startTime).localeCompare(b.date + b.startTime));

  if (roomBookings.length === 0) {
    wrap.style.display = "none";
    return;
  }

  wrap.style.display = "block";
  list.innerHTML = roomBookings.map(b => {
    const isMe    = b.rollOrEmpNumber === currentUser.id;
    const isAdmin = currentUser.role === "admin";
    const canCancel = isMe || isAdmin;
    const d = new Date(b.date + "T00:00:00");
    const dateLabel = d.toLocaleDateString("en-IN", { weekday:"short", day:"numeric", month:"short" });
    return `
      <div class="room-booking-item${isMe ? " room-booking-mine" : ""}">
        <div class="room-booking-info">
          <span class="room-booking-date">${dateLabel}</span>
          <span class="room-booking-time">${b.startTime}–${b.endTime}</span>
          <span class="room-booking-title">${b.title}</span>
          ${!isMe ? `<span class="room-booking-user">${b.rollOrEmpNumber}</span>` : '<span class="room-booking-you">You</span>'}
        </div>
        ${canCancel ? `
          <div class="room-booking-actions">
            <button class="cancel-btn-sm" onclick="openCancelModal('${b.id}')">Cancel</button>
            <button class="reschedule-btn-sm" onclick="openRescheduleModal('${b.id}')">Reschedule</button>
          </div>` : ""}
      </div>`;
  }).join("");
}

// ════════════════════════════════════════
//  BEHALF DROPDOWN
// ════════════════════════════════════════
function populateBehalfDropdown() {
  const sel = document.getElementById("behalf-user");
  if (!sel) return;
  const creds = getCredentials();
  while (sel.options.length > 1) sel.remove(1);
  Object.entries(creds).forEach(([id, cred]) => {
    if (id === "ADMIN" || id === currentUser.id) return;
    const opt = document.createElement("option");
    opt.value = id;
    opt.textContent = `${id}${cred.displayName ? " — " + cred.displayName : ""}`;
    sel.appendChild(opt);
  });
}

// ════════════════════════════════════════
//  ADMIN
// ════════════════════════════════════════
function renderAdminStats() {
  const todayStr = new Date().toISOString().slice(0, 10);
  document.getElementById("stat-total").textContent     = bookings.length;
  document.getElementById("stat-today").textContent     = bookings.filter(b => b.date === todayStr && b.status === "BOOKED").length;
  document.getElementById("stat-cancelled").textContent = bookings.filter(b => b.status === "CANCELLED").length;
  document.getElementById("stat-users").textContent     = new Set(bookings.map(b => b.rollOrEmpNumber)).size;
}

function renderAdminTable() {
  const tbody   = document.getElementById("admin-table-body");
  const search  = (document.getElementById("admin-search").value || "").trim().toLowerCase();
  const statusF = document.getElementById("admin-status-filter").value;
  tbody.innerHTML = "";

  const filtered = [...bookings].reverse().filter(b => {
    if (statusF !== "ALL" && b.status !== statusF) return false;
    if (search && ![b.rollOrEmpNumber, b.roomNumber, b.title, roomLabel(b.roomNumber)]
        .some(v => v.toLowerCase().includes(search))) return false;
    return true;
  });

  if (filtered.length === 0) {
    tbody.innerHTML = `<tr><td colspan="7" style="text-align:center;color:var(--subtle);padding:20px;">No bookings found.</td></tr>`;
    return;
  }

  filtered.forEach(b => {
    const bClass = b.status === "BOOKED" ? "badge-booked" : b.status === "CANCELLED" ? "badge-cancelled" : "badge-other";
    const behalfTag = b.bookedBy && b.bookedBy !== b.rollOrEmpNumber
      ? `<span class="behalf-tag">via ${b.bookedBy}</span>` : "";
    const actionCell = b.status === "BOOKED"
      ? `<div class="action-btns">
           <button class="admin-cancel-btn" onclick="openCancelModal('${b.id}')">✕ Cancel</button>
           <button class="reschedule-btn" onclick="openRescheduleModal('${b.id}')">↺ Reschedule</button>
         </div>`
      : `<span class="no-action">—</span>`;
    const timeStr = b.endTime ? `${b.startTime} – ${b.endTime}` : b.startTime;

    const row = document.createElement("tr");
    row.innerHTML = `
      <td>${b.rollOrEmpNumber}${behalfTag}</td>
      <td>${roomLabel(b.roomNumber)}</td>
      <td>${b.date}</td>
      <td style="font-family:var(--mono);font-size:12px;">${timeStr}</td>
      <td>${b.title}</td>
      <td><span class="badge ${bClass}">${b.status}</span></td>
      <td>${actionCell}</td>`;
    tbody.appendChild(row);
  });
}

function startAdminPolling() {
  stopAdminPolling();
  adminPollTimer = setInterval(async () => {
    if (!currentUser || currentUser.role !== "admin") { stopAdminPolling(); return; }
    await fetchBookings();
    renderAdminStats(); renderAdminTable(); renderHistory();
    const ts = document.getElementById("last-updated");
    if (ts) ts.textContent = `Updated ${new Date().toLocaleTimeString()}`;
  }, 5000);
}

function stopAdminPolling() {
  if (adminPollTimer) { clearInterval(adminPollTimer); adminPollTimer = null; }
}

// ════════════════════════════════════════
//  TABS
// ════════════════════════════════════════
function switchTab(tab) {
  document.getElementById("view-main").style.display  = tab === "main"  ? "block" : "none";
  document.getElementById("view-admin").style.display = tab === "admin" ? "block" : "none";
  document.getElementById("tab-main").classList.toggle("active",  tab === "main");
  document.getElementById("tab-admin").classList.toggle("active", tab === "admin");
  if (tab === "admin") {
    fetchBookings().then(() => { renderAdminStats(); renderAdminTable(); updatePDStatusUI(); });
  }
}

// Init duration timeline on load
document.addEventListener("DOMContentLoaded", () => {
  const tl = document.getElementById("dur-timeline");
  if (tl) tl.innerHTML = `<div class="dur-fill"></div><div class="dur-end-label"></div>`;
});