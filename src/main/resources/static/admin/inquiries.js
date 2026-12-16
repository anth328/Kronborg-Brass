const inquiriesContainer = document.getElementById("inquiries");

async function loadInquiries() {
    try {
        const response = await fetch("/admin/inquiries");

        if (!response.ok) {
            throw new Error("Kunne ikke hente kontaktbeskeder.");
        }

        const inquiries = await response.json();

        if (inquiries.length === 0) {
            inquiriesContainer.textContent = "Der er ingen kontaktbeskeder.";
            return;
        }

        inquiries.forEach(inquiry => {
            const article = document.createElement("article");

            const name = document.createElement("h2");
            name.textContent = `${inquiry.firstName} ${inquiry.lastName}`;

            const email = document.createElement("p");
            email.textContent = inquiry.email;

            const title = document.createElement("h3");
            title.textContent = inquiry.title;

            const message = document.createElement("p");
            message.textContent = inquiry.message;

            const sentAt = document.createElement("p");
            sentAt.textContent = new Date(inquiry.sentAt)
                .toLocaleString("da-DK");

            article.append(name, email, title, message, sentAt);

            inquiriesContainer.appendChild(article);
        });

    } catch (exception) {
        inquiriesContainer.textContent = exception.message;
    }
}

loadInquiries();
