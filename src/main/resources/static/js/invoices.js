(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("invoices", "Invoices");

  async function loadInvoices() {
    const status = document.getElementById("invoiceStatusFilter").value;
    const path = status === "ALL" ? "/api/invoices" : `/api/invoices/status/${status}`;
    const data = await InvoiceHub.api(path);
    const body = document.getElementById("invoicesBody");
    body.innerHTML = data
      .map(
        (row) => `
        <tr>
          <td>${row.invoiceNumber}</td>
          <td>${row.customerName}</td>
          <td>${row.issueDate}</td>
          <td>${row.dueDate}</td>
          <td>${InvoiceHub.euro(row.totalAmount)}</td>
          <td>${InvoiceHub.euro(row.vatAmount)}</td>
          <td>${InvoiceHub.statusPill(row.status)}</td>
        </tr>
      `,
      )
      .join("");
  }

  document.getElementById("refreshInvoicesBtn").addEventListener("click", loadInvoices);
  document.getElementById("invoiceStatusFilter").addEventListener("change", loadInvoices);

  loadInvoices();
})();
