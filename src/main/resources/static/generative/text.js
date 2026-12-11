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

    if (admin) {
        renderAddButtons(textType, texts);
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
        const deleteButton = document.createElement("button");

        editButton.textContent = "Rediger";
        deleteButton.textContent = "Slet";
        deleteButton.classList.add("cms-button", "cms-delete");
        editButton.classList.add("cms-button", "cms-edit");

        editButton.addEventListener("click", () => {
            enableEditing(title, paragraph, article, editButton, text);
        });

        deleteButton.addEventListener("click", async () => {
            if (!confirm("Er du sikker på, at du vil slette denne tekst?")) {
                return;
            }

            try {
                await deleteText(text);
                article.remove();
            } catch (error) {
                console.error(error);
                alert("Kunne ikke slette teksten.");
            }
        });

        article.append(editButton);
        article.append(deleteButton);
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
    saveButton.classList.add("cms-button", "cms-save");
    cancelButton.classList.add("cms-button", "cms-cancel");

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

async function deleteText(text) {
    const response = await fetch(
        `${API_BASE_URL}/api/texts/${text.id}`,
        {
            method: "DELETE",
            credentials: "include"
        }
    );

    if (!response.ok) {
        throw new Error("Failed to delete text");
    }
}

async function createText(text) {
    const response = await fetch(
        `${API_BASE_URL}/api/texts`,
        {
            method: "POST",
            credentials: "include",
            headers: {
                "Content-Type": "application/json"
            },
            body: JSON.stringify(text)
        }
    );

    if (!response.ok) {
        throw new Error("Failed to create text");
    }

    return await response.json();
}

function renderAddButtons(textType, texts) {
    const sections = document.querySelectorAll(
        `[id^="${textType.toLowerCase()}-"]`
    );

    for (const section of sections) {
        renderAddButton(section, textType, texts);
    }
}

function renderAddButton(section, textType, texts) {
    const addButton = document.createElement("button");

    addButton.textContent = "+ Tilføj tekst";
    addButton.classList.add("cms-button", "cms-add");

    addButton.addEventListener("click", async () => {
        const textSection = section.id.split("-")[1].toUpperCase();

        const sectionTexts = texts.filter(
            text => text.textSection === textSection
        );

        const displayOrder = Math.max(
            0,
            ...sectionTexts.map(text => text.displayOrder)
        ) + 1;

        const newText = {
            title: "Ny overskrift",
            text: "Ny tekst",
            textType: textType,
            textSection: textSection,
            displayOrder: displayOrder
        };

        try {
            addButton.disabled = true;

            const savedText = await createText(newText);

            texts.push(savedText);

            renderText(savedText, true);

            section.append(addButton);
        } catch (error) {
            console.error(error);
            alert("Kunne ikke oprette teksten.");
        } finally {
            addButton.disabled = false;
        }
    });

    section.append(addButton);
}