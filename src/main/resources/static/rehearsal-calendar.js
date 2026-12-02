
const API_URL = "/api/concerts/rehearsals/upcoming";

const calendarMessage = document.getElementById("calendar-message");
const rehearsalList = document.getElementById("rehearsal-list");

async function loadRehearsals() {
    try {
        const response = await fetch(API_URL, {
            method: "GET",
            credentials: "same-origin",
            headers: {
                "Accept": "application/json"
            }
        });

        if (response.status === 401 || response.status === 403) {
            calendarMessage.textContent =
                "Du skal være logget ind for at se øvekalenderen.";
            return;
        }

        if (!response.ok) {
            throw new Error("Kunne ikke hente øvedage.");
        }


        const contentType = response.headers.get("content-type");

        if (!contentType || !contentType.includes("application/json")) {
            calendarMessage.textContent =
                "Du skal være logget ind for at se øvekalenderen.";
            return;
        }

        const rehearsals = await response.json();
        rehearsalList.innerHTML = "";

        calendarMessage.textContent = "";

        if (rehearsals.length === 0) {
            calendarMessage.textContent =
                "Der er ingen kommende øvedage.";
            return;
        }

        rehearsals.forEach(rehearsal => {
            const card = document.createElement("article");
            card.classList.add("rehearsal-card");

            const title = document.createElement("h3");
            title.textContent = rehearsal.title;

            const date = document.createElement("p");
            date.textContent =
                `Dato: ${formatDate(rehearsal.date)}`;

            const time = document.createElement("p");
            time.textContent =
                `Tidspunkt: ${rehearsal.time}`;

            const location = document.createElement("p");
            location.textContent =
                `Sted: ${rehearsal.location}`;

            const memberInfoTitle = document.createElement("h4");
            memberInfoTitle.textContent = "Medlemsinformation";

            const memberInfo = document.createElement("p");
            memberInfo.textContent =
                rehearsal.memberInfo || "Ingen yderligere information.";

            card.append(
                title,
                date,
                time,
                location,
                memberInfoTitle,
                memberInfo
            );

            rehearsalList.appendChild(card);
        });

    } catch (error) {
        console.error(error);

        calendarMessage.textContent =
            "Der opstod en fejl ved hentning af øvekalenderen.";
    }
}

function formatDate(dateString) {
    const [year, month, day] = dateString.split("-").map(Number);

    return new Intl.DateTimeFormat("da-DK", {
        day: "numeric",
        month: "long",
        year: "numeric"
    }).format(new Date(year, month - 1, day));
}

loadRehearsals();
