import { useState } from "react";
import { createTask } from "../api/api";

export default function TaskForm({ onTaskCreated }) {
  const [payload, setPayload] = useState(
    JSON.stringify({ type: "REPORT_GENERATION", data: { userId: "test-user" } }, null, 2)
  );
  const [error, setError] = useState("");

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    let parsed;
    try {
      parsed = JSON.parse(payload);
    } catch {
      setError("Invalid JSON payload.");
      return;
    }
    try {
      const result = await createTask(parsed);
      setPayload(JSON.stringify({ type: "REPORT_GENERATION", data: { userId: "test-user" } }, null, 2));
      if (onTaskCreated) onTaskCreated(result);
    } catch {
      setError("Failed to create task.");
    }
  }

  return (
    <div>
      <h2>Submit Task</h2>
      <form onSubmit={handleSubmit}>
        <textarea
          rows={6}
          cols={50}
          value={payload}
          onChange={(e) => setPayload(e.target.value)}
        />
        <br />
        <button type="submit">Submit Task</button>
      </form>
      {error && <p style={{ color: "red" }}>{error}</p>}
    </div>
  );
}