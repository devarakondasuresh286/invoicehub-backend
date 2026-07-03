(function () {
  const tokenKey = "invoicehub.token";
  const userKey = "invoicehub.user";
  const pages = [
    { key: "dashboard", label: "Dashboard", href: "dashboard.html" },
    { key: "invoices", label: "Invoices", href: "invoices.html" },
    { key: "customers", label: "Customers", href: "customers.html" },
    { key: "payments", label: "Payments", href: "payments.html" },
    { key: "reports", label: "Reports", href: "reports.html" },
  ];

  function getToken() {
    return localStorage.getItem(tokenKey);
  }

  function getUser() {
    try {
      return JSON.parse(localStorage.getItem(userKey) || "{}");
    } catch {
      return {};
    }
  }

  function clearSession() {
    localStorage.removeItem(tokenKey);
    localStorage.removeItem(userKey);
  }

  function requireAuth() {
    if (!getToken()) {
      location.href = "login.html";
      return false;
    }

    return true;
  }

  function logout() {
    clearSession();
    location.href = "login.html";
  }

  function roleLabel(role) {
    return role ? role.replace("ROLE_", "") : "-";
  }

  function euro(value) {
    return new Intl.NumberFormat("en-IE", { style: "currency", currency: "EUR" }).format(value || 0);
  }

  function statusPill(status) {
    return `<span class="pill ${status}">${status}</span>`;
  }

  async function api(path, options = {}) {
    const res = await fetch(path, {
      ...options,
      headers: {
        "Content-Type": "application/json",
        Authorization: `Bearer ${getToken()}`,
        ...(options.headers || {}),
      },
    });

    if (res.status === 401 || res.status === 403) {
      clearSession();
      location.href = "login.html";
      return;
    }

    if (!res.ok) {
      const text = await res.text();
      let parsed = null;
      try {
        parsed = JSON.parse(text);
      } catch {
        parsed = null;
      }

      if (parsed) {
        if (parsed.message) {
          throw new Error(parsed.message);
        }
        if (parsed.errors) {
          throw new Error(Object.values(parsed.errors).join(" "));
        }
      }

      throw new Error(text || "Request failed");
    }

    const type = res.headers.get("content-type") || "";
    if (!type.includes("application/json")) {
      return res.text();
    }

    return res.json();
  }

  function renderShell(pageKey, title) {
    const root = document.getElementById("appRoot");
    const template = document.getElementById("pageTemplate");

    if (!root || !template) {
      return;
    }

    const user = getUser();

const menuPages = [...pages];

if (user.role === "ROLE_ADMIN") {
  menuPages.push({
    key: "admin",
    label: "Admin",
    href: "admin.html",
  });
}

const activeTitle = title || pageKey.charAt(0).toUpperCase() + pageKey.slice(1);

    root.innerHTML = `
      <div class="layout">
        <aside class="sidebar">
          <div class="logo">InvoiceHub</div>
          <nav class="menu" aria-label="Primary">
  ${menuPages
    .map(
      (page) => `
      <a href="${page.href}" class="${page.key === pageKey ? "active" : ""}" aria-current="${page.key === pageKey ? "page" : "false"}">${page.label}</a>
    `,
    )
    .join("")}
</nav>
          <div class="user-box">
            <div id="userName"></div>
            <small id="userRole"></small>
            <div class="logout-wrap">
              <button id="logoutBtn" class="btn-primary" style="width: 100%; height: 44px; font-size: 0.95rem">Logout</button>
            </div>
          </div>
        </aside>

        <main class="main">
          <div class="topbar">
            <h2 id="sectionTitle"></h2>
            <small id="today"></small>
          </div>
          <div id="pageMount"></div>
        </main>
      </div>
    `;

    root.querySelector("#userName").textContent = user.fullName || "Unknown User";
    root.querySelector("#userRole").textContent = roleLabel(user.role);
    root.querySelector("#sectionTitle").textContent = activeTitle;
    root.querySelector("#today").textContent = new Date().toLocaleDateString("en-US", {
      year: "numeric",
      month: "long",
      day: "numeric",
    });
    root.querySelector("#logoutBtn").addEventListener("click", logout);

    const mount = root.querySelector("#pageMount");
    mount.appendChild(template.content.cloneNode(true));
    document.title = `InvoiceHub - ${activeTitle}`;
  }

  window.InvoiceHub = {
    api,
    clearSession,
    euro,
    getToken,
    getUser,
    logout,
    requireAuth,
    renderShell,
    roleLabel,
    statusPill,
  };
})();
