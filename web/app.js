const API_BASE =
  window.localStorage.getItem("agenda-api-url") || "http://localhost:8081";
const state = { appointments: [], tasks: [], taskFilter: "TODAS" };
const $ = (selector) => document.querySelector(selector);
const dialog = $("#item-dialog");

const labels = {
  PENDENTE: "Pendente",
  EM_ANDAMENTO: "Em andamento",
  CONCLUIDA: "Concluída",
};

function showFeedback(message = "") {
  $("#feedback").textContent = message;
}
function formatDate(date, options) {
  return new Intl.DateTimeFormat("pt-BR", options).format(new Date(date));
}
function dateInputValue(value) {
  return value ? value.slice(0, 16) : "";
}
function escapeHtml(value = "") {
  return String(value).replace(
    /[&<>'"]/g,
    (char) =>
      ({
        "&": "&amp;",
        "<": "&lt;",
        ">": "&gt;",
        "'": "&#039;",
        '"': "&quot;",
      })[char],
  );
}

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    headers: { "Content-Type": "application/json", ...(options.headers || {}) },
    ...options,
  });
  if (!response.ok) {
    let detail = `Não foi possível concluir a operação (${response.status}).`;
    try {
      const body = await response.json();
      detail = body.message || body.error || detail;
    } catch (_) {
      /* resposta sem JSON */
    }
    throw new Error(detail);
  }
  return response.status === 204 ? null : response.json();
}

async function loadData() {
  showFeedback("");
  $("#appointments-list").innerHTML =
    '<div class="skeleton"></div><div class="skeleton"></div>';
  $("#tasks-list").innerHTML =
    '<div class="skeleton"></div><div class="skeleton"></div>';
  try {
    const [appointments, tasks] = await Promise.all([
      request("/api/compromissos"),
      request("/api/tarefas"),
    ]);
    state.appointments = appointments.sort(
      (a, b) => new Date(a.inicio) - new Date(b.inicio),
    );
    state.tasks = tasks.sort((a, b) =>
      (a.prazo || "9999").localeCompare(b.prazo || "9999"),
    );
    $("#connection-label").textContent = "online agora";
    render();
  } catch (error) {
    $("#connection-label").textContent = "indisponível";
    $("#appointments-list").innerHTML =
      '<p class="empty-state">Não foi possível carregar os compromissos.</p>';
    $("#tasks-list").innerHTML =
      '<p class="empty-state">Não foi possível carregar as tarefas.</p>';
    showFeedback(
      `${error.message} Verifique se o Spring está rodando em ${API_BASE}.`,
    );
  }
}

function render() {
  const today = new Date().toISOString().slice(0, 10);
  const todayAppointments = state.appointments.filter(
    (item) => item.inicio?.slice(0, 10) === today,
  );
  const openTasks = state.tasks.filter((item) => item.status !== "CONCLUIDA");
  const nextTask = openTasks.find((item) => item.prazo);
  $("#today-count").textContent = todayAppointments.length;
  $("#open-tasks-count").textContent = openTasks.length;
  $("#next-deadline").textContent = nextTask?.prazo
    ? formatDate(`${nextTask.prazo}T12:00:00`, {
        day: "2-digit",
        month: "short",
      })
    : "—";
  $("#next-deadline-title").textContent =
    nextTask?.titulo || "nenhuma tarefa pendente";
  renderAppointments();
  renderTasks();
}

function renderAppointments() {
  const items = state.appointments.slice(0, 5);
  $("#appointments-list").innerHTML = items.length
    ? items
        .map((item) => {
          const date = new Date(item.inicio);
          return `<article class="list-item"><div class="date-block"><strong>${date.getDate()}</strong><small>${formatDate(date, { month: "short" })}</small></div><div class="item-info"><strong>${escapeHtml(item.titulo)}</strong><small>${formatDate(date, { hour: "2-digit", minute: "2-digit" })}${item.local ? ` · ${escapeHtml(item.local)}` : ""}</small></div><div class="item-actions"><button class="icon-button" aria-label="Editar ${escapeHtml(item.titulo)}" data-edit="compromisso" data-id="${item.id}">✎</button><button class="icon-button" aria-label="Excluir ${escapeHtml(item.titulo)}" data-delete="compromisso" data-id="${item.id}">⌫</button></div></article>`;
        })
        .join("")
    : '<p class="empty-state">Nenhum compromisso cadastrado.</p>';
}

