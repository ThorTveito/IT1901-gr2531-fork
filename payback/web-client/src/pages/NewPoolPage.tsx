import '../styles/newpool.css';

import { useState } from 'react';
import { UserRoundPlus, CirclePlus, UserRoundX } from 'lucide-react';
import { poolService } from '../services/poolService';
import Header from '../components/Header';

const { createPool } = poolService;

export default function NewPoolPage() {
  const [poolName, setPoolName] = useState<string>('');
  const [participants, setParticipants] = useState<string[]>([]);
  const [participantInput, setParticipantInput] = useState<string>('');
  const [feedback, setFeedback] = useState<string>('');

  const handleFormSubmit = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();

    if (poolName.trim() === '') {
      setFeedback('Name of pool cannot be blank');
      return;
    }

    if (participants.length === 0) {
      setFeedback('Add at least one participant');
      return;
    }

    try {
      await createPool(poolName, participants);
      setFeedback('Pool created successfully!');
    } catch (error: any) {
      setFeedback(`Failed to create pool: ${error.message}`);
    }

    setPoolName('');
    setParticipants([]);
    setParticipantInput('');
    setTimeout(() => setFeedback(''), 2500);
  };

  const handleAddParticipant = () => {
    if (participantInput.trim() === '') {
      setFeedback('Name cannot be blank');
      return;
    }

    if (participants.includes(participantInput.trim())) {
      setFeedback('Name already in the pool');
      return;
    }

    setParticipants([...participants, participantInput.trim()]);
    setParticipantInput('');
    setFeedback('Participant added to the pool');
  };

  const handleRemoveParticipant = (idx: number) => {
    setParticipants(participants.filter((_, i) => i !== idx));
    setFeedback('Removed participant');
  };

  const handleParticipantInputKeyDown = (e: React.KeyboardEvent<HTMLInputElement>) => {
    if (e.key === 'Enter') {
      e.preventDefault();
      handleAddParticipant();
    }
  };

  return (
    <>
      <Header />
      <div className="newpool-container">
        <form onSubmit={handleFormSubmit}>
          <label htmlFor="pool-name">
            Pool Name:
            <input
              id="pool-name"
              type="text"
              value={poolName}
              onChange={(e) => setPoolName(e.target.value)}
            />
          </label>
          <br />
          <label htmlFor="participant-input">
            Add participant:
            <input
              id="participant-input"
              type="text"
              value={participantInput}
              onChange={(e) => setParticipantInput(e.target.value)}
              onKeyDown={handleParticipantInputKeyDown}
            />
            <button
              type="button"
              onClick={handleAddParticipant}
              style={{ marginLeft: '8px' }}
            >
              <span className="button-text">
                <UserRoundPlus size={20} />
                {' '}
                Add
              </span>
            </button>
          </label>
          <div className="newpool-participants" style={{ marginTop: '16px' }}>
            <strong>Participants:</strong>
            <ul>
              {participants.map((p) => (
                <li key={p}>
                  <button
                    type="button"
                    onClick={() => handleRemoveParticipant(participants.indexOf(p))}
                    style={{
                      background: 'none', border: 'none', cursor: 'pointer', padding: 0,
                    }}
                  >
                    <span>
                      {p}
                      <UserRoundX size={15} />
                    </span>
                  </button>
                </li>
              ))}
            </ul>
          </div>
          <button type="submit" style={{ marginTop: '16px' }}>
            <span className="button-text">
              <CirclePlus size={20} />
              Create Pool
            </span>
          </button>
          {feedback && (
            <div
              style={{ marginTop: '16px', color: '#2a4d7c', fontWeight: 500 }}
            >
              {feedback}
            </div>
          )}
        </form>
      </div>
    </>
  );
}
