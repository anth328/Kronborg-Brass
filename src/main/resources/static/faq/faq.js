import { fetchTexts , renderTexts} from "/generative/text.js"

let texts = [];

async function Init() {
    await fetchTexts("Faq");
    renderTexts(texts);
}

function assignText(text) {
    if (text.id === 1) {
        return "#about-intro";
    }

    if (text.id === 2) {
        return "#about-history";
    }
}

Init();