async function loadPartial(selector, url) {
    const target = document.querySelector(selector);
    if (!target) return;

    const response = await fetch(url);

    if (response.ok) {
        target.innerHTML = await response.text();
    }
}

async function loadLayout() {
    await Promise.all([
        loadPartial("#site-header", "/generative/header.html"),
        loadPartial("#site-footer", "/generative/footer.html")
    ]);

    // Opdater login-linket, når headeren er indlæst
    if (typeof updateAuthLink === "function") {
        await updateAuthLink();
    }
}

loadLayout();
