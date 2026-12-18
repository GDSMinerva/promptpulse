const state = {
  engineers: [],
  models: [],
  busyChat: false
};

async function apiFetch(url, options) {
  const response = await fetch(url, options);
  if (!response.ok) {
    let detail = "";
    try {
      const body = await response.json();
      detail = body.message || body.error || body.detail || "";
    } catch (_) {
      detail = await response.text().catch(() => "");
    }
    const suffix = detail ? `: ${detail}` : "";
    throw new Error(`HTTP ${response.status}${suffix}`);
  }
  return response;
}

function setStatus(element, message, kind = "") {
  element.textContent = message;
  element.className = `status ${kind}`.trim();
}

function clearElement(element) {
  while (element.firstChild) element.removeChild(element.firstChild);
}

function switchTab(tabName) {
  document.querySelectorAll(".tab").forEach(tab => {
    tab.classList.toggle("active", tab.dataset.tab === tabName);
  });
  document.querySelectorAll(".tab-panel").forEach(panel => {
    panel.classList.toggle("active", panel.id === tabName);
  });
  if (tabName === "dashboard") loadDashboard();
  if (tabName === "models") loadModels();
  if (tabName === "usage") loadUsageData();
}

function setupTabs() {
  document.querySelectorAll(".tab").forEach(tab => {
    tab.addEventListener("click", () => switchTab(tab.dataset.tab));
  });
}

async function loadDashboard() {
  const cards = document.getElementById("engineer-cards");
  const status = document.getElementById("dashboard-status");
  clearElement(cards);
  setStatus(status, "Loading engineers and quotas...", "loading");

  try {
    const engineersResponse = await apiFetch("/api/engineers");
    const engineers = await engineersResponse.json();
    state.engineers = engineers;
    populateEngineerSelect(engineers);

    const quotaResults = await Promise.all(engineers.map(async engineer => {
      const response = await apiFetch(`/api/engineers/${encodeURIComponent(engineer.id)}/quota`);
      return response.json();
    }));

    clearElement(cards);
    quotaResults.forEach(renderEngineerCard);
    setStatus(status, "", "");
  } catch (error) {
    setStatus(status, `Could not load quotas: ${error.message}`, "error");
  }
}

function renderEngineerCard(quota) {
  const cards = document.getElementById("engineer-cards");
  const card = document.createElement("article");
  card.className = "engineer-card";

  const name = document.createElement("h3");
  name.textContent = quota.engineerName;
  card.appendChild(name);

  const engineer = state.engineers.find(item => item.id === quota.engineerId);
  const team = document.createElement("p");
  team.className = "team";
  team.textContent = engineer ? engineer.team : "Unknown team";
  card.appendChild(team);

  const metrics = document.createElement("div");
  metrics.className = "quota-metrics";
  metrics.append(
    createMetric("Monthly limit", quota.monthlyLimit),
    createMetric("Consumed", quota.consumedTokens),
    createMetric("Remaining", quota.remainingTokens),
    createMetric("Usage", `${quota.usagePercentage}%`)
  );
  card.appendChild(metrics);

  const progressTrack = document.createElement("div");
  progressTrack.className = "progress-track";
  const progress = document.createElement("div");
  progress.className = "progress-bar";
  const percentage = Math.max(0, Math.min(100, Number(quota.usagePercentage) || 0));
  progress.style.width = `${percentage}%`;

  const color = quota.status === "Quota reached" ? "#c43d48"
    : quota.status === "Near limit" ? "#c97912" : "#168653";
  progress.style.backgroundColor = color;
  progressTrack.appendChild(progress);
  card.appendChild(progressTrack);

  const badge = document.createElement("span");
  badge.className = "status-badge";
  badge.textContent = quota.status;
  badge.style.color = color;
  badge.style.backgroundColor = `${color}18`;
  card.appendChild(badge);
  cards.appendChild(card);
}

function createMetric(label, value) {
  const metric = document.createElement("div");
  metric.className = "metric";
  const name = document.createElement("span");
  name.textContent = label;
  const amount = document.createElement("strong");
  amount.textContent = formatNumber(value);
  metric.append(name, amount);
  return metric;
}

function formatNumber(value) {
  return new Intl.NumberFormat().format(Number(value) || 0);
}

