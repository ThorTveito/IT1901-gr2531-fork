import "../styles/newpool.css";

import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { ListFormat } from "typescript";
import BackButton from "../components/BackButton";

export default function NewPoolPage() {
  const [poolName, setPoolName] = useState<string>("");
  const [participants, setParticipants] = useState<string[]>([]);
  const [participantInput, setParticipantInput] = useState<string>("");
  const [feedback, setFeedback] = useState<string>("");

  const handleFormSubmit = (e: React.FormEvent<HTMLFormElement>) => {
    // TODO: When we have the REST API, we send this information in to the backend here.
    e.preventDefault();
    console.log("poolname", poolName);
    console.log("participants", participants);
    setPoolName("");
    setParticipants([]);
    setParticipantInput("");
    setFeedback("Pool created successfully!");
    setTimeout(() => setFeedback(""), 2500);
  };

  const handleAddParticipant = () => {
    if (participantInput.trim() !== "") {
      setParticipants([...participants, participantInput.trim()]);
      setParticipantInput("");
    }
  };

  return (
    <>
      <div className="newpool-container">
        <div className="button-container">
          <BackButton />
        </div>
        <form onSubmit={handleFormSubmit}>
          <label>
            Pool Name:
            <input
              type="text"
              value={poolName}
              onChange={(e) => setPoolName(e.target.value)}
            />
          </label>
          <br />
          <label>
            Add participant:
            <input
              type="text"
              value={participantInput}
              onChange={(e) => setParticipantInput(e.target.value)}
            />
            <button
              type="button"
              onClick={handleAddParticipant}
              style={{ marginLeft: "8px" }}
            >
              Add
            </button>
          </label>
          <div style={{ marginTop: "16px" }}>
            <strong>Participants:</strong>
            <ul>
              {participants.map((p, idx) => (
                <li key={idx}>{p}</li>
              ))}
            </ul>
          </div>
          <button type="submit" style={{ marginTop: "16px" }}>
            Create Pool
          </button>
          {feedback && (
            <div
              style={{ marginTop: "16px", color: "#2a4d7c", fontWeight: 500 }}
            >
              {feedback}
            </div>
          )}
        </form>
      </div>
    </>
  );
}
