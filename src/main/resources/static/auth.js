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

async function initAuthLink() {
    const link = document.getElementById("authLink");
    if (!link) return;

    const user = await getUser();
    if (!user) return; // ikke logget ind, så linket forbliver "Log ind"

    link.textContent = "Log ud";
    link.href = "#";
    link.addEventListener("click", async (event) => {
        event.preventDefault();
        await fetch("/logout", { method: "POST" });
        window.location.href = "/index.html";
    });
}