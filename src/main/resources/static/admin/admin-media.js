const API_URL = "/api/media";
const FILE_URL = "/api/media/files/";

const form = document.getElementById("media-form");
const formMessage = document.getElementById("form-message");

const mediaSelect = document.getElementById("media-select");
const selectedMedia = document.getElementById("selected-media");
const selectedTitle = document.getElementById("selected-title");
const selectedImage = document.getElementById("selected-image");
const deleteButton = document.getElementById("delete-media");
const mediaMessage = document.getElementById("media-message");

let mediaList = [];

async function loadMedia(selectedId = "") {
    try {
        const response = await fetch(API_URL);

        if (!response.ok) {
            throw new Error("Kunne ikke hente billeder.");
        }

        const allMedia = await response.json();

        mediaList = allMedia.filter(media =>
            media.mediaType === "IMAGE"
        );

        mediaSelect.innerHTML = "";

        const defaultOption = document.createElement("option");
        defaultOption.value = "";

        if (mediaList.length === 0) {
            defaultOption.textContent = "Ingen uploadede billeder";
            mediaSelect.appendChild(defaultOption);
            mediaSelect.disabled = true;
            selectedMedia.hidden = true;
            return;
        }

        defaultOption.textContent = "Vælg et billede...";
        mediaSelect.appendChild(defaultOption);
        mediaSelect.disabled = false;

        mediaList.forEach(media => {
            const option = document.createElement("option");

            option.value = media.id;
            option.textContent = media.title;

            mediaSelect.appendChild(option);
        });

        if (selectedId) {
            mediaSelect.value = String(selectedId);
        }

        if (mediaSelect.value) {
            showSelectedMedia();
        } else {
            selectedMedia.hidden = true;
        }

    } catch (error) {
        console.error(error);
        mediaMessage.textContent = "Kunne ikke hente billederne.";
    }
}

function showSelectedMedia() {
    const media = mediaList.find(
        item => String(item.id) === mediaSelect.value
    );

    if (!media) {
        selectedMedia.hidden = true;
        return;
    }

    selectedTitle.textContent = media.title;

    selectedImage.src =
        FILE_URL + encodeURIComponent(media.filename);

    selectedImage.alt = media.title;

    selectedMedia.hidden = false;
    mediaMessage.textContent = "";
}

mediaSelect.addEventListener("change", showSelectedMedia);


// Upload billede
form.addEventListener("submit", async (event) => {
    event.preventDefault();

    const title = document.getElementById("title").value.trim();
    const file = document.getElementById("file").files[0];

    if (!title || !file) {
        formMessage.textContent =
            "Udfyld titel og vælg et billede.";
        return;
    }

    const formData = new FormData();

    formData.append("title", title);
    formData.append("file", file);

    try {
        const response = await fetch(API_URL, {
            method: "POST",
            body: formData
        });

        if (!response.ok) {
            const error = await response.json().catch(() => ({}));

            throw new Error(
                error.detail || "Upload mislykkedes."
            );
        }

        const savedMedia = await response.json();

        formMessage.textContent = "Billedet er uploadet.";
        form.reset();

        await loadMedia(savedMedia.id);

    } catch (error) {
        formMessage.textContent = error.message;
    }
});


deleteButton.addEventListener("click", async () => {
    const mediaId = mediaSelect.value;

    if (!mediaId) {
        return;
    }

    const media = mediaList.find(
        item => String(item.id) === mediaId
    );

    if (!media) {
        return;
    }

    const confirmed = confirm(
        `Er du sikker på, at du vil slette "${media.title}"?`
    );

    if (!confirmed) {
        return;
    }

    deleteButton.disabled = true;
    mediaMessage.textContent = "Sletter billede...";

    try {
        const response = await fetch(
            `${API_URL}/${encodeURIComponent(mediaId)}`,
            {
                method: "DELETE"
            }
        );

        if (!response.ok) {
            const error = await response.json().catch(() => ({}));

            throw new Error(
                error.detail || "Billedet kunne ikke slettes."
            );
        }

        mediaMessage.textContent = "Billedet er slettet.";

        selectedImage.src = "";
        selectedMedia.hidden = true;

        await loadMedia();

    } catch (error) {
        mediaMessage.textContent = error.message;
    } finally {
        deleteButton.disabled = false;
    }
});

loadMedia();