(function () {
    function scorePassword(password) {
        var score = 0;
        if (password.length >= 8) score += 1;
        if (password.length >= 12) score += 1;
        if (/[a-z]/.test(password) && /[A-Z]/.test(password)) score += 1;
        if (/\d/.test(password)) score += 1;
        if (/[^A-Za-z0-9]/.test(password)) score += 1;
        return Math.min(score, 5);
    }

    function labelFor(score, password) {
        if (!password) return "Force du mot de passe";
        if (score <= 2) return "Mot de passe faible";
        if (score <= 4) return "Mot de passe moyen";
        return "Mot de passe fort";
    }

    function updateMeter(input, meter, fill, label) {
        var password = input.value || "";
        var score = scorePassword(password);
        var percent = password ? Math.max(12, score * 20) : 0;
        var state = score <= 2 ? "weak" : score <= 4 ? "medium" : "strong";
        var text = labelFor(score, password);

        meter.dataset.strength = password ? state : "empty";
        meter.setAttribute("aria-valuenow", String(percent));
        meter.setAttribute("aria-label", text);
        fill.style.width = percent + "%";
        label.textContent = text;
    }

    window.addEventListener("DOMContentLoaded", function () {
        var input = document.querySelector("[data-password-input]");
        var meter = document.querySelector("[data-password-meter]");
        var fill = document.querySelector("[data-password-fill]");
        var label = document.querySelector("[data-password-label]");

        if (!input || !meter || !fill || !label) {
            return;
        }

        updateMeter(input, meter, fill, label);
        input.addEventListener("input", function () {
            updateMeter(input, meter, fill, label);
        });
    });
}());
