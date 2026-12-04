async function hentBruger() {
    const response = await fetch("/me");
    return response.ok ? response.json() : null;
}

function startSide(user) {
    return user.isAdmin ? "/admin/index.html" : "/medlem/index.html";
}

async function logUd() {
    await fetch("/logout", { method: "POST" });
    window.location.href = "/login.html";
}