const API_URL = "/api/tasks";
const GRAPHQL_URL = "/graphql";

const TOKEN = localStorage.getItem("jwt");

if (!TOKEN) {
    window.location.href = "/login.html";
}

const AUTH_HEADER = "Bearer " + TOKEN;

let tasks = [];
let editModal;

document.addEventListener("DOMContentLoaded", () => {
    const username = localStorage.getItem("username");
    document.getElementById("dashboardTitle").textContent =
        `Welcome, ${username}`;

    editModal = new bootstrap.Modal(document.getElementById("editModal"));
    loadTasks();
    document.getElementById("taskForm").addEventListener("submit", createTask);
});

async function loadTasks() {
    try {
        const response = await fetch(API_URL, {
            headers: {
                Authorization: AUTH_HEADER
            }
        });

        if (response.status === 401 || response.status === 403) {
            localStorage.removeItem("jwt");
            window.location.href = "/login.html";
            return;
        }

        const text = await response.text();
        console.log(text);

        tasks = JSON.parse(text);
        renderTable(tasks);

    } catch (e) {
        console.error(e);
        showToast("Unable to load tasks.");
    }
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