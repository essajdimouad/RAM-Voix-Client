document.addEventListener("DOMContentLoaded", () => {
    const searchInput = document.querySelector("[data-dashboard-search]");
    const scopes = Array.from(document.querySelectorAll("[data-search-scope]"));

    if (!searchInput || scopes.length === 0) {
        return;
    }

    const normalize = (value) =>
        value
            .toLowerCase()
            .normalize("NFD")
            .replace(/[\u0300-\u036f]/g, "")
            .trim();

    const filterIdeas = () => {
        const query = normalize(searchInput.value);

        scopes.forEach((scope) => {
            const cards = Array.from(scope.querySelectorAll("[data-search-card]"));
            const emptyState = scope.querySelector("[data-search-empty]");
            let visibleCount = 0;

            cards.forEach((card) => {
                const matches = query === "" || normalize(card.textContent).includes(query);
                card.hidden = !matches;

                if (matches) {
                    visibleCount += 1;
                }
            });

            if (emptyState) {
                emptyState.hidden = query === "" || visibleCount > 0 || cards.length === 0;
            }
        });
    };

    searchInput.addEventListener("input", filterIdeas);
});
