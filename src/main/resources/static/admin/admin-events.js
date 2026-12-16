const form = document.getElementById("event-form");
const editId = new URLSearchParams(window.location.search).get("id");

form.addEventListener("submit", async (event) => {
  event.preventDefault();

  const message = document.getElementById("form-message");

  const data = Object.fromEntries(new FormData(form));

  if (!data.title.trim() || !data.date || !data.time || !data.location.trim()) {
    message.textContent = "Udfyld titel, dato, tidspunkt og sted.";
    return;
  }

  const url = editId ? `/api/concerts/${editId}` : "/api/concerts";
  const method = editId ? "PUT" : "POST";

  const response = await fetch(url, {
    method: method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });

  if (response.ok) {
    message.textContent = editId
      ? "Begivenheden er opdateret."
      : "Begivenheden er oprettet.";
    if (!editId) form.reset();
  } else if (response.status === 400) {
    message.textContent = "Tjek at alle felter er udfyldt rigtigt.";
  } else {
    message.textContent =
      "Noget gik galt. Prøv igen, eller kontakt en administrator.";
  }
});
async function loadConcert() {
  if (!editId) return;

  document.querySelector("h1").textContent = "Redigér begivenhed";
  form.querySelector("button[type=submit]").textContent = "Gem ændringer";
  document.title = "Redigér begivenhed";


  const response = await fetch("/api/concerts");
  if (!response.ok) return;

  const concerts = await response.json();
  const concert = concerts.find((c) => c.id == editId);
  if (!concert) return;

  for (const key of Object.keys(concert)) {
    if (form.elements[key]) {
      form.elements[key].value = concert[key] ?? "";
    }
  }
}

loadConcert();