async function loadModels() {
  const body = document.getElementById("models-body");
  const status = document.getElementById("models-status");
  clearElement(body);
  setStatus(status, "Loading models...", "loading");

  try {
    const response = await apiFetch("/api/models");
    const models = await response.json();
    state.models = models;
    populateModelSelect(models);
    clearElement(body);
    models.forEach(model => {
      const row = document.createElement("tr");
      [model.provider, model.modelName, model.active ? "Yes" : "No"].forEach(value => {
        const cell = document.createElement("td");
        cell.textContent = value;
        row.appendChild(cell);
      });
      body.appendChild(row);
    });
    setStatus(status, "", "");
  } catch (error) {
    setStatus(status, `Could not load models: ${error.message}`, "error");
  }
}

async function loadUsageHistory() {
  const body = document.getElementById("usage-body");
  const status = document.getElementById("usage-status");
  clearElement(body);
  setStatus(status, "Loading usage history...", "loading");

  try {
    const response = await apiFetch("/api/usages");
    const usages = await response.json();
    usages.sort((a, b) => new Date(b.usedAt) - new Date(a.usedAt));
    clearElement(body);

    usages.forEach(usage => {
      const row = document.createElement("tr");
      [
        usage.engineerName,
        usage.modelName,
        usage.inputTokens,
        usage.outputTokens,
        usage.purpose || "",
        formatDate(usage.usedAt)
      ].forEach(value => {
        const cell = document.createElement("td");
        cell.textContent = value;
        row.appendChild(cell);
      });
      body.appendChild(row);
    });
    setStatus(status, "", "");
  } catch (error) {
    setStatus(status, `Could not load usage history: ${error.message}`, "error");
  }
}

function formatDate(value) {
  if (!value) return "";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  return new Intl.DateTimeFormat(undefined, {
    dateStyle: "medium",
    timeStyle: "short"
  }).format(date);
}

async function loadUsageData() {
  await Promise.all([loadUsageHistory(), loadModels()]);
  if (!state.engineers.length) {
    await loadEngineersOnly();
  } else {
    populateEngineerSelect(state.engineers);
  }
}

async function loadEngineersOnly() {
  try {
    const response = await apiFetch("/api/engineers");
    state.engineers = await response.json();
    populateEngineerSelect(state.engineers);
  } catch (error) {
    setStatus(document.getElementById("usage-status"), `Could not load engineers: ${error.message}`, "error");
  }
}

function populateEngineerSelect(engineers) {
  const select = document.getElementById("engineer-select");
  const current = select.value;
  clearElement(select);
  const placeholder = document.createElement("option");
  placeholder.value = "";
  placeholder.textContent = "Select an engineer";
  select.appendChild(placeholder);

  engineers.filter(engineer => engineer.active).forEach(engineer => {
    const option = document.createElement("option");
    option.value = engineer.id;
    option.textContent = `${engineer.fullName} - ${engineer.team}`;
    select.appendChild(option);
  });
  if ([...select.options].some(option => option.value === current)) select.value = current;
}

function populateModelSelect(models) {
  const select = document.getElementById("model-select");
  const current = select.value;
  clearElement(select);
  const placeholder = document.createElement("option");
  placeholder.value = "";
  placeholder.textContent = "Select a model";
  select.appendChild(placeholder);

  models.filter(model => model.active).forEach(model => {
    const option = document.createElement("option");
    option.value = model.id;
    option.textContent = `${model.provider} - ${model.modelName}`;
    select.appendChild(option);
  });
  if ([...select.options].some(option => option.value === current)) select.value = current;
}

function setupUsageSubmit() {
  const form = document.getElementById("usage-form");
  form.addEventListener("submit", async event => {
    event.preventDefault();
    const submit = document.getElementById("usage-submit");
    const status = document.getElementById("usage-form-status");
    submit.disabled = true;
    setStatus(status, "Recording usage...", "loading");

    const payload = {
      engineerId: Number(document.getElementById("engineer-select").value),
      modelId: Number(document.getElementById("model-select").value),
      inputTokens: Number(document.getElementById("input-tokens").value),
      outputTokens: Number(document.getElementById("output-tokens").value),
      purpose: document.getElementById("purpose").value
    };

    try {
      await apiFetch("/api/usages", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload)
      });
      setStatus(status, "Usage recorded successfully.", "success");
      form.reset();
      await Promise.all([loadUsageHistory(), loadDashboard()]);
    } catch (error) {
      setStatus(status, `Could not record usage: ${error.message}`, "error");
    } finally {
      submit.disabled = false;
    }
  });
}

