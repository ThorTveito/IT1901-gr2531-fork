import { useNavigate } from 'react-router-dom';
import paybackLogo from '../assets/logo.png';

export default function Header() {
  const navigate = useNavigate();
  return (
    <header>
      <button
        type="button"
        onClick={() => navigate('/')}
        style={{
          background: 'none', border: 'none', cursor: 'pointer', padding: 0,
        }}
        aria-label="Go to home"
      >
        <img
          src={paybackLogo}
          width={300}
          alt="payback logo"
        />
      </button>
    </header>
  );
}
