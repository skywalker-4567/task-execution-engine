import { useState, useEffect } from "react";
import { getSystemStats } from "../api/api";

function formatHeartbeat(epochMs) {
  if (!epochMs) return "—";
  const diff = Date.now() - epochMs;
  if (diff < 60000) return `${Math.floor(diff / 1000)}s ago`;
  if (diff < 3600000) return `${Math.floor(diff / 60000)}m ago`;
  return new Date(epochMs).toLocaleTimeString();
}

export default function Dashboard() {
  const [stats, setStats] = useState(null);

  async function fetchStats() {
    try {
      const data = await getSystemStats();
      setStats(data);
    } catch {
      setStats(null);
    }
  }

  useEffect(() => {
    fetchStats();
    const interval = setInterval(fetchStats, 5000);
    return () => clearInterval(interval);
  }, []);

  if (!stats) return <div><h2>Dashboard</h2><p>Loading stats...</p></div>;

  return (
    <div>
      <h2>Dashboard</h2>

      <h3>Queue Stats</h3>
      <ul>
        <li>Pending: {stats.pendingTasks}</li>import { useState, useEffect } from "react";
import { getSystemStats, pauseWorkers, resumeWorkers, triggerReaper } from "../api/api";

function formatHeartbeat(epochMs) {
  if (!epochMs) return "—";
  const diff = Date.now() - epochMs;
  if (diff < 60000) return `${Math.floor(diff / 1000)}s ago`;
  if (diff < 3600000) return `${Math.floor(diff / 60000)}m ago`;
  return new Date(epochMs).toLocaleTimeString();
}

export default function Dashboard() {
  const [stats, setStats] = useState(null);
  const [adminMsg, setAdminMsg] = useState("");

  async function fetchStats() {
    try {
      const data = await getSystemStats();
      setStats(data);
    } catch {
      setStats(null);
    }
  }

  useEffect(() => {
    fetchStats();
    const interval = setInterval(fetchStats, 5000);
    return () => clearInterval(interval);
  }, []);

  async function handleAdmin(action) {
    let ok = false;
    if (action === "pause") ok = await pauseWorkers();
    else if (action === "resume") ok = await resumeWorkers();
    else if (action === "reaper") ok = await triggerReaper();
    setAdminMsg(ok ? `${action} succeeded.` : `${action} failed.`);
    setTimeout(() => setAdminMsg(""), 3000);
  }

  if (!stats) return <div><h2>Dashboard</h2><p>Loading stats...</p></div>;

  return (
    <div>
      <h2>Dashboard</h2>

      <h3>Queue Stats</h3>
      <ul>
        <li>Pending: {stats.pendingTasks}</li>
        <li>In Progress: {stats.inProgressTasks}</li>
        <li>Completed: {stats.completedTasks}</li>
        <li>Failed: {stats.failedTasks}</li>
      </ul>

      <h3>Workers</h3>
      {!stats.workers?.length ? (
        <p>No workers registered.</p>
      ) : (
        <ul>
          {stats.workers.map((w) => (
            <li key={w.workerId}>
              <strong>{w.workerId}</strong> |
              Heartbeat: {formatHeartbeat(w.lastHeartbeat)} |
              Active: {w.activeTasks} |
              Processed: {w.totalProcessed} |
              Failed: {w.totalFailed}
            </li>
          ))}
        </ul>
      )}

      <h3>Admin Controls</h3>
      <button onClick={() => handleAdmin("pause")}>Pause Workers</button>{" "}
      <button onClick={() => handleAdmin("resume")}>Resume Workers</button>{" "}
      <button onClick={() => handleAdmin("reaper")}>Trigger Reaper</button>
      {adminMsg && <p>{adminMsg}</p>}
    </div>
  );
}
        <li>In Progress: {stats.inProgressTasks}</li>
        <li>Completed: {stats.completedTasks}</li>
        <li>Failed: {stats.failedTasks}</li>
      </ul>

      <h3>Workers</h3>
      {!stats.workers?.length ? (
        <p>No workers registered.</p>
      ) : (
        <ul>
          {stats.workers.map((w) => (
            <li key={w.workerId}>
              <strong>{w.workerId}</strong> |
              Heartbeat: {formatHeartbeat(w.lastHeartbeat)} |
              Active: {w.activeTasks} |
              Processed: {w.totalProcessed} |
              Failed: {w.totalFailed}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}