const form = document.getElementById("event-form");

form.addEventListener("submit", async (event) => {
  event.preventDefault();

  const message = document.getElementById("form-message");

  const data = Object.fromEntries(new FormData(form));

  if (!data.title.trim() || !data.date || !data.time || !data.location.trim()) {
    message.textContent = "Udfyld titel, dato, tidspunkt og sted.";
    return;
  } 

  const response = await fetch("/api/concerts", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });

  if (response.status === 201) {
    message.textContent = "Begivenheden er oprettet.";
    form.reset();
  } else if (response.status === 400) {
    message.textContent = "Tjek at alle felter er udfyldt rigtigt.";
  } else {
    message.textContent =
      "Noget gik galt. Prøv igen, eller kontakt en administrator.";
  }
});
