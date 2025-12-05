import React, { useState, useEffect } from "react";
import "bootstrap/dist/css/bootstrap.min.css";

function App() {
  const [audioFile, setAudioFile] = useState(null);
  const [teamJsonText, setTeamJsonText] = useState("");
  const [tasks, setTasks] = useState([]);
  const [transcript, setTranscript] = useState("");
  const [loading, setLoading] = useState(false);
  const [allTasks, setAllTasks] = useState([]);
  const [theme, setTheme] = useState("light");

  // Apply theme
  useEffect(() => {
    document.body.className = theme === "dark" ? "bg-dark text-light" : "bg-light text-dark";
  }, [theme]);

  // ===== Upload audio =====
  const handleAudioChange = (e) => {
    setAudioFile(e.target.files[0]);
  };

  // ===== Upload JSON file =====
  const handleJsonFileChange = (e) => {
    const file = e.target.files[0];
    const reader = new FileReader();
    reader.onload = (event) => setTeamJsonText(event.target.result);
    reader.readAsText(file);
  };

  // ===== Submit request =====
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!audioFile || !teamJsonText) {
      alert("Please upload an audio file and team JSON!");
      return;
    }

    setLoading(true);
    const formData = new FormData();
    formData.append("audio", audioFile);
    formData.append("teamMembers", teamJsonText);

    try {
      const res = await fetch("http://localhost:8080/api/meeting/process", {
        method: "POST",
        body: formData,
      });

      const data = await res.json();

      if (data.error) {
        alert(data.error);
      } else {
        setTasks(data.tasks);
        setTranscript(data.transcript);
      }
    } catch (err) {
      alert("Backend error: " + err);
    }

    setLoading(false);
  };

  // ===== Load all tasks =====
  const loadAllTasks = async () => {
    const res = await fetch("http://localhost:8080/api/meeting/tasks");
    const json = await res.json();
    setAllTasks(json);
  };

  return (
    <div>

      {/* NAVBAR */}
      <nav className="navbar navbar-expand-lg navbar-dark bg-primary px-3 shadow">
        <span className="navbar-brand fw-bold">Meeting Task Extractor</span>

        <button
          className="btn btn-light ms-auto me-2"
          onClick={() => setTheme(theme === "dark" ? "light" : "dark")}
        >
          {theme === "dark" ? "Switch to Light Mode" : "Switch to Dark Mode"}
        </button>

        <button className="btn btn-warning" onClick={loadAllTasks}>
          View All Tasks
        </button>
      </nav>

      <div className="container mt-4">

        {/* FORM */}
        <div className="card p-4 shadow-lg">
          <h3 className="mb-3">Upload Meeting Audio & Team Details</h3>

          <form onSubmit={handleSubmit}>
            {/* Audio File */}
            <div className="mb-3">
              <label className="form-label fw-bold">Audio File</label>
              <input
                type="file"
                className="form-control"
                accept=".wav,.mp3,.m4a"
                onChange={handleAudioChange}
              />
            </div>

            {/* JSON File */}
            <div className="mb-3">
              <label className="form-label fw-bold">Team Members JSON or TXT File</label>
              <input
                type="file"
                className="form-control"
                accept=".json,.txt"
                onChange={handleJsonFileChange}
              />
            </div>

            {/* JSON Text */}
            <div className="mb-3">
              <label className="form-label fw-bold">OR Paste Team JSON Below</label>
              <textarea
                className="form-control"
                rows="6"
                value={teamJsonText}
                onChange={(e) => setTeamJsonText(e.target.value)}
              />
            </div>

            <button className="btn btn-success" type="submit" disabled={loading}>
              {loading ? "Processing..." : "Extract Tasks"}
            </button>
          </form>
        </div>

        {/* TRANSCRIPT SECTION */}
        {transcript && (
          <div className="mt-5">
            <h3>Transcript</h3>
            <pre className="bg-secondary bg-opacity-10 p-3 rounded">{transcript}</pre>
          </div>
        )}

        {/* EXTRACTED TASKS TABLE */}
        {tasks.length > 0 && (
          <div className="mt-4">
            <h3>Extracted Tasks</h3>

            <table className="table table-bordered table-striped table-hover">
              <thead className="table-dark">
                <tr>
                  <th>#</th>
                  <th>Title</th>
                  <th>Description</th>
                  <th>Assigned To</th>
                  <th>Deadline</th>
                  <th>Priority</th>
                  <th>Dependency</th>
                  <th>Reason</th>
                </tr>
              </thead>
              <tbody>
                {tasks.map((t, i) => (
                  <tr key={i}>
                    <td>{i + 1}</td>
                    <td>{t.title}</td>
                    <td>{t.description}</td>
                    <td>{t.assignedTo}</td>
                    <td>{t.deadline}</td>
                    <td>{t.priority}</td>
                    <td>{t.dependency}</td>
                    <td>{t.reason}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        {/* ALL TASKS TABLE */}
        {allTasks.length > 0 && (
          <div className="mt-5 mb-5">
            <h3>All Stored Tasks</h3>

            <table className="table table-bordered table-hover">
              <thead className="table-primary">
                <tr>
                  <th>#</th>
                  <th>Task</th>
                  <th>Assigned</th>
                  <th>Deadline</th>
                </tr>
              </thead>
              <tbody>
                {allTasks.map((t, i) => (
                  <tr key={i}>
                    <td>{i + 1}</td>
                    <td>{t.title}</td>
                    <td>{t.assignedTo}</td>
                    <td>{t.deadline}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}

export default App;
