async function loadPartial(selector, url) {
  const target = document.querySelector(selector);
  if (!target) return;

  const response = await fetch(url);

  if (response.ok) {
    target.innerHTML = await response.text();
  }
}

async function showMemberLink() {
  const response = await fetch("/me");
  if (!response.ok) return;
  const link = document.getElementById("member-link");
  if (link) link.hidden = false;
}

async function loadLayout() {
  await Promise.all([
    loadPartial("#site-header", "/generative/header.html"),
    loadPartial("#site-footer", "/generative/footer.html"),
  ]);

  await showMemberLink();

  // Opdater login-linket, når headeren er indlæst
  if (typeof initAuthLink === "function") {
    await initAuthLink();
  }
}

loadLayout();