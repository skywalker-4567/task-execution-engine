import { useState, useEffect } from "react";
import { getTasksByStatus, cancelTask } from "../api/api";

const STATUSES = ["ALL", "PENDING", "IN_PROGRESS", "COMPLETED", "FAILED"];

export default function TaskList({ liveUpdates }) {
  const [tasks, setTasks] = useState([]);
  const [filter, setFilter] = useState("ALL");
  const [loading, setLoading] = useState(false);

  async function fetchTasks() {
    setLoading(true);
    try {
      const data = await getTasksByStatus(filter === "ALL" ? "" : filter);
      setTasks(Array.isArray(data) ? data : []);
    } catch {
      setTasks([]);
    }
    setLoading(false);
  }

  useEffect(() => {
    fetchTasks();
  }, [filter]);

  // Apply live WebSocket updates to existing task list
  useEffect(() => {
    if (!liveUpdates) return;
    setTasks((prev) => {
      const index = prev.findIndex((t) => t.taskId === liveUpdates.taskId);
      if (index !== -1) {
        const updated = [...prev];
        updated[index] = { ...updated[index], ...liveUpdates };
        return updated;
      }
      return [liveUpdates, ...prev];
    });
  }, [liveUpdates]);

  async function handleCancel(taskId) {
    await cancelTask(taskId);
    fetchTasks();
  }

  return (
    <div className="card">
      <div className="row">
        <h2>Task List</h2>
        <button onClick={fetchTasks} className="btn-sm">Refresh</button>
      </div>
      <div className="filter-row">
        {STATUSES.map((s) => (
          <button
            key={s}
            className={`filter-btn ${filter === s ? "active" : ""}`}
            onClick={() => setFilter(s)}
          >
            {s}
          </button>
        ))}
      </div>
      {loading ? (
        <p>Loading...</p>
      ) : tasks.length === 0 ? (
        <p className="muted">No tasks found.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>Task ID</th>
              <th>Status</th>
              <th>Progress</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {tasks.map((task) => (import { useEffect } from "react";
import { getTasksByStatus } from "../api/api";

export default function TaskList({ tasks, setTasks }) {
  async function fetchTasks() {
    try {
      const [pending, inProgress] = await Promise.all([
        getTasksByStatus("PENDING"),
        getTasksByStatus("IN_PROGRESS"),
      ]);
      const combined = [...(pending || []), ...(inProgress || [])];
      setTasks(combined);
    } catch {
      setTasks([]);
    }import { useState, useEffect } from "react";
import { getTasksByStatus } from "../api/api";

export default function TaskList({ tasks, setTasks }) {
  const [failedTasks, setFailedTasks] = useState([]);

  async function fetchTasks() {
    try {
      const [pending, inProgress] = await Promise.all([
        getTasksByStatus("PENDING"),
        getTasksByStatus("IN_PROGRESS"),
      ]);
      setTasks([...(pending || []), ...(inProgress || [])]);
    } catch {
      setTasks([]);
    }
  }

  async function fetchFailedTasks() {
    try {
      const failed = await getTasksByStatus("FAILED");
      setFailedTasks(failed || []);
    } catch {
      setFailedTasks([]);
    }
  }

  useEffect(() => {
    fetchTasks();
    fetchFailedTasks();
  }, []);

  return (
    <div>
      <h2>Active Tasks</h2>
      {tasks.length === 0 ? (
        <p>No active tasks.</p>
      ) : (
        <ul>
          {tasks.map((task) => (
            <li key={task.taskId}>
              <strong>{task.taskId}</strong> — {task.status}
            </li>
          ))}
        </ul>
      )}

      <h2>Failed Tasks</h2>
      {failedTasks.length === 0 ? (
        <p>No failed tasks.</p>
      ) : (
        <ul>
          {failedTasks.map((task) => (
            <li key={task.taskId}>
              <strong>{task.taskId}</strong> — {task.status}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
  }

  useEffect(() => {
    fetchTasks();
  }, []);

  return (
    <div>
      <h2>Task List</h2>
      {tasks.length === 0 ? (
        <p>No tasks found.</p>
      ) : (
        <ul>
          {tasks.map((task) => (
            <li key={task.taskId}>
              <strong>{task.taskId}</strong> — {task.status}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
              <tr key={task.taskId}>
                <td className="mono">{task.taskId}</td>
                <td>
                  <span className={`badge badge-${task.status?.toLowerCase()}`}>
                    {task.status}
                  </span>
                </td>
                <td>{task.progress != null ? `${task.progress}%` : "—"}</td>
                <td>
                  {(task.status === "PENDING" || task.status === "IN_PROGRESS") && (
                    <button
                      className="btn-danger-sm"
                      onClick={() => handleCancel(task.taskId)}
                    >
                      Cancel
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </div>
  );
}
