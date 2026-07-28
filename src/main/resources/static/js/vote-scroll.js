(function () {
    var storageKey = "ramVoixClient.voteScrollY";

    function restoreScrollPosition() {
        var savedPosition = sessionStorage.getItem(storageKey);
        if (!savedPosition) {
            return;
        }

        var scrollY = Number(savedPosition);
        sessionStorage.removeItem(storageKey);
        if (Number.isFinite(scrollY) && scrollY >= 0) {
            window.scrollTo({ top: scrollY, left: 0, behavior: "instant" });
        }
    }

    function rememberScrollPosition(event) {
        var form = event.target;
        if (form && form.classList.contains("vote-box")) {
            sessionStorage.setItem(storageKey, String(window.scrollY || 0));
        }
    }

    window.addEventListener("DOMContentLoaded", restoreScrollPosition);
    document.addEventListener("submit", rememberScrollPosition);
}());
