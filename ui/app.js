const token = localStorage.getItem("invoicehub.token");
const user = JSON.parse(localStorage.getItem("invoicehub.user") || "{}");

if (!token) {
  location.href = "login.html";
}

const sectionTitle = document.getElementById("sectionTitle");
const today = document.getElementById("today");
const userName = document.getElementById("userName");
const userRole = document.getElementById("userRole");
const paymentMessage = document.getElementById("paymentMessage");

userName.textContent = user.fullName || "Unknown User";
userRole.textContent = user.role ? user.role.replace("ROLE_", "") : "-";
today.textContent = new Date().toLocaleDateString("en-US", {
  year: "numeric",
  month: "long",
  day: "numeric",
});

document.getElementById("logoutBtn").addEventListener("click", () => {
  localStorage.removeItem("invoicehub.token");
  localStorage.removeItem("invoicehub.user");
  location.href = "login.html";
});

document.querySelectorAll(".menu button").forEach((button) => {
  button.addEventListener("click", () => {
    document.querySelectorAll(".menu button").forEach((b) => b.classList.remove("active"));
    button.classList.add("active");
    switchSection(button.dataset.section);
  });
});

function switchSection(key) {
  document.querySelectorAll("main section").forEach((s) => s.classList.add("hidden"));
  const title = key.charAt(0).toUpperCase() + key.slice(1);
  sectionTitle.textContent = title;
  document.getElementById(`${key}Section`).classList.remove("hidden");

  if (key === "dashboard") loadDashboard();
  if (key === "invoices") loadInvoices();
  if (key === "customers") loadCustomers();
  if (key === "payments") loadPayments();
  if (key === "reports") loadReports();
  if (key === "admin") loadAdminUsers();
}

async function api(path, options = {}) {
  const res = await fetch(path, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      Authorization: `Bearer ${token}`,
      ...(options.headers || {}),
    },
  });

  if (res.status === 401 || res.status === 403) {
    localStorage.removeItem("invoicehub.token");
    localStorage.removeItem("invoicehub.user");
    location.href = "login.html";
    return;
  }

  if (!res.ok) {
    const text = await res.text();
    throw new Error(text || "Request failed");
  }

  const type = res.headers.get("content-type") || "";
  if (!type.includes("application/json")) {
    return res.text();
  }
  return res.json();
}

function euro(value) {
  return new Intl.NumberFormat("en-IE", { style: "currency", currency: "EUR" }).format(value || 0);
}

function statusPill(status) {
  return `<span class="pill ${status}">${status}</span>`;
}

async function loadDashboard() {
  const data = await api("/api/reports/dashboard");
  const cards = document.getElementById("dashboardCards");
  cards.innerHTML = `
    <article class="stat-card"><h4>Total Revenue</h4><div class="value">${euro(data.totalRevenue)}</div></article>
    <article class="stat-card"><h4>Paid</h4><div class="value">${euro(data.paidAmount)}</div></article>
    <article class="stat-card"><h4>Pending</h4><div class="value">${euro(data.pendingAmount)}</div></article>
    <article class="stat-card"><h4>Overdue</h4><div class="value">${euro(data.overdueAmount)}</div></article>
    <article class="stat-card"><h4>VAT Collected</h4><div class="value">${euro(data.totalVatCollected)}</div></article>
  `;

  const body = document.getElementById("recentInvoicesBody");
  body.innerHTML = (data.recentInvoices || [])
    .map(
      (row) => `
      <tr>
        <td>${row.invoiceNumber}</td>
        <td>${row.customerName}</td>
        <td>${row.issueDate}</td>
        <td>${row.dueDate}</td>
        <td>${euro(row.totalAmount)}</td>
        <td>${statusPill(row.status)}</td>
      </tr>
    `,
    )
    .join("");

  await fillPaymentInvoiceOptions();
}

async function loadInvoices() {
  const status = document.getElementById("invoiceStatusFilter").value;
  const path = status === "ALL" ? "/api/invoices" : `/api/invoices/status/${status}`;
  const data = await api(path);
  const body = document.getElementById("invoicesBody");
  body.innerHTML = data
    .map(
      (row) => `
      <tr>
        <td>${row.invoiceNumber}</td>
        <td>${row.customerName}</td>
        <td>${row.issueDate}</td>
        <td>${row.dueDate}</td>
        <td>${euro(row.totalAmount)}</td>
        <td>${euro(row.vatAmount)}</td>
        <td>${statusPill(row.status)}</td>
      </tr>
    `,
    )
    .join("");

  await fillPaymentInvoiceOptions(data);
}

