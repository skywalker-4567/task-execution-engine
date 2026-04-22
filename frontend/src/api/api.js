const BASE_URL = "http://localhost:8080";

export async function createTask(payload) {
  const res = await fetch(`${BASE_URL}/tasks`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ payload }),
  });
  return res.json();
}

export async function getTask(taskId) {
  const res = await fetch(`${BASE_URL}/tasks/${taskId}`);
  return res.json();
}

export async function getTasksByStatus(status) {
  const url = status ? `${BASE_URL}/tasks?status=${status}` : `${BASE_URL}/tasks`;
  const res = await fetch(url);
  return res.json();
}

export async function getSystemStats() {
  const res = await fetch(`${BASE_URL}/admin/stats`);
  return res.json();
}

export async function cancelTask(taskId) {
  const res = await fetch(`${BASE_URL}/tasks/${taskId}/cancel`, { method: "POST" });
  return res.ok;
}

export async function pauseWorkers() {
  const res = await fetch(`${BASE_URL}/admin/workers/pause`, { method: "POST" });
  return res.ok;
}

export async function resumeWorkers() {
  const res = await fetch(`${BASE_URL}/admin/workers/resume`, { method: "POST" });
  return res.ok;
}

export async function triggerReaper() {
  const res = await fetch(`${BASE_URL}/admin/reaper/run`, { method: "POST" });
  return res.ok;
}