function appendChatMessage(role, text = "") {
  const container = document.getElementById("chat-messages");
  const message = document.createElement("div");
  message.className = `message ${role}`;
  message.textContent = text;
  container.appendChild(message);
  container.scrollTop = container.scrollHeight;
  return message;
}

function setChatBusy(busy) {
  state.busyChat = busy;
  document.getElementById("ask-button").disabled = busy;
  document.getElementById("stream-button").disabled = busy;
}

function getChatRequest() {
  const questionInput = document.getElementById("question");
  const conversationInput = document.getElementById("conversation-id");
  return {
    question: questionInput.value.trim(),
    conversationId: conversationInput.value.trim(),
    questionInput
  };
}

async function askQuestion() {
  if (state.busyChat) return;
  const { question, conversationId, questionInput } = getChatRequest();
  if (!question) return;

  appendChatMessage("user", question);
  questionInput.value = "";
  const thinking = appendChatMessage("assistant thinking", "thinking...");
  setChatBusy(true);

  try {
    const response = await apiFetch("/api/ai/ask", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ question, conversationId })
    });
    const data = await response.json();
    thinking.className = "message assistant";
    thinking.textContent = typeof data.answer === "string" && data.answer.trim()
      ? data.answer
      : "No answer received";
  } catch (error) {
    thinking.className = "message error";
    thinking.textContent = `Could not get an answer: ${error.message}`;
  } finally {
    setChatBusy(false);
  }
}

async function streamQuestion() {
  if (state.busyChat) return;
  const { question, conversationId, questionInput } = getChatRequest();
  if (!question) return;

  appendChatMessage("user", question);
  questionInput.value = "";
  const thinking = appendChatMessage("assistant thinking", "thinking...");
  setChatBusy(true);

  try {
    const params = new URLSearchParams({ question, conversationId });
    const response = await apiFetch(`/api/ai/stream?${params.toString()}`);
    if (!response.body) {
      throw new Error("This browser does not support streaming responses");
    }

    thinking.className = "message assistant";
    thinking.textContent = "";

    const reader = response.body.getReader();
    const decoder = new TextDecoder();
    let buffer = "";

    while (true) {
      const { value, done } = await reader.read();
      if (done) break;
      buffer += decoder.decode(value, { stream: true });
      buffer = processSseBuffer(buffer, thinking);
    }
    buffer += decoder.decode();
    buffer = processSseBuffer(`${buffer}\n\n`, thinking);
    if (thinking.textContent.length === 0) {
      thinking.textContent = "No answer received";
    }
  } catch (error) {
    thinking.className = "message error";
    thinking.textContent = `Could not stream an answer: ${error.message}`;
  } finally {
    setChatBusy(false);
  }
}

function processSseBuffer(buffer, target) {
  let boundary = buffer.match(/\r?\n\r?\n/);
  while (boundary) {
    const boundaryIndex = boundary.index;
    const event = buffer.slice(0, boundaryIndex);
    appendSseData(event, target);
    buffer = buffer.slice(boundaryIndex + boundary[0].length);
    boundary = buffer.match(/\r?\n\r?\n/);
  }
  return buffer;
}

function appendSseData(event, target) {
  const dataLines = event.split(/\r?\n/)
    .filter(line => line.startsWith("data:"))
    .map(line => line.slice(5));
  if (dataLines.length > 0) {
    target.textContent += dataLines.join("\n");
    target.parentElement.scrollTop = target.parentElement.scrollHeight;
  }
}

function setupChat() {
  document.getElementById("ask-button").addEventListener("click", askQuestion);
  document.getElementById("stream-button").addEventListener("click", streamQuestion);
  document.getElementById("chat-form").addEventListener("submit", event => {
    event.preventDefault();
    askQuestion();
  });

  document.getElementById("new-conversation").addEventListener("click", () => {
    const random = crypto.randomUUID ? crypto.randomUUID() : `${Date.now()}-${Math.random().toString(16).slice(2)}`;
    document.getElementById("conversation-id").value = `web-${random}`;
  });

  document.querySelectorAll(".example-button").forEach(button => {
    button.addEventListener("click", () => {
      document.getElementById("question").value = button.textContent;
      document.getElementById("question").focus();
    });
  });
}

document.addEventListener("DOMContentLoaded", () => {
  setupTabs();
  setupUsageSubmit();
  setupChat();
  document.getElementById("refresh-dashboard").addEventListener("click", loadDashboard);
  document.getElementById("refresh-usage").addEventListener("click", loadUsageData);
  loadDashboard();
});
