(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("payments", "Payments");

  async function fillPaymentInvoiceOptions(existingInvoices) {
    let invoices = existingInvoices;
    if (!invoices) {
      invoices = await InvoiceHub.api("/api/invoices");
    }

    const pending = invoices.filter((invoice) => invoice.status !== "PAID");
    const select = document.getElementById("paymentInvoice");

    if (!pending.length) {
      select.innerHTML = '<option value="">No pending invoices</option>';
      return;
    }

    select.innerHTML = pending
      .map((invoice) => `<option value="${invoice.id}">${invoice.invoiceNumber} - ${invoice.customerName} (${InvoiceHub.euro(invoice.totalAmount)})</option>`)
      .join("");
  }

  async function loadPayments() {
    const data = await InvoiceHub.api("/api/payments");
    const body = document.getElementById("paymentsBody");
    body.innerHTML = data
      .map(
        (row) => `
        <tr>
          <td>${row.paymentDate}</td>
          <td>${row.invoiceNumber}</td>
          <td>${row.customerName}</td>
          <td>${row.method}</td>
          <td>${InvoiceHub.euro(row.amount)}</td>
        </tr>
      `,
      )
      .join("");
  }

  document.getElementById("recordPaymentBtn").addEventListener("click", async () => {
    const paymentMessage = document.getElementById("paymentMessage");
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
      await InvoiceHub.api("/api/payments", {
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
      await fillPaymentInvoiceOptions();
    } catch (error) {
      paymentMessage.textContent = error.message;
      paymentMessage.className = "error";
    }
  });

  async function bootstrap() {
    await Promise.all([fillPaymentInvoiceOptions(), loadPayments()]);
  }

  bootstrap();
})();
