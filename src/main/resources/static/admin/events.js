const table = document.getElementById("events-table");
const message = document.getElementById("list-message");

function addRow(cells) {
  const row = table.insertRow();
  for (const cell of cells) {
    row.insertCell().append(cell);
  }
}

async function loadEvents() {
  const response = await fetch("/api/concerts");
  if (!response.ok) {
    message.textContent = "Kunne ikke hente begivenheder.";
    return;
  }

  const concerts = await response.json();
  if (concerts.length === 0) {
    message.textContent = "Der er ingen begivenheder endnu.";
    return;
  }

  addRow(["Titel", "Dato", "Tid", "Sted", "Type", "", ""]);

  for (const c of concerts) {
    const link = document.createElement("a");
    link.href = `/admin/admin-events.html?id=${c.id}`;
    link.textContent = "Redigér";

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.textContent = "Slet";
    deleteButton.addEventListener("click", () => deleteEvent(c.id, c.title));

    const type = c.concertType === "CONCERT" ? "Koncert" : "Øvedag";
    addRow([c.title, c.date, c.time.slice(0, 5), c.location, type, link, deleteButton]);
  }
}

async function deleteEvent(id, title) {
  if (!confirm(`Slet begivenheden "${title}"?`)) return;

  const response = await fetch(`/api/concerts/${id}`, { method: "DELETE" });
  if (response.status === 204) {
    location.reload();
  } else {
    message.textContent = "Kunne ikke slette begivenheden.";
  }
}

loadEvents();
