// Common JavaScript helpers used by every page.

/**
 * Calls a Spring Boot REST API with fetch().
 * The session cookie is sent automatically (same origin).
 * Returns the parsed JSON, or throws an Error with the server's message.
 */
async function api(url, method = "GET", body = null) {
    const options = { method, headers: {} };
    if (body !== null) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }
    const res = await fetch(url, options);
    let data = null;
    try { data = await res.json(); } catch (e) { /* empty body */ }
    if (!res.ok) {
        if (res.status === 401 && !url.startsWith("/api/auth/")) {
            window.location.href = "/index.html";   // session expired -> back to login
        }
        throw new Error((data && data.error) || "Request failed (" + res.status + ")");
    }
    return data;
}

/** Makes sure the user is logged in with the expected role; returns the user. */
async function requireRole(role) {
    try {
        const user = await api("/api/auth/me");
        if (role && user.role !== role) {
            window.location.href = homeFor(user.role);
            return null;
        }
        const el = document.getElementById("userName");
        if (el) el.textContent = user.name + " (" + user.role + ")";
        return user;
    } catch (e) {
        window.location.href = "/index.html";
        return null;
    }
}

function homeFor(role) {
    return {
        CUSTOMER: "/customer-dashboard.html",
        AGENT: "/agent-dashboard.html",
        TECHNICIAN: "/technician-dashboard.html",
        ADMIN: "/admin-dashboard.html"
    }[role] || "/index.html";
}

async function logout() {
    await api("/api/auth/logout", "POST");
    window.location.href = "/index.html";
}

/** Shows an error or success message in a .msg element. */
function showMsg(id, text, ok = false) {
    const el = document.getElementById(id);
    el.textContent = text;
    el.className = "msg " + (ok ? "ok" : "error");
}

/** Escapes text before putting it into HTML (prevents HTML injection). */
function esc(value) {
    if (value === null || value === undefined) return "";
    return String(value).replace(/[&<>"']/g, c => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

function statusBadge(s) {
    return `<span class="badge s-${esc(s)}">${esc(String(s).replace(/_/g, " "))}</span>`;
}

function priorityBadge(p) {
    return `<span class="badge p-${esc(p)}">${esc(p)}</span>`;
}

function fmtDate(d) {
    if (!d) return "";
    return new Date(d).toLocaleString();
}

/**
 * Builds an HTML table of tickets.
 * columns: list of extra column keys to show; actions(t): optional function returning button HTML.
 */
function ticketTable(tickets, opts = {}) {
    if (!tickets || tickets.length === 0) {
        return `<p class="empty">No complaints found.</p>`;
    }
    const showCustomer = opts.customer !== false;
    let html = `<div class="table-wrap"><table><thead><tr>
        <th>#</th>${showCustomer ? "<th>Customer</th>" : ""}<th>Category</th><th>Priority</th><th>Status</th>
        <th>Agent</th><th>Technician</th><th>Created</th><th>Actions</th></tr></thead><tbody>`;
    for (const t of tickets) {
        html += `<tr>
            <td>${t.ticketId}</td>
            ${showCustomer ? `<td>${esc(t.customerName)}</td>` : ""}
            <td>${esc(t.categoryName)}</td>
            <td>${priorityBadge(t.priority)}</td>
            <td>${statusBadge(t.status)}</td>
            <td>${esc(t.agentName) || "-"}</td>
            <td>${esc(t.technicianName) || "-"}</td>
            <td>${fmtDate(t.createdAt)}</td>
            <td><a class="btn small" style="margin:0" href="/ticket-details.html?id=${t.ticketId}">View</a>
                ${opts.actions ? opts.actions(t) : ""}</td>
        </tr>`;
    }
    return html + "</tbody></table></div>";
}

/** Loads in-app notifications into a <ul class="notes"> element. */
async function loadNotifications(elementId) {
    const el = document.getElementById(elementId);
    try {
        const list = await api("/api/notifications");
        if (list.length === 0) {
            el.innerHTML = `<li class="empty">No notifications yet.</li>`;
            return;
        }
        el.innerHTML = list.map(n => `<li>
            <a href="/ticket-details.html?id=${n.ticketId}">Complaint #${n.ticketId}</a>:
            ${esc(n.remarks || n.action)}
            ${n.newStatus ? statusBadge(n.newStatus) : ""}
            <div class="hint">${esc(n.updatedByRole)} &middot; ${fmtDate(n.createdAt)}</div></li>`).join("");
    } catch (e) {
        el.innerHTML = `<li class="empty">${esc(e.message)}</li>`;
    }
}

/** Simple tab switching: buttons with data-tab="id". */
function setupTabs(onChange) {
    document.querySelectorAll(".tabs button").forEach(btn => {
        btn.addEventListener("click", () => {
            document.querySelectorAll(".tabs button").forEach(b => b.classList.remove("active"));
            document.querySelectorAll(".tab").forEach(t => t.classList.remove("active"));
            btn.classList.add("active");
            document.getElementById(btn.dataset.tab).classList.add("active");
            if (onChange) onChange(btn.dataset.tab);
        });
    });
}
