const API_BASE_URL = window.location.port === "5500"
    ? "http://localhost:8080"
    : "";

export async function loadText(textType) {
    const texts = await fetchTexts(textType);

    texts.sort((a, b) => a.displayOrder - b.displayOrder);

    for (const text of texts) {
        renderText(text);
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

function renderText(text) {
    const section = document.getElementById(sectionFinder(text));

    if (!section) return;

    const article = document.createElement("article");
    const title = document.createElement("h2");
    const paragraph = document.createElement("p");

    title.textContent = text.title;
    paragraph.textContent = text.text;

    article.append(title, paragraph);
    section.append(article);
}

function sectionFinder(text) {
    const textSection = text.textType + "-" + text.textSection;
    return textSection.toLowerCase();
}