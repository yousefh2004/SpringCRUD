const API_URL = "/api/tasks";
const GRAPHQL_URL = "/graphql";

const TOKEN = localStorage.getItem("jwt");

if (!TOKEN) {
    window.location.href = "/login.html";
}

const AUTH_HEADER = "Bearer " + TOKEN;

let tasks = [];
let editModal;
let currentPage = 0;
let pageSize = 5;

document.addEventListener("DOMContentLoaded", () => {
    const username = localStorage.getItem("username");
    document.getElementById("dashboardTitle").textContent =
        `Welcome, ${username}`;

    editModal = new bootstrap.Modal(document.getElementById("editModal"));
    document.getElementById("keywordInput").addEventListener("input", () => {
        currentPage = 0;
        loadTasks();
    });

    document.getElementById("completedFilter").addEventListener("change", () => {
        currentPage = 0;
        loadTasks();
    });

    document.getElementById("sortBySelect").addEventListener("change", loadTasks);

    document.getElementById("directionSelect").addEventListener("change", loadTasks);

    document.getElementById("offsetInput").addEventListener("input", loadTasks);

    loadTasks();
    document.getElementById("taskForm").addEventListener("submit", createTask);

});

async function loadTasks() {
    try {
        const keyword =
            document.getElementById("keywordInput").value;
        const completed =
            document.getElementById("completedFilter").value;
        const sort =
            document.getElementById("sortBySelect").value;
        const direction =
            document.getElementById("directionSelect").value;
        const offsetValue =
            document.getElementById("offsetInput").value;
        let url;
        if (offsetValue !== "") {
            url =
                `${API_URL}?offset=${offsetValue}` +
                `&limit=${pageSize}` +
                `&keyword=${encodeURIComponent(keyword)}` +
                `&sort=${sort}` +
                `&direction=${direction}`;
        } else {
            url =
                `${API_URL}?page=${currentPage}` +
                `&size=${pageSize}` +
                `&keyword=${encodeURIComponent(keyword)}` +
                `&sort=${sort}` +
                `&direction=${direction}`;
        }

        if (completed !== "") {
            url += `&completed=${completed}`;
        }

        const response = await fetch(url, {
            headers: {
                Authorization: AUTH_HEADER
            }
        });

        if (response.status === 401 || response.status === 403) {

            localStorage.removeItem("jwt");
            window.location.href = "/login.html";
            return;
        }

        const page = await response.json();

        tasks = page.content;

        renderTable(tasks);

        renderPagination(page);

        document.getElementById("pageSummary").innerText =
            `Showing ${tasks.length} of ${page.totalElements} tasks`;

    } catch (e) {

        console.error(e);

        showToast("Unable to load tasks.");
    }
}

function renderPagination(page) {
    const pagination = document.getElementById("pagination");
    pagination.innerHTML = "";
    if (page.totalPages <= 1)
        return;
    for (let i = 0; i < page.totalPages; i++) {
        pagination.innerHTML += `
<li class="page-item ${i === page.number ? "active" : ""}">
<a class="page-link"
href="#"
onclick="changePage(${i});return false;">
${i + 1}
</a>
</li>`;
    }
}
function changePage(page) {
    document.getElementById("offsetInput").value = "";
    currentPage = page;
    loadTasks();

}

function renderTable(list) {
    const table = document.getElementById("taskTable");
    table.innerHTML = "";
    list.forEach(task => {
        table.innerHTML += `
            <tr class="fade-in">
            <td>${task.id}</td>
            <td>${task.title}</td>
            <td>${task.description ?? ""}</td>
            <td>
            <span class="badge ${task.completed ? "status-complete" : "status-pending"}"> ${task.completed ? "Completed" : "Pending"}</span>
            </td>
            <td>${task.version}</td>
            <td>
            <button class="btn btn-warning btn-sm action-btn" onclick="openEdit(${task.id})"><i class="bi bi-pencil"></i></button>
            <button class="btn btn-danger btn-sm action-btn" onclick="deleteTask(${task.id})"><i class="bi bi-trash"></i></button>
            </td>
            </tr>`;
    });
}

async function createTask(e) {
    e.preventDefault();
    const body = {
        title: title.value,
        description: description.value,
        completed: completed.checked
    };
    await fetch(API_URL, {
        method: "POST",
        headers: {
            Authorization: AUTH_HEADER,
            "Content-Type": "application/json"
        },
        body: JSON.stringify(body)
    });
    showToast("Task Created");
    document.getElementById("taskForm").reset();
    loadTasks();
}

async function deleteTask(id) {
    if (!confirm("Delete this task?")) return;
    await fetch(API_URL + "/" + id, {
        method: "DELETE",
        headers: { Authorization: AUTH_HEADER }
    });
    showToast("Task Deleted");
    loadTasks();
}

function openEdit(id) {
    const task = tasks.find(t => t.id === id);
    editId.value = task.id;
    editTitle.value = task.title;
    editDescription.value = task.description;
    editCompleted.checked = task.completed;
    editModal.show();
}

async function updateTask() {
    const id = editId.value;
    const body = {
        title: editTitle.value,
        description: editDescription.value,
        completed: editCompleted.checked
    };
    await fetch(API_URL + "/" + id, {
        method: "PUT",
        headers: {
            Authorization: AUTH_HEADER,
            "Content-Type": "application/json"
        },
        body: JSON.stringify(body)
    });
    editModal.hide();
    showToast("Task Updated");
    loadTasks();
}

function showToast(message) {
    toastMessage.innerText = message;
    new bootstrap.Toast(document.getElementById("liveToast")).show();
}

function openActuator(endpoint) {
    window.open("/actuator/" + endpoint, "_blank");
}

function logout() {
    localStorage.removeItem("jwt");
    localStorage.removeItem("username");
    window.location.href = "/login.html";
}