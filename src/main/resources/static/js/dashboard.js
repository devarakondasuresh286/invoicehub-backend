(function () {
  const InvoiceHub = window.InvoiceHub;

  if (!InvoiceHub.requireAuth()) {
    return;
  }

  InvoiceHub.renderShell("dashboard", "Dashboard");

  const charts = {};

  async function loadDashboard() {
    const data = await InvoiceHub.api("/api/reports/dashboard");
    const cards = document.getElementById("dashboardCards");
    cards.innerHTML = `
      <article class="stat-card"><h4>Total Revenue</h4><div class="value">${InvoiceHub.euro(data.totalRevenue)}</div></article>
      <article class="stat-card"><h4>Paid</h4><div class="value">${InvoiceHub.euro(data.paidAmount)}</div></article>
      <article class="stat-card"><h4>Pending</h4><div class="value">${InvoiceHub.euro(data.pendingAmount)}</div></article>
      <article class="stat-card"><h4>Overdue</h4><div class="value">${InvoiceHub.euro(data.overdueAmount)}</div></article>
      <article class="stat-card"><h4>VAT Collected</h4><div class="value">${InvoiceHub.euro(data.totalVatCollected)}</div></article>
    `;

    const body = document.getElementById("recentInvoicesBody");
    body.innerHTML = (data.recentInvoices || [])
      .map(
        (row) => `
        <tr>
          <td>${row.invoiceNumber}</td>
          <td>${row.customerName}</td>
          <td>${row.issueDate}</td>
          <td>${row.dueDate}</td>
          <td>${InvoiceHub.euro(row.totalAmount)}</td>
          <td>${InvoiceHub.statusPill(row.status)}</td>
        </tr>
      `,
      )
      .join("");
  }

  function chartOptions(yTitle, currency) {
    return {
      responsive: true,
      maintainAspectRatio: false,
      plugins: {
        legend: {
          labels: {
            color: "#0f1f3a",
            usePointStyle: true,
            boxWidth: 8,
          },
        },
        tooltip: {
          callbacks: {
            label(context) {
              const label = context.dataset.label ? `${context.dataset.label}: ` : "";
              return `${label}${currency ? InvoiceHub.euro(context.parsed.y || 0) : context.parsed.y ?? context.parsed}`;
            },
          },
        },
      },
      scales: {
        x: {
          grid: {
            display: false,
          },
          ticks: {
            color: "#5f728f",
          },
        },
        y: {
          beginAtZero: true,
          grid: {
            color: "#e1e7f1",
          },
          ticks: {
            color: "#5f728f",
            precision: 0,
            callback(value) {
              return currency ? InvoiceHub.euro(value) : value;
            },
          },
          title: {
            display: true,
            text: yTitle,
            color: "#5f728f",
          },
        },
      },
    };
  }

  function setChartMessage(id, message, visible) {
    const element = document.getElementById(id);
    if (!element) {
      return;
    }

    element.textContent = message;
    element.classList.toggle("hidden", !visible);
  }

  function hasValues(rows, key) {
    return Array.isArray(rows) && rows.some((row) => Number(row[key] || 0) > 0);
  }

  function renderChart(name, canvasId, config) {
    const canvas = document.getElementById(canvasId);
    if (!canvas || !window.Chart) {
      return;
    }

    if (charts[name]) {
      charts[name].destroy();
    }

    charts[name] = new Chart(canvas, config);
  }

  function lastTwelveMonths() {
    const months = [];
    const now = new Date();

    for (let i = 11; i >= 0; i--) {
      const date = new Date(now.getFullYear(), now.getMonth() - i, 1);
      months.push(`${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, "0")}`);
    }

    return months;
  }

  function fallbackCustomerGrowth(customers, months) {
    const values = Object.fromEntries(months.map((month) => [month, 0]));

    customers.forEach((customer) => {
      if (!customer.createdAt) {
        return;
      }

      const month = String(customer.createdAt).slice(0, 7);
      if (Object.prototype.hasOwnProperty.call(values, month)) {
        values[month] += 1;
      }
    });

    return months.map((month) => ({ month, value: values[month] }));
  }

  async function loadFallbackChartData() {
    const months = lastTwelveMonths();
    const [monthlyRows, invoices, customers] = await Promise.all([
      InvoiceHub.api("/api/reports/monthly"),
      InvoiceHub.api("/api/invoices"),
      InvoiceHub.api("/api/customers"),
    ]);

    const revenueByMonth = Object.fromEntries(months.map((month) => [month, 0]));
    (monthlyRows || []).forEach((row) => {
      if (Object.prototype.hasOwnProperty.call(revenueByMonth, row.month)) {
        revenueByMonth[row.month] = Number(row.revenue || 0);
      }
    });

    const statusCounts = { PAID: 0, PENDING: 0, OVERDUE: 0 };
    (invoices || []).forEach((invoice) => {
      if (Object.prototype.hasOwnProperty.call(statusCounts, invoice.status)) {
        statusCounts[invoice.status] += 1;
      }
    });

    return {
      monthlyRevenue: months.map((month) => ({ month, value: revenueByMonth[month] })),
      invoiceStatus: Object.entries(statusCounts).map(([status, count]) => ({ status, count })),
      customerGrowth: fallbackCustomerGrowth(customers || [], months),
      customerGrowthLimited: !(customers || []).some((customer) => customer.createdAt),
    };
  }

  function renderDashboardCharts(data) {
    const monthlyRevenue = Array.isArray(data.monthlyRevenue) ? data.monthlyRevenue : [];
    const invoiceStatus = Array.isArray(data.invoiceStatus) ? data.invoiceStatus : [];
    const customerGrowth = Array.isArray(data.customerGrowth) ? data.customerGrowth : [];

    const revenueLabels = monthlyRevenue.map((row) => row.month);
    const revenueValues = monthlyRevenue.map((row) => Number(row.value || 0));
    setChartMessage("monthlyRevenueMessage", "No invoice revenue found for the last 12 months.", !hasValues(monthlyRevenue, "value"));
    renderChart("monthlyRevenue", "monthlyRevenueChart", {
      type: "bar",
      data: {
        labels: revenueLabels,
        datasets: [
          {
            label: "Revenue",
            data: revenueValues,
            backgroundColor: "#2f67da",
            borderRadius: 6,
            maxBarThickness: 42,
          },
        ],
      },
      options: chartOptions("Revenue (EUR)", true),
    });

    const statusLabels = invoiceStatus.map((row) => row.status);
    const statusValues = invoiceStatus.map((row) => Number(row.count || 0));
    setChartMessage("invoiceStatusMessage", "No invoices found yet.", !hasValues(invoiceStatus, "count"));
    renderChart("invoiceStatus", "invoiceStatusChart", {
      type: "pie",
      data: {
        labels: statusLabels,
        datasets: [
          {
            label: "Invoices",
            data: statusValues,
            backgroundColor: ["#1ea357", "#b07a0c", "#d23b3b"],
            borderColor: "#ffffff",
            borderWidth: 2,
          },
        ],
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: {
            position: "bottom",
            labels: {
              color: "#0f1f3a",
              usePointStyle: true,
              boxWidth: 8,
            },
          },
        },
      },
    });

    const growthLabels = customerGrowth.map((row) => row.month);
    const growthValues = customerGrowth.map((row) => Number(row.value || 0));
    const growthMessage = data.customerGrowthLimited
      ? "Restart the backend to use customer creation dates for this chart."
      : "No customer registrations found for the last 12 months.";
    setChartMessage("customerGrowthMessage", growthMessage, data.customerGrowthLimited || !hasValues(customerGrowth, "value"));
    renderChart("customerGrowth", "customerGrowthChart", {
      type: "line",
      data: {
        labels: growthLabels,
        datasets: [
          {
            label: "Customers",
            data: growthValues,
            borderColor: "#1ea357",
            backgroundColor: "rgba(30, 163, 87, 0.14)",
            borderWidth: 3,
            pointBackgroundColor: "#1ea357",
            pointRadius: 4,
            fill: true,
            tension: 0.3,
          },
        ],
      },
      options: chartOptions("Customers", false),
    });
  }

  async function loadCharts() {
    if (!window.Chart) {
      setChartMessage("monthlyRevenueMessage", "Chart library could not be loaded. Please check your connection and refresh.", true);
      setChartMessage("invoiceStatusMessage", "Chart library could not be loaded. Please check your connection and refresh.", true);
      setChartMessage("customerGrowthMessage", "Chart library could not be loaded. Please check your connection and refresh.", true);
      return;
    }

    try {
      renderDashboardCharts(await InvoiceHub.api("/api/reports/dashboard/charts"));
    } catch (error) {
      try {
        renderDashboardCharts(await loadFallbackChartData());
      } catch (fallbackError) {
        const message = fallbackError.message || error.message || "Unable to load chart data.";
        setChartMessage("monthlyRevenueMessage", message, true);
        setChartMessage("invoiceStatusMessage", message, true);
        setChartMessage("customerGrowthMessage", message, true);
      }
    }
  }

  Promise.all([loadDashboard(), loadCharts()]);
})();
