(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("admin", "Admin");

  const user = InvoiceHub.getUser();

  if (user.role !== "ROLE_ADMIN") {
      alert("Access Denied");
      location.href = "dashboard.html";
      return;
  }

  function showMessage(message, className) {
    const adminMessage = document.getElementById("adminMessage");
    adminMessage.textContent = message;
    adminMessage.className = className;
  }

  async function loadAdminUsers() {
    const user = InvoiceHub.getUser();

    if (user.role !== "ROLE_ADMIN") {
      document.getElementById("adminBody").innerHTML = '<tr><td colspan="5">Admin access only</td></tr>';
      return;
    }

    const data = await InvoiceHub.api("/api/admin/users");
    const body = document.getElementById("adminBody");

    if (!data.length) {
      body.innerHTML = '<tr><td colspan="5">No users found.</td></tr>';
      return;
    }

    body.innerHTML = data
      .map(
        (row) => `
        <tr>
          <td>${row.fullName}</td>
          <td>${row.email}</td>
          <td>
            <select onchange="changeUserRole(${row.id}, this.value)">
              <option value="ROLE_USER" ${row.role === "ROLE_USER" ? "selected" : ""}>ROLE_USER</option>
              <option value="ROLE_ADMIN" ${row.role === "ROLE_ADMIN" ? "selected" : ""}>ROLE_ADMIN</option>
            </select>
          </td>
          <td>${row.active ? "Active" : "Inactive"}</td>
          <td class="actions">
            <button type="button" onclick="toggleUser(${row.id})">${row.active ? "Disable" : "Enable"}</button>
            <button type="button" onclick="deleteUser(${row.id})">Delete</button>
          </td>
        </tr>
      `,
      )
      .join("");
  }

  window.toggleUser = async (id) => {
    try {
      await InvoiceHub.api(`/api/admin/users/${id}/toggle-active`, { method: "PUT" });
      showMessage("User status updated successfully.", "ok");
      await loadAdminUsers();
    } catch (error) {
      showMessage(error.message, "error");
    }
  };

  window.changeUserRole = async (id, role) => {
    try {
      await InvoiceHub.api(`/api/admin/users/${id}/role`, {
        method: "PUT",
        body: JSON.stringify({ role }),
      });
      showMessage("User role updated successfully.", "ok");
      await loadAdminUsers();
    } catch (error) {
      showMessage(error.message, "error");
      await loadAdminUsers();
    }
  };

  window.deleteUser = async (id) => {
    if (!confirm("Delete this user?")) {
      return;
    }

    try {
      await InvoiceHub.api(`/api/admin/users/${id}`, { method: "DELETE" });
      showMessage("User deleted successfully.", "ok");
      await loadAdminUsers();
    } catch (error) {
      showMessage(error.message, "error");
    }
  };

  loadAdminUsers();
})();
