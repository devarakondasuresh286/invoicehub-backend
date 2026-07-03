(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("reports", "Reports");

  function showMessage(message, className) {
    const reportMessage = document.getElementById("reportMessage");
    reportMessage.textContent = message;
    reportMessage.className = className;
  }

  async function loadReports() {
    const type = document.getElementById("reportType").value;
    const data = await InvoiceHub.api(`/api/reports/${type}`);
    const body = document.getElementById("reportsBody");

    if (!data.length) {
      body.innerHTML = '<tr><td colspan="4">No report data found.</td></tr>';
      return;
    }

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

  document.getElementById("refreshReportsBtn").addEventListener("click", async () => {
    try {
      showMessage("", "hidden");
      await loadReports();
    } catch (error) {
      showMessage(error.message, "error");
    }
  });

  document.getElementById("reportType").addEventListener("change", loadReports);

  document.getElementById("downloadReportBtn").addEventListener("click", async () => {
    try {
      const csv = await InvoiceHub.api("/api/reports/export");
      const blob = new Blob([csv], { type: "text/csv" });
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement("a");
      anchor.href = url;
      anchor.download = "invoicehub-report.csv";
      anchor.click();
      URL.revokeObjectURL(url);
      showMessage("CSV export generated.", "ok");
    } catch (error) {
      showMessage(error.message, "error");
    }
  });

  loadReports();
})();