function renderTasks() {
  const filtered = state.tasks
    .filter(
      (item) =>
        state.taskFilter === "TODAS" || item.status === state.taskFilter,
    )
    .slice(0, 6);
  $("#tasks-list").innerHTML = filtered.length
    ? filtered
        .map(
          (item) =>
            `<article class="list-item task-item ${item.status === "CONCLUIDA" ? "done" : ""}"><button class="check" aria-label="Marcar ${escapeHtml(item.titulo)} como concluída" data-toggle-task="${item.id}">${item.status === "CONCLUIDA" ? "✓" : ""}</button><div class="item-info"><strong>${escapeHtml(item.titulo)}</strong><small>${item.prazo ? `Prazo: ${formatDate(`${item.prazo}T12:00:00`, { day: "2-digit", month: "short", year: "numeric" })}` : "Sem prazo"}</small></div><span class="task-status ${item.status === "CONCLUIDA" ? "done" : ""}">${labels[item.status] || item.status}</span><div class="item-actions"><button class="icon-button" aria-label="Editar ${escapeHtml(item.titulo)}" data-edit="tarefa" data-id="${item.id}">✎</button><button class="icon-button" aria-label="Excluir ${escapeHtml(item.titulo)}" data-delete="tarefa" data-id="${item.id}">⌫</button></div></article>`,
        )
        .join("")
    : '<p class="empty-state">Nenhuma tarefa nesta categoria.</p>';
}

function openForm(type, id = null) {
  $("#item-type").value = type;
  $("#item-id").value = id || "";
  const isTask = type === "tarefa";
  const current = id
    ? state[isTask ? "tasks" : "appointments"].find(
        (item) => item.id === Number(id),
      )
    : null;
  $("#form-eyebrow").textContent = current ? "Editar item" : "Novo item";
  $("#form-title").textContent =
    `${current ? "Editar" : "Adicionar"} ${isTask ? "tarefa" : "compromisso"}`;
  $("#appointment-fields").classList.toggle("hidden", isTask);
  $("#task-fields").classList.toggle("hidden", !isTask);
  if (isTask) {
    $("#task-title").value = current?.titulo || "";
    $("#task-description").value = current?.descricao || "";
    $("#task-deadline").value = current?.prazo || "";
    $("#task-status").value = current?.status || "PENDENTE";
  } else {
    $("#appointment-title").value = current?.titulo || "";
    $("#appointment-description").value = current?.descricao || "";
    $("#appointment-start").value = dateInputValue(current?.inicio);
    $("#appointment-end").value = dateInputValue(current?.fim);
    $("#appointment-location").value = current?.local || "";
  }
  dialog.showModal();
}

async function saveItem(event) {
  event.preventDefault();
  const type = $("#item-type").value;
  const id = $("#item-id").value;
  const isTask = type === "tarefa";
  const payload = isTask
    ? {
        titulo: $("#task-title").value.trim(),
        descricao: $("#task-description").value.trim(),
        prazo: $("#task-deadline").value || null,
        status: $("#task-status").value,
      }
    : {
        titulo: $("#appointment-title").value.trim(),
        descricao: $("#appointment-description").value.trim(),
        inicio: $("#appointment-start").value,
        fim: $("#appointment-end").value || null,
        local: $("#appointment-location").value.trim(),
      };
  if (!payload.titulo) return;
  $("#save-button").disabled = true;
  try {
    await request(
      `/api/${isTask ? "tarefas" : "compromissos"}${id ? `/${id}` : ""}`,
      { method: id ? "PUT" : "POST", body: JSON.stringify(payload) },
    );
    dialog.close();
    await loadData();
  } catch (error) {
    showFeedback(error.message);
  } finally {
    $("#save-button").disabled = false;
  }
}

async function deleteItem(type, id) {
  if (!window.confirm("Excluir este item?")) return;
  try {
    await request(
      `/api/${type === "tarefa" ? "tarefas" : "compromissos"}/${id}`,
      { method: "DELETE" },
    );
    await loadData();
  } catch (error) {
    showFeedback(error.message);
  }
}

async function toggleTask(id) {
  const task = state.tasks.find((item) => item.id === Number(id));
  if (!task) return;
  try {
    await request(`/api/tarefas/${id}`, {
      method: "PUT",
      body: JSON.stringify({
        ...task,
        status: task.status === "CONCLUIDA" ? "PENDENTE" : "CONCLUIDA",
      }),
    });
    await loadData();
  } catch (error) {
    showFeedback(error.message);
  }
}

document.addEventListener("click", (event) => {
  const target = event.target.closest("button, a");
  if (!target) return;
  if (target.matches("[data-open-form]")) openForm(target.dataset.openForm);
  if (target.matches("#quick-add")) openForm("compromisso");
  if (target.dataset.edit) openForm(target.dataset.edit, target.dataset.id);
  if (target.dataset.delete)
    deleteItem(target.dataset.delete, target.dataset.id);
  if (target.dataset.toggleTask) toggleTask(target.dataset.toggleTask);
  if (target.dataset.taskFilter) {
    state.taskFilter = target.dataset.taskFilter;
    document
      .querySelectorAll("[data-task-filter]")
      .forEach((button) =>
        button.classList.toggle(
          "active",
          button.dataset.taskFilter === state.taskFilter,
        ),
      );
    renderTasks();
  }
});

dialog.addEventListener("click", (event) => {
  if (event.target.matches(".modal-close, [value=cancel]")) {
    dialog.close();
  }
  if (event.target === dialog) {
    dialog.close();
  }
});
$("#item-form").addEventListener("submit", saveItem);
$("#today-label").textContent = formatDate(new Date(), {
  day: "2-digit",
  month: "long",
});
loadData();
