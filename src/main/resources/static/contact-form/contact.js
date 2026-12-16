const CONTACT_API = "/api/contact";

const form = document.getElementById("contactForm");
const error = document.getElementById("error");
const confirmation = document.getElementById("confirmation");
const sendButton = document.getElementById("sendButton");

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    error.textContent = "";

    const firstName = document.getElementById("firstName").value.trim();
    const lastName = document.getElementById("lastName").value.trim();
    const email = document.getElementById("email").value.trim();
    const title = document.getElementById("title").value.trim();
    const message = document.getElementById("message").value.trim();

    // Alle felter er påkrævet (trim fanger felter med kun mellemrum)
    if (!firstName || !email || !title || !message) {
        error.textContent = "Udfyld fornavn, e-mail, titel og besked.";
        return;
    }

    if (!form.elements.email.checkValidity()) {
        error.textContent = "Skriv en gyldig e-mailadresse.";
        return;
    }

    sendButton.disabled = true;

    try {
        const response = await fetch(CONTACT_API, {
            method: "POST",
            headers: {"Content-Type": "application/json"},
            body: JSON.stringify({firstName, lastName, email, title, message})
        });

        if (response.ok) {
            form.hidden = true;
            confirmation.hidden = false;
            form.reset();
        } else {
            let detail = "";
            try {
                detail = (await response.json()).detail;
            } catch {
                // svaret var ikke JSON
            }
            error.textContent = detail || "Beskeden kunne ikke sendes. Prøv igen.";
        }
    } catch {
        error.textContent = "Beskeden kunne ikke sendes. Tjek din forbindelse og prøv igen.";
    } finally {
        sendButton.disabled = false;
    }
});