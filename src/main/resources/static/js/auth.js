(function () {
  function bindAuthForm(formId, endpoint, successRedirect, payloadFactory, errorMessage) {
    const form = document.getElementById(formId);
    const msg = document.getElementById("msg");

    if (!form) {
      return;
    }

    form.addEventListener("submit", async (event) => {
      event.preventDefault();
      msg.classList.add("hidden");

      try {
        const res = await fetch(endpoint, {
          method: "POST",
          headers: { "Content-Type": "application/json" },
          body: JSON.stringify(payloadFactory()),
        });

        if (!res.ok) {
          throw new Error(errorMessage);
        }

        const data = await res.json();
        localStorage.setItem("invoicehub.token", data.token);
        localStorage.setItem("invoicehub.user", JSON.stringify(data));
        location.href = successRedirect;
      } catch (error) {
        msg.textContent = error.message;
        msg.classList.remove("hidden");
      }
    });
  }

  bindAuthForm(
    "loginForm",
    "/api/auth/login",
    "dashboard.html",
    () => ({
      email: document.getElementById("email").value.trim(),
      password: document.getElementById("password").value,
    }),
    "Invalid email or password",
  );

  bindAuthForm(
    "registerForm",
    "/api/auth/register",
    "dashboard.html",
    () => ({
      fullName: document.getElementById("fullName").value.trim(),
      email: document.getElementById("email").value.trim(),
      password: document.getElementById("password").value,
    }),
    "Registration failed. Check data and try again.",
  );
})();