async function loadCustomers() {
  const data = await api("/api/customers");
  const body = document.getElementById("customersBody");
  body.innerHTML = data
    .map(
      (row) => `
      <tr>
        <td>${row.name}</td>
        <td>${row.email}</td>
        <td>${row.vatNumber}</td>
        <td>${row.country}</td>
        <td>${row.city}</td>
        <td>${row.vatRate}%</td>
      </tr>
    `,
    )
    .join("");
}

async function loadPayments() {
  const data = await api("/api/payments");
  const body = document.getElementById("paymentsBody");
  body.innerHTML = data
    .map(
      (row) => `
      <tr>
        <td>${row.paymentDate}</td>
        <td>${row.invoiceNumber}</td>
        <td>${row.customerName}</td>
        <td>${row.method}</td>
        <td>${euro(row.amount)}</td>
      </tr>
    `,
    )
    .join("");
}

async function loadReports() {
  const data = await api("/api/reports/monthly");
  const body = document.getElementById("reportsBody");
  body.innerHTML = data
    .map(
      (row) => `
      <tr>
        <td>${row.month}</td>
        <td>${row.invoices}</td>
        <td>${euro(row.revenue)}</td>
        <td>${euro(row.vat)}</td>
      </tr>
    `,
    )
    .join("");
}

async function loadAdminUsers() {
  if (user.role !== "ROLE_ADMIN") {
    document.getElementById("adminBody").innerHTML = '<tr><td colspan="5">Admin access only</td></tr>';
    return;
  }

  const data = await api("/api/admin/users");
  const body = document.getElementById("adminBody");
  body.innerHTML = data
    .map(
      (row) => `
      <tr>
        <td>${row.fullName}</td>
        <td>${row.email}</td>
        <td>${row.role}</td>
        <td>${row.active ? "Active" : "Inactive"}</td>
        <td>
          <button onclick="toggleUser(${row.id})">Toggle</button>
          <button onclick="deleteUser(${row.id})">Delete</button>
        </td>
      </tr>
    `,
    )
    .join("");
}

async function fillPaymentInvoiceOptions(existing) {
  let invoices = existing;
  if (!invoices) {
    invoices = await api("/api/invoices");
  }

  const pending = invoices.filter((i) => i.status !== "PAID");
  const select = document.getElementById("paymentInvoice");
  select.innerHTML = pending
    .map((i) => `<option value="${i.id}">${i.invoiceNumber} - ${i.customerName} (${euro(i.totalAmount)})</option>`)
    .join("");
}

document.getElementById("refreshInvoicesBtn").addEventListener("click", loadInvoices);
document.getElementById("invoiceStatusFilter").addEventListener("change", loadInvoices);

document.getElementById("recordPaymentBtn").addEventListener("click", async () => {
  paymentMessage.className = "hidden";

  const invoiceId = Number(document.getElementById("paymentInvoice").value);
  const amount = Number(document.getElementById("paymentAmount").value);
  const method = document.getElementById("paymentMethod").value;

  if (!invoiceId || !amount) {
    paymentMessage.textContent = "Select an invoice and amount.";
    paymentMessage.className = "error";
    return;
  }

  try {
    await api("/api/payments", {
      method: "POST",
      body: JSON.stringify({
        invoiceId,
        amount,
        paymentDate: new Date().toISOString().slice(0, 10),
        method,
      }),
    });

    paymentMessage.textContent = "Payment recorded successfully.";
    paymentMessage.className = "ok";
    document.getElementById("paymentAmount").value = "";
    await loadPayments();
    await loadInvoices();
    await loadDashboard();
  } catch (e) {
    paymentMessage.textContent = e.message;
    paymentMessage.className = "error";
  }
});

document.getElementById("downloadReportBtn").addEventListener("click", async () => {
  const csv = await api("/api/reports/export");
  const blob = new Blob([csv], { type: "text/csv" });
  const url = URL.createObjectURL(blob);
  const a = document.createElement("a");
  a.href = url;
  a.download = "invoicehub-report.csv";
  a.click();
  URL.revokeObjectURL(url);
});

window.toggleUser = async (id) => {
  await api(`/api/admin/users/${id}/toggle-active`, { method: "PUT" });
  await loadAdminUsers();
};

window.deleteUser = async (id) => {
  await api(`/api/admin/users/${id}`, { method: "DELETE" });
  await loadAdminUsers();
};

switchSection("dashboard");
