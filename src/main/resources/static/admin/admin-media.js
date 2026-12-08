const form = document.getElementById("media-form");
const message = document.getElementById("form-message");

form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const title = document.getElementById("title").value.trim();
    const file = document.getElementById("file").files[0];

    if (!title || !file) {
        message.textContent = "Udfyld titel og vælg et billede.";
        return;
    }

    const formData = new FormData();
    formData.append("title", title);
    formData.append("file", file);

    try {
        const response = await fetch("/api/media", {
            method: "POST",
            body: formData
        });

        if (response.ok) {
            message.textContent = "Billedet er uploadet.";
            form.reset();
        } else {
            const error = await response.json().catch(() => ({}));

            message.textContent =
                error.detail || "Upload mislykkedes. Kontrollér billedet.";
        }

    } catch (error) {
        message.textContent = "Der opstod en fejl under upload.";
    }
});
