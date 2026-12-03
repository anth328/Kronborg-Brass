
async function getUser() {
    const response = await fetch("/me");
    return response.ok ? response.json() : null;
}

function loadIndex(user) {
    return user.isAdmin ? "/admin/index.html" : "/medlem/index.html";
}

async function postLogout(index) {
    await fetch("/logout", { method: "POST" });
    window.location.href = index;
}

async function logout() {
    await postLogout("/login.html");
}

async function updateAuthLink() {
    const link = document.getElementById("authLink");

    if (!link) return;

    const user = await getUser();

    if (user) {
        link.textContent = "Log ud";
        link.href = "#";

        link.onclick = (event) => {
            event.preventDefault();
            postLogout("/index.html");
        };
    } else {
        link.textContent = "Log ind";
        link.href = "/login.html";
        link.onclick = null;
    }
}

document.addEventListener("DOMContentLoaded", updateAuthLink);
