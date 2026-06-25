(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("customers", "Customers");

  async function loadCustomers() {
    const data = await InvoiceHub.api("/api/customers");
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

  loadCustomers();
})();
