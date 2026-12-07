import { fetchTexts, renderText } from "/generative/text.js";

let texts = [];

async function init() {
    texts = await fetchTexts("ABOUT_US");

    for (const text of texts) {
        renderText(assignText(text), text);
    }
}

function assignText(text) {
    if (text.id === 1) {
        return "#about-intro";
    }

    if (text.id === 2) {
        return "#about-history";
    }
}

init();