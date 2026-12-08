const API_BASE_URL = window.location.port === "5500"
    ? "http://localhost:8080"
    : "";

export async function loadText(textType) {
    const texts = await fetchTexts(textType);
    const admin = await isAdmin();

    texts.sort((a, b) => a.displayOrder - b.displayOrder);

    for (const text of texts) {
        renderText(text, admin);
    }
}

async function fetchTexts(textType) {
    const response = await fetch(
        `${API_BASE_URL}/api/texts?textType=${textType}`
    );

    if (!response.ok) {
        throw new Error("Failed to fetch texts");
    }

    return await response.json();
}

function renderText(text, admin) {
    const section = document.getElementById(sectionFinder(text));

    if (!section) return;

    const article = document.createElement("article");
    const title = document.createElement("h2");
    const paragraph = document.createElement("p");

    title.textContent = text.title;
    paragraph.textContent = text.text;

    article.append(title, paragraph);

    if (admin) {
        const editButton = document.createElement("button");

        editButton.textContent = "Rediger";

        editButton.addEventListener("click", () => {
            enableEditing(title, paragraph, article, editButton, text);
        });

        article.append(editButton);
    }

    section.append(article);
}

function sectionFinder(text) {
    const textSection = text.textType + "-" + text.textSection;
    return textSection.toLowerCase();
}

async function isAdmin() {
    const response = await fetch(`${API_BASE_URL}/me`, {
        credentials: "include"
    });

    if (!response.ok) {
        return false;
    }

    const user = await response.json();

    return user.isAdmin === true;
}

function enableEditing(title, paragraph, article, editButton, text) {
    const originalTitle = title.textContent;
    const originalText = paragraph.textContent;

    title.contentEditable = "plaintext-only";
    paragraph.contentEditable = "plaintext-only";

    title.classList.add("editing");
    paragraph.classList.add("editing");

    editButton.hidden = true;

    const saveButton = document.createElement("button");
    const cancelButton = document.createElement("button");

    saveButton.textContent = "Gem";
    cancelButton.textContent = "Annuller";

    saveButton.addEventListener("click", async () => {
        const updatedText = {
            ...text,
            title: title.textContent,
            text: paragraph.innerText
        };

        try {
            saveButton.disabled = true;

            const savedText = await updateText(updatedText);

            Object.assign(text, savedText);

            finishEditing();
        } catch (error) {
            console.error(error);
            alert("Kunne ikke gemme ændringerne.");
        } finally {
            saveButton.disabled = false;
        }
    });

    cancelButton.addEventListener("click", () => {
        title.textContent = originalTitle;
        paragraph.textContent = originalText;

        finishEditing();
    });

    function finishEditing() {
        disableEditing(title, paragraph);

        saveButton.remove();
        cancelButton.remove();

        editButton.hidden = false;
    }

    article.append(saveButton, cancelButton);

    title.focus();
}

function disableEditing(title, paragraph) {
    title.contentEditable = "false";
    paragraph.contentEditable = "false";

    title.classList.remove("editing");
    paragraph.classList.remove("editing");
}

async function updateText(text) {
    const response = await fetch(
        `${API_BASE_URL}/api/texts/${text.id}`,
        {
            method: "PUT",
            credentials: "include",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(text)
        }
    );

    if (!response.ok) {
        throw new Error("Failed to update text");
    }

    return await response.json();
}