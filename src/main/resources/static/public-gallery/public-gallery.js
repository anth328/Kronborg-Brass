const API_URL = "/api/media";
const FILE_URL = "/api/media/files/";

const galleryMessage = document.getElementById("gallery-message");
const galleryList = document.getElementById("gallery-list");

const modal = document.getElementById("image-modal");
const modalImage = document.getElementById("modal-image");
const closeModal = document.getElementById("close-modal");

async function loadGallery() {
    try {
        const response = await fetch(API_URL, {
            method: "GET",
            headers: {
                "Accept": "application/json"
            }
        });

        if (!response.ok) {
            throw new Error("Kunne ikke hente galleriet.");
        }

        const mediaList = await response.json();

        galleryList.innerHTML = "";
        galleryMessage.textContent = "";

        if (mediaList.length === 0) {
            galleryMessage.textContent =
                "Der er endnu ingen billeder eller videoer i galleriet.";
            return;
        }

        mediaList.forEach(media => {

            const card = document.createElement("article");
            card.classList.add("gallery-card");

            const title = document.createElement("h3");
            title.textContent = media.title;

            if (media.mediaType === "IMAGE") {

                const image = document.createElement("img");

                image.src = FILE_URL + encodeURIComponent(media.filename);
                image.alt = media.title;
                image.loading = "lazy";

                image.addEventListener("click", () => {
                    modalImage.src = image.src;
                    modalImage.alt = image.alt;
                    modal.hidden = false;
                });

                card.appendChild(image);

            } else if (media.mediaType === "VIDEO") {

                const video = document.createElement("video");

                video.src = FILE_URL + encodeURIComponent(media.filename);
                video.controls = true;
                video.preload = "metadata";

                card.appendChild(video);
            }

            card.appendChild(title);
            galleryList.appendChild(card);
        });

    } catch (error) {
        console.error(error);

        galleryMessage.textContent =
            "Der opstod en fejl ved hentning af galleriet.";
    }
}

// Luk 
closeModal.addEventListener("click", () => {
    modal.hidden = true;
    modalImage.src = "";
});

// Luk ved at klikke uden fo billedet
modal.addEventListener("click", (event) => {
    if (event.target === modal) {
        modal.hidden = true;
        modalImage.src = "";
    }
});

loadGallery();