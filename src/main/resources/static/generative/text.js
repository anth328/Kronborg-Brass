const API_BASE_URL = window.location.port === "5500"
    ? "http://localhost:8080"
    : "";

export async function fetchTexts(textType) {
    const response = await fetch(
        `${API_BASE_URL}/api/texts?textType=${textType}`
    );

    if (!response.ok) {
        throw new Error("Failed to fetch texts");
    }

    return await response.json();
}

export function renderText(selector, text) {
    if (!selector) return;

    const section = document.querySelector(selector);
    if (!section) return;

    section.querySelector("h2").textContent = text.title;
    section.querySelector("p").textContent = text.text;
}