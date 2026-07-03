(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("customers", "Customers");

  let customers = [];

  function customerPayload() {
    return {
      name: document.getElementById("customerName").value.trim(),
      email: document.getElementById("customerEmail").value.trim(),
      vatNumber: document.getElementById("customerVatNumber").value.trim(),
      country: document.getElementById("customerCountry").value.trim(),
      city: document.getElementById("customerCity").value.trim(),
      vatRate: Number(document.getElementById("customerVatRate").value),
    };
  }

  function validateCustomer(payload) {
    if (!payload.name || !payload.email || !payload.vatNumber || !payload.country || !payload.city) {
      return "Complete all customer fields.";
    }

    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(payload.email)) {
      return "Enter a valid email address.";
    }

    if (Number.isNaN(payload.vatRate) || payload.vatRate < 0 || payload.vatRate > 100) {
      return "VAT rate must be between 0 and 100.";
    }

    return "";
  }

  function showMessage(message, className) {
    const customerMessage = document.getElementById("customerMessage");
    customerMessage.textContent = message;
    customerMessage.className = className;
  }

  function resetForm() {
    document.getElementById("customerForm").reset();
    document.getElementById("customerId").value = "";
    document.getElementById("saveCustomerBtn").textContent = "Create Customer";
    document.getElementById("cancelCustomerEditBtn").className = "btn-primary secondary hidden";
  }

  async function loadCustomers() {
    const search = document.getElementById("customerSearch").value.trim();
    const path = search ? `/api/customers?search=${encodeURIComponent(search)}` : "/api/customers";
    customers = await InvoiceHub.api(path);
    const body = document.getElementById("customersBody");

    if (!customers.length) {
      body.innerHTML = '<tr><td colspan="7">No customers found.</td></tr>';
      return;
    }

    body.innerHTML = customers
      .map(
        (row) => `
        <tr>
          <td>${row.name}</td>
          <td>${row.email}</td>
          <td>${row.vatNumber}</td>
          <td>${row.country}</td>
          <td>${row.city}</td>
          <td>${row.vatRate}%</td>
          <td class="actions">
            <button type="button" onclick="editCustomer(${row.id})">Edit</button>
            <button type="button" onclick="deleteCustomer(${row.id})">Delete</button>
          </td>
        </tr>
      `,
      )
      .join("");
  }

  document.getElementById("customerForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    showMessage("", "hidden");

    const payload = customerPayload();
    const validationError = validateCustomer(payload);

    if (validationError) {
      showMessage(validationError, "error");
      return;
    }

    const id = document.getElementById("customerId").value;
    const path = id ? `/api/customers/${id}` : "/api/customers";
    const method = id ? "PUT" : "POST";

    try {
      await InvoiceHub.api(path, {
        method,
        body: JSON.stringify(payload),
      });

      resetForm();
      showMessage(id ? "Customer updated successfully." : "Customer created successfully.", "ok");
      await loadCustomers();
    } catch (error) {
      showMessage(error.message, "error");
    }
  });

  document.getElementById("searchCustomersBtn").addEventListener("click", loadCustomers);
  document.getElementById("customerSearch").addEventListener("input", loadCustomers);
  document.getElementById("clearCustomerSearchBtn").addEventListener("click", async () => {
    document.getElementById("customerSearch").value = "";
    await loadCustomers();
  });
  document.getElementById("cancelCustomerEditBtn").addEventListener("click", () => {
    resetForm();
    showMessage("", "hidden");
  });

  window.editCustomer = (id) => {
    const customer = customers.find((row) => row.id === id);

    if (!customer) {
      showMessage("Customer not found in the current table.", "error");
      return;
    }

    document.getElementById("customerId").value = customer.id;
    document.getElementById("customerName").value = customer.name;
    document.getElementById("customerEmail").value = customer.email;
    document.getElementById("customerVatNumber").value = customer.vatNumber;
    document.getElementById("customerCountry").value = customer.country;
    document.getElementById("customerCity").value = customer.city;
    document.getElementById("customerVatRate").value = customer.vatRate;
    document.getElementById("saveCustomerBtn").textContent = "Update Customer";
    document.getElementById("cancelCustomerEditBtn").className = "btn-primary secondary";
    showMessage("", "hidden");
  };

  window.deleteCustomer = async (id) => {
    if (!confirm("Delete this customer?")) {
      return;
    }

    try {
      await InvoiceHub.api(`/api/customers/${id}`, { method: "DELETE" });
      resetForm();
      showMessage("Customer deleted successfully.", "ok");
      await loadCustomers();
    } catch (error) {
      showMessage(error.message, "error");
    }
  };

  loadCustomers();
})();
