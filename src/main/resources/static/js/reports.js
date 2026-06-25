(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("reports", "Reports");

  async function loadReports() {
    const data = await InvoiceHub.api("/api/reports/monthly");
    const body = document.getElementById("reportsBody");
    body.innerHTML = data
      .map(
        (row) => `
        <tr>
          <td>${row.month}</td>
          <td>${row.invoices}</td>
          <td>${InvoiceHub.euro(row.revenue)}</td>
          <td>${InvoiceHub.euro(row.vat)}</td>
        </tr>
      `,
      )
      .join("");
  }

  document.getElementById("downloadReportBtn").addEventListener("click", async () => {
    const csv = await InvoiceHub.api("/api/reports/export");
    const blob = new Blob([csv], { type: "text/csv" });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement("a");
    anchor.href = url;
    anchor.download = "invoicehub-report.csv";
    anchor.click();
    URL.revokeObjectURL(url);
  });

  loadReports();
})();
