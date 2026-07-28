document.addEventListener("DOMContentLoaded", () => {
    const passwordInput = document.querySelector("[data-login-password]");
    const toggle = document.querySelector("[data-toggle-password]");

    if (!passwordInput || !toggle) {
        return;
    }

    toggle.addEventListener("change", () => {
        passwordInput.type = toggle.checked ? "text" : "password";
    });
});
