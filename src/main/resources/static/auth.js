async function getUser() {
    try {
        const response = await fetch("/me", { headers: { Accept: "application/json" } });
        if (!response.ok || response.redirected) return null;
        return await response.json();
    } catch {
        return null;
    }
}

function loadIndex(user) {
    return user.isAdmin ? "/admin/index.html" : "/user/index.html";
}

async function logout() {
    await fetch("/logout", { method: "POST" });
    window.location.href = "/login.html";
}

async function initProtectedPage() {
    const user = await getUser();
    if (!user) {
        window.location.href = "/login.html";
        return;
    }
    document.getElementById("velkomst").textContent = "Logget ind som " + user.username + ".";
    document.getElementById("logoutButton").addEventListener("click", logout);
}