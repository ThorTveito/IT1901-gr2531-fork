import { useNavigate } from 'react-router-dom';
import '../styles/maincard.css';

interface MainCardProps{
    title: string;
    subTitle: string;
    route: string;
}
export default function MainCard({ title, subTitle, route } : MainCardProps) {
  const navigate = useNavigate();

  const handleClick = () => {
    if (route) {
      navigate(route);
    }
  };

  return (
    <button
      type="button"
      className="box"
      onClick={handleClick}
      style={{
        background: 'none',
        border: 'none',
        cursor: 'pointer',
        padding: 0,
        textAlign: 'left',
        width: '100%',
      }}
    >
      <h2 className="box-title">{title}</h2>
      <p className="box-subtitle">{subTitle}</p>
    </button>
  );
}
