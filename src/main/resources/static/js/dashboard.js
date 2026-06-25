(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("dashboard", "Dashboard");

  async function loadDashboard() {
    const data = await InvoiceHub.api("/api/reports/dashboard");
    const cards = document.getElementById("dashboardCards");
    cards.innerHTML = `
      <article class="stat-card"><h4>Total Revenue</h4><div class="value">${InvoiceHub.euro(data.totalRevenue)}</div></article>
      <article class="stat-card"><h4>Paid</h4><div class="value">${InvoiceHub.euro(data.paidAmount)}</div></article>
      <article class="stat-card"><h4>Pending</h4><div class="value">${InvoiceHub.euro(data.pendingAmount)}</div></article>
      <article class="stat-card"><h4>Overdue</h4><div class="value">${InvoiceHub.euro(data.overdueAmount)}</div></article>
      <article class="stat-card"><h4>VAT Collected</h4><div class="value">${InvoiceHub.euro(data.totalVatCollected)}</div></article>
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
          <td>${InvoiceHub.euro(row.totalAmount)}</td>
          <td>${InvoiceHub.statusPill(row.status)}</td>
        </tr>
      `,
      )
      .join("");
  }

  loadDashboard();
})();
