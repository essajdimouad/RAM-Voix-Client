(function () {
    window.addEventListener("DOMContentLoaded", function () {
        var menu = document.querySelector("[data-notification-menu]");
        var button = document.querySelector("[data-notification-toggle]");
        var dropdown = document.querySelector("[data-notification-dropdown]");

        if (!menu || !button || !dropdown) {
            return;
        }

        function closeMenu() {
            menu.classList.remove("is-open");
            button.setAttribute("aria-expanded", "false");
            dropdown.hidden = true;
        }

        function toggleMenu() {
            var isOpen = menu.classList.toggle("is-open");
            button.setAttribute("aria-expanded", String(isOpen));
            dropdown.hidden = !isOpen;
        }

        button.addEventListener("click", function (event) {
            event.preventDefault();
            toggleMenu();
        });

        document.addEventListener("click", function (event) {
            if (!menu.contains(event.target)) {
                closeMenu();
            }
        });

        document.addEventListener("keydown", function (event) {
            if (event.key === "Escape") {
                closeMenu();
                button.focus();
            }
        });
    });
}());
