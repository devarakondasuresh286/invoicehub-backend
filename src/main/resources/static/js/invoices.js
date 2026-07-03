(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("invoices", "Invoices");

  let invoices = [];

  function today() {
    return new Date().toISOString().slice(0, 10);
  }

  function invoicePayload() {
    return {
      customerId: Number(document.getElementById("invoiceCustomer").value),
      issueDate: document.getElementById("invoiceIssueDate").value,
      dueDate: document.getElementById("invoiceDueDate").value,
      subTotal: Number(document.getElementById("invoiceSubTotal").value),
      notes: document.getElementById("invoiceNotes").value.trim(),
    };
  }

  function validateInvoice(payload) {
    if (!payload.customerId || !payload.issueDate || !payload.dueDate) {
      return "Select a customer and both invoice dates.";
    }

    if (payload.dueDate < payload.issueDate) {
      return "Due date cannot be before issue date.";
    }

    if (Number.isNaN(payload.subTotal) || payload.subTotal < 0) {
      return "Subtotal must be zero or greater.";
    }

    return "";
  }

  function showMessage(message, className) {
    const invoiceMessage = document.getElementById("invoiceMessage");
    invoiceMessage.textContent = message;
    invoiceMessage.className = className;
  }

  function resetForm() {
    document.getElementById("invoiceForm").reset();
    document.getElementById("invoiceId").value = "";
    document.getElementById("invoiceIssueDate").value = today();
    document.getElementById("saveInvoiceBtn").textContent = "Create Invoice";
    document.getElementById("cancelInvoiceEditBtn").className = "btn-primary secondary hidden";
  }

  async function fillCustomers() {
    const customers = await InvoiceHub.api("/api/customers");
    const select = document.getElementById("invoiceCustomer");

    if (!customers.length) {
      select.innerHTML = '<option value="">No customers available</option>';
      return;
    }

    select.innerHTML = customers.map((customer) => `<option value="${customer.id}">${customer.name}</option>`).join("");
  }

  async function loadInvoices() {
    const status = document.getElementById("invoiceStatusFilter").value;
    const path = status === "ALL" ? "/api/invoices" : `/api/invoices/status/${status}`;
    invoices = await InvoiceHub.api(path);
    const body = document.getElementById("invoicesBody");

    if (!invoices.length) {
      body.innerHTML = '<tr><td colspan="8">No invoices found.</td></tr>';
      return;
    }

    body.innerHTML = invoices
      .map(
        (row) => `
        <tr>
          <td>${row.invoiceNumber}</td>
          <td>${row.customerName}</td>
          <td>${row.issueDate}</td>
          <td>${row.dueDate}</td>
          <td>${InvoiceHub.euro(row.totalAmount)}</td>
          <td>${InvoiceHub.euro(row.vatAmount)}</td>
          <td>
            <select onchange="changeInvoiceStatus(${row.id}, this.value)">
              <option value="PAID" ${row.status === "PAID" ? "selected" : ""}>Paid</option>
              <option value="PENDING" ${row.status === "PENDING" ? "selected" : ""}>Pending</option>
              <option value="OVERDUE" ${row.status === "OVERDUE" ? "selected" : ""}>Overdue</option>
            </select>
          </td>
          <td class="actions">
            <button type="button" onclick="downloadInvoicePdf(${row.id})">Download PDF</button>
            <button type="button" onclick="editInvoice(${row.id})">Edit</button>
            <button type="button" onclick="deleteInvoice(${row.id})">Delete</button>
          </td>
        </tr>
      `,
      )
      .join("");
  }

  document.getElementById("invoiceForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    showMessage("", "hidden");

    const payload = invoicePayload();
    const validationError = validateInvoice(payload);

    if (validationError) {
      showMessage(validationError, "error");
      return;
    }

    const id = document.getElementById("invoiceId").value;
    const path = id ? `/api/invoices/${id}` : "/api/invoices";
    const method = id ? "PUT" : "POST";

    try {
      await InvoiceHub.api(path, {
        method,
        body: JSON.stringify(payload),
      });

      resetForm();
      showMessage(id ? "Invoice updated successfully." : "Invoice created successfully.", "ok");
      await loadInvoices();
    } catch (error) {
      showMessage(error.message, "error");
    }
  });

  document.getElementById("refreshInvoicesBtn").addEventListener("click", loadInvoices);
  document.getElementById("invoiceStatusFilter").addEventListener("change", loadInvoices);
  document.getElementById("cancelInvoiceEditBtn").addEventListener("click", () => {
    resetForm();
    showMessage("", "hidden");
  });

  window.editInvoice = (id) => {
    const invoice = invoices.find((row) => row.id === id);

    if (!invoice) {
      showMessage("Invoice not found in the current table.", "error");
      return;
    }

    document.getElementById("invoiceId").value = invoice.id;
    document.getElementById("invoiceCustomer").value = invoice.customerId;
    document.getElementById("invoiceIssueDate").value = invoice.issueDate;
    document.getElementById("invoiceDueDate").value = invoice.dueDate;
    document.getElementById("invoiceSubTotal").value = invoice.subTotal;
    document.getElementById("invoiceNotes").value = invoice.notes || "";
    document.getElementById("saveInvoiceBtn").textContent = "Update Invoice";
    document.getElementById("cancelInvoiceEditBtn").className = "btn-primary secondary";
    showMessage("", "hidden");
  };

  window.deleteInvoice = async (id) => {
    if (!confirm("Delete this invoice?")) {
      return;
    }

    try {
      await InvoiceHub.api(`/api/invoices/${id}`, { method: "DELETE" });
      resetForm();
      showMessage("Invoice deleted successfully.", "ok");
      await loadInvoices();
    } catch (error) {
      showMessage(error.message, "error");
    }
  };

  window.changeInvoiceStatus = async (id, status) => {
    try {
      await InvoiceHub.api(`/api/invoices/${id}/status`, {
        method: "PUT",
        body: JSON.stringify({ status }),
      });

      showMessage("Invoice status updated successfully.", "ok");
      await loadInvoices();
    } catch (error) {
      showMessage(error.message, "error");
      await loadInvoices();
    }
  };

  window.downloadInvoicePdf = async (id) => {
    const invoice = invoices.find((row) => row.id === id);

    try {
      const response = await fetch(`/api/invoices/${id}/pdf`, {
        headers: {
          Authorization: `Bearer ${InvoiceHub.getToken()}`,
        },
      });

      if (response.status === 401 || response.status === 403) {
        InvoiceHub.clearSession();
        location.href = "login.html";
        return;
      }

      if (!response.ok) {
        const error = await response.json().catch(() => null);
        throw new Error(error && error.message ? error.message : "Unable to download invoice PDF.");
      }

      const blob = await response.blob();
      const url = URL.createObjectURL(blob);
      const anchor = document.createElement("a");
      anchor.href = url;
      anchor.download = `${invoice ? invoice.invoiceNumber : "invoice"}.pdf`;
      document.body.appendChild(anchor);
      anchor.click();
      anchor.remove();
      URL.revokeObjectURL(url);
      showMessage("Invoice PDF downloaded successfully.", "ok");
    } catch (error) {
      showMessage(error.message, "error");
    }
  };

  async function bootstrap() {
    await fillCustomers();
    resetForm();
    await loadInvoices();
  }

  bootstrap();
})();
