const API_URL = "/api/concerts/upcoming";

const concertMessage = document.getElementById("concert-message");
const concertList = document.getElementById("concert-list");

async function loadConcerts() {
    try {
        const response = await fetch(API_URL, {
            method: "GET",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("Kunne ikke hente koncerter.");
        }

        const concerts = await response.json();

        concertList.innerHTML = "";
        concertMessage.textContent = "";

        if (concerts.length === 0) {
            concertMessage.textContent =
                "Der er ingen kommende koncerter.";
            return;
        }

        concerts.forEach(concert => {
            const card = document.createElement("article");
            card.classList.add("concert-card");

            const title = document.createElement("h3");
            title.textContent = concert.title;

            const date = document.createElement("p");
            date.textContent =
                `Dato: ${formatDate(concert.date)}`;

            const time = document.createElement("p");
            time.textContent =
                `Tidspunkt: ${concert.time.substring(0, 5)}`;

            const location = document.createElement("p");
            location.textContent =
                `Sted: ${concert.location}`;

            const description = document.createElement("p");
            description.textContent =
                concert.description || "Ingen beskrivelse tilgængelig.";

            card.append(
                title,
                date,
                time,
                location,
                description
            );

            if (concert.facebookEventUrl) {
                try {
                    const facebookUrl =
                        new URL(concert.facebookEventUrl);

                    if (facebookUrl.protocol === "https:") {
                        const facebookLink =
                            document.createElement("a");

                        facebookLink.href = facebookUrl.href;
                        facebookLink.textContent =
                            "Se begivenheden på Facebook";

                        facebookLink.target = "_blank";
                        facebookLink.rel =
                            "noopener noreferrer";

                        card.appendChild(facebookLink);
                    }
                } catch (error) {
                    console.warn("Ugyldigt Facebook-link");
                }
            }

            concertList.appendChild(card);
        });

    } catch (error) {
        console.error(error);

        concertMessage.textContent =
            "Der opstod en fejl ved hentning af koncertkalenderen.";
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

loadConcerts();
