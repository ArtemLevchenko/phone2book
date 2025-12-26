let contacts = [];
let currentPage = 0;
const pageSize = 10;
let totalPages = 0;

// ---- Fetch contacts via LLM command
async function sendCommand() {
    const input = document.getElementById("commandInput").value;
    if (!input) return;

    document.getElementById("responseText").textContent = "";

    try {
        const res = await fetch(`/v1/api/command`, {
            method: "POST",
            headers: { "Content-Type": "text/plain" },
            body: input
        });

        const data = await res.json();

        if (!res.ok) {
            document.getElementById("responseText").textContent =
                data?.message || `Error: ${res.status}`;
            return;
        }

        document.getElementById("responseText").textContent = data.message;
        contacts = data.contacts;
        renderContacts(contacts);
        updatePageInfo();

        document.getElementById("commandInput").value = "";
    } catch (err) {
        console.error(err);
        document.getElementById("responseText").textContent = "Error sending command: " + err.message;
    }
}

// ---- Fetch all contacts (paginated)
async function fetchAllContacts(page = 0, showPagination = true) {
    try {
        const res = await fetch(`/v1/api/contacts?page=${page}&size=${pageSize}`);
        if (!res.ok) throw new Error(`Error: ${res.status}`);
        const data = await res.json();

        contacts = data.contacts;
        currentPage = data.currentPage;
        totalPages = data.totalPages;

        renderContacts(contacts);
        updatePageInfo();

        // ---- Show or hide pagination
        const paginationDiv = document.querySelector(".pagination");
        if (showPagination && totalPages > 1) {
            paginationDiv.style.display = "block";
        } else {
            paginationDiv.style.display = "none";
        }

    } catch (err) {
        console.error(err);
        document.getElementById("responseText").textContent = "Error loading contacts: " + err.message;
    }
}

function renderContacts(list) {
    const tbody = document.getElementById("contacts");
    tbody.innerHTML = "";
    list.forEach(c => {
        const tr = document.createElement("tr");
        tr.innerHTML = `
            <td>${c.id}</td>
            <td>${c.name}</td>
            <td>${c.phoneNumber}</td>
        `;
        tbody.appendChild(tr);
    });
}

function updatePageInfo() {
    const info = document.getElementById("pageInfo");

    // ---- Ensure at least 1 page is displayed
    const displayTotalPages = totalPages > 0 ? totalPages : 1;
    const displayCurrentPage = totalPages > 0 ? currentPage + 1 : 1;

    info.textContent = `Page ${displayCurrentPage} of ${displayTotalPages}`;

    // ---- Disable pagination buttons if only one page
    const prevBtn = document.querySelector(".pagination button:nth-child(1)");
    const nextBtn = document.querySelector(".pagination button:nth-child(3)");

    prevBtn.disabled = (currentPage === 0 || totalPages <= 1);
    nextBtn.disabled = (currentPage + 1 >= totalPages || totalPages <= 1);
}

function nextPage() {
    if (currentPage + 1 < totalPages) fetchAllContacts(currentPage + 1);
}

function prevPage() {
    if (currentPage > 0) fetchAllContacts(currentPage - 1);
}

// ---- Load first page on page load
fetchAllContacts();
