/* FoodLoop shared helpers. Open the pages through VS Code Live Server (http://127.0.0.1:5500). */
const API = "http://localhost:8080/api";

const Store = {
  get token() { return localStorage.getItem("fl_token"); },
  set token(v) { localStorage.setItem("fl_token", v); },
  get user() { try { return JSON.parse(localStorage.getItem("fl_user")); } catch (e) { return null; } },
  set user(v) { localStorage.setItem("fl_user", JSON.stringify(v)); },
  clear() { localStorage.removeItem("fl_token"); localStorage.removeItem("fl_user"); }
};

const DASHBOARDS = { DONOR: "donor-dashboard.html", NGO: "ngo-dashboard.html", ADMIN: "admin-dashboard.html" };

function errorText(data, status) {
  if (!data) return "Request failed (" + status + ").";
  if (typeof data === "string") return data;
  if (data.message) return data.message;
  if (data.error && typeof data.error === "string") return data.error;
  const vals = Object.values(data).filter(v => typeof v === "string");
  return vals.length ? vals.join(" ") : "Request failed (" + status + ").";
}

async function api(path, opts = {}) {
  const { method = "GET", body, auth = true } = opts;
  const headers = {};
  if (body !== undefined) headers["Content-Type"] = "application/json";
  if (auth && Store.token) headers["Authorization"] = "Bearer " + Store.token;
  let res;
  try {
    res = await fetch(API + path, { method, headers, body: body !== undefined ? JSON.stringify(body) : undefined });
  } catch (e) {
    const err = new Error("Cannot reach the server. Start the backend and check it runs on port 8080.");
    err.status = 0; throw err;
  }
  const text = await res.text();
  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch (e) { data = text; }
  if (!res.ok) {
    if (res.status === 401 && auth) { Store.clear(); location.href = "login.html?expired=1"; }
    const err = new Error(errorText(data, res.status));
    err.status = res.status; throw err;
  }
  return data;
}

function esc(v) {
  return String(v === null || v === undefined ? "" : v)
    .replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;").replace(/"/g, "&quot;").replace(/'/g, "&#39;");
}

function toast(msg, kind = "") {
  let box = document.getElementById("toast");
  if (!box) { box = document.createElement("div"); box.id = "toast"; box.setAttribute("role", "status"); document.body.appendChild(box); }
  const t = document.createElement("div");
  t.className = "toast " + kind; t.textContent = msg;
  box.appendChild(t);
  setTimeout(() => t.remove(), 4500);
}

function fmtDate(s) {
  if (!s) return "-";
  const d = new Date(s);
  return isNaN(d) ? esc(s) : d.toLocaleString("en-IN", { day: "numeric", month: "short", hour: "numeric", minute: "2-digit" });
}

/* time left until a deadline, e.g. "1h 12m left" */
function timeLeft(deadline) {
  if (!deadline) return "";
  const ms = new Date(deadline) - Date.now();
  if (isNaN(ms)) return "";
  if (ms <= 0) return "Deadline passed";
  const m = Math.floor(ms / 60000), h = Math.floor(m / 60), d = Math.floor(h / 24);
  if (d >= 1) return d + "d " + (h % 24) + "h left";
  if (h >= 1) return h + "h " + (m % 60) + "m left";
  return m + "m left";
}
setInterval(() => {
  document.querySelectorAll("[data-deadline]").forEach(el => { el.textContent = timeLeft(el.dataset.deadline); });
}, 30000);

const PRIORITY_ORDER = { CRITICAL: 0, HIGH: 1, MEDIUM: 2, NORMAL: 3 };
const byPriority = (a, b) => (PRIORITY_ORDER[a.priority] ?? 9) - (PRIORITY_ORDER[b.priority] ?? 9);
const badge = s => '<span class="badge s-' + esc(s) + '">' + esc(s || "-") + "</span>";
const reqStatus = r => r.requestStatus || r.status;

function donationCard(d, actionsHtml = "") {
  return '<article class="card p-' + esc(d.priority || "NORMAL") + '">' +
    '<div style="display:flex;justify-content:space-between;gap:8px"><h3>' + esc(d.foodName) + "</h3>" + badge(d.status) + "</div>" +
    '<div class="meta">' + esc(d.foodCategory) + " &middot; " + esc(d.quantity) + " portions &middot; " + esc(d.location) + "</div>" +
    '<div class="left" data-deadline="' + esc(d.expiryOrCollectionDeadline) + '">' + esc(timeLeft(d.expiryOrCollectionDeadline)) + "</div>" +
    '<div class="meta">Priority: <b>' + esc(d.priority || "NORMAL") + "</b> &middot; collect by " + fmtDate(d.expiryOrCollectionDeadline) + "</div>" +
    (d.description ? "<p>" + esc(d.description) + "</p>" : "") +
    (actionsHtml ? '<div class="actions">' + actionsHtml + "</div>" : "") + "</article>";
}

function topbar(user) {
  const el = document.getElementById("topbar");
  if (!el) return;
  el.className = "topbar";
  el.innerHTML = '<div class="wrap"><a class="brand" href="index.html">Food<span>Loop</span></a><nav>' +
    (user ? '<span class="who">' + esc(user.name) + " (" + esc(user.role) + ')</span><a href="#" id="logoutLink">Log out</a>'
          : '<a href="login.html">Log in</a><a class="btn small" href="register.html">Register</a>') + "</nav></div>";
  const out = document.getElementById("logoutLink");
  if (out) out.addEventListener("click", async e => {
    e.preventDefault();
    try { await api("/users/logout", { method: "POST" }); } catch (err) { /* token may already be invalid */ }
    Store.clear(); location.href = "login.html";
  });
}

/* Use at the top of each dashboard: confirms login and role, then draws the top bar. */
async function guard(role) {
  if (!Store.token) { location.href = "login.html"; return null; }
  let user;
  try { user = await api("/users/me"); } catch (e) { return null; }
  Store.user = user;
  if (user.role !== role) { location.href = DASHBOARDS[user.role] || "login.html"; return null; }
  topbar(user);
  return user;
}

/* Generic table for admin data */
function tableFrom(rows) {
  if (!Array.isArray(rows) || !rows.length) return '<p class="empty">Nothing to show yet.</p>';
  const cols = Object.keys(rows[0]).filter(k => k.toLowerCase() !== "password");
  return '<div class="table-wrap"><table><thead><tr>' + cols.map(c => "<th>" + esc(c) + "</th>").join("") + "</tr></thead><tbody>" +
    rows.map(r => "<tr>" + cols.map(c => "<td>" + esc(typeof r[c] === "object" ? JSON.stringify(r[c]) : r[c]) + "</td>").join("") + "</tr>").join("") +
    "</tbody></table></div>";
}

function setBusy(btn, busy, label) { btn.disabled = busy; if (label) btn.textContent = label; }
