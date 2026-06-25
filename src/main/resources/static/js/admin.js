(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("admin", "Admin");

  async function loadAdminUsers() {
    const user = InvoiceHub.getUser();

    if (user.role !== "ROLE_ADMIN") {
      document.getElementById("adminBody").innerHTML = '<tr><td colspan="5">Admin access only</td></tr>';
      return;
    }

    const data = await InvoiceHub.api("/api/admin/users");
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

  window.toggleUser = async (id) => {
    await InvoiceHub.api(`/api/admin/users/${id}/toggle-active`, { method: "PUT" });
    await loadAdminUsers();
  };

  window.deleteUser = async (id) => {
    await InvoiceHub.api(`/api/admin/users/${id}`, { method: "DELETE" });
    await loadAdminUsers();
  };

  loadAdminUsers();
})();
