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
  const memberlink = document.getElementById("member-link");
  const adminLink = document.getElementById("admin-link");
  if (memberlink) memberlink.hidden = false;
  if (adminLink) adminLink.hidden = false;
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

function updateHeader() {
  const header = document.getElementById("site-header");

  if (!header) return;

  header.classList.toggle("scrolled", window.scrollY > 50);
}

window.addEventListener("scroll", updateHeader);
updateHeader();

loadLayout();