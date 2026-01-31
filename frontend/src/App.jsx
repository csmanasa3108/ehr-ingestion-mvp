import { useEffect, useState } from "react";

export default function App() {
  const [patients, setPatients] = useState([]);
  const [selectedPatientId, setSelectedPatientId] = useState(null);
  const [observations, setObservations] = useState([]);
  const [loadingPatients, setLoadingPatients] = useState(false);
  const [loadingObs, setLoadingObs] = useState(false);
  const [error, setError] = useState("");

  async function loadPatients() {
    setError("");
    setLoadingPatients(true);
    try {
      const res = await fetch("/api/patients");
      if (!res.ok) throw new Error(`Failed to load patients: ${res.status}`);
      const data = await res.json();
      setPatients(data);
    } catch (e) {
      setError(e.message || "Failed to load patients");
    } finally {
      setLoadingPatients(false);
    }
  }

  async function loadObservations(patientId) {
    setError("");
    setLoadingObs(true);
    setSelectedPatientId(patientId);
    try {
      const res = await fetch(`/api/patients/${patientId}/observations`);
      if (!res.ok) throw new Error(`Failed to load observations: ${res.status}`);
      const data = await res.json();
      setObservations(data);
    } catch (e) {
      setError(e.message || "Failed to load observations");
      setObservations([]);
    } finally {
      setLoadingObs(false);
    }
  }

  useEffect(() => {
    loadPatients();
  }, []);

  return (
    <div style={{ fontFamily: "system-ui", padding: 20 }}>
      <h1 style={{ marginBottom: 6 }}>EHR Ingestion MVP</h1>
      <p style={{ marginTop: 0, opacity: 0.75 }}>
        SQS → Spring Boot → Postgres → React UI
      </p>

      <div style={{ display: "flex", gap: 20, alignItems: "flex-start" }}>
        {/* Left: Patients */}
        <div style={{ width: 360, border: "1px solid #ddd", borderRadius: 10, padding: 12 }}>
          <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
            <h2 style={{ margin: 0 }}>Patients</h2>
            <button onClick={loadPatients} disabled={loadingPatients}>
              {loadingPatients ? "Refreshing..." : "Refresh"}
            </button>
          </div>

          {patients.length === 0 && !loadingPatients && (
            <p style={{ opacity: 0.75, marginTop: 10 }}>
              No patients yet. Send an SQS message to ingest data.
            </p>
          )}

          <ul style={{ paddingLeft: 18, marginTop: 10 }}>
            {patients.map((p) => (
              <li key={p.patientId} style={{ marginBottom: 8 }}>
                <button
                  style={{
                    width: "100%",
                    textAlign: "left",
                    padding: "8px 10px",
                    borderRadius: 8,
                    border: selectedPatientId === p.patientId ? "2px solid #000" : "1px solid #ccc",
                    background: "white",
                    color: "#111",
                    cursor: "pointer",
                  }}
                  onClick={() => loadObservations(p.patientId)}
                >
                  <div style={{ fontWeight: 600 }}>{p.fullName}</div>
                  <div style={{ fontSize: 12, opacity: 0.7 }}>ID: {p.patientId}</div>
                </button>
              </li>
            ))}
          </ul>
        </div>

        {/* Right: Chart */}
        <div style={{ flex: 1, border: "1px solid #ddd", borderRadius: 10, padding: 12 }}>
          <h2 style={{ marginTop: 0 }}>Patient Chart</h2>

          {!selectedPatientId && (
            <p style={{ opacity: 0.75 }}>Select a patient to view observations.</p>
          )}

          {selectedPatientId && (
            <>
              <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                <div style={{ opacity: 0.75 }}>Patient: <b>{selectedPatientId}</b></div>
                <button onClick={() => loadObservations(selectedPatientId)} disabled={loadingObs}>
                  {loadingObs ? "Loading..." : "Reload Observations"}
                </button>
              </div>

              {observations.length === 0 && !loadingObs ? (
                <p style={{ opacity: 0.75, marginTop: 10 }}>No observations found.</p>
              ) : (
                <table style={{ width: "100%", marginTop: 10, borderCollapse: "collapse" }}>
                  <thead>
                    <tr>
                      <th style={{ textAlign: "left", borderBottom: "1px solid #ccc", padding: 8 }}>Time</th>
                      <th style={{ textAlign: "left", borderBottom: "1px solid #ccc", padding: 8 }}>Code</th>
                      <th style={{ textAlign: "left", borderBottom: "1px solid #ccc", padding: 8 }}>Value</th>
                    </tr>
                  </thead>
                  <tbody>
                    {observations.map((o) => (
                      <tr key={o.id}>
                        <td style={{ borderBottom: "1px solid #eee", padding: 8 }}>{o.effectiveTime}</td>
                        <td style={{ borderBottom: "1px solid #eee", padding: 8 }}>{o.code}</td>
                        <td style={{ borderBottom: "1px solid #eee", padding: 8 }}>{o.value}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
            </>
          )}

          {error && (
            <div style={{ marginTop: 12, padding: 10, background: "#ffecec", border: "1px solid #ffb3b3", borderRadius: 8 }}>
              <b>Error:</b> {error}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}